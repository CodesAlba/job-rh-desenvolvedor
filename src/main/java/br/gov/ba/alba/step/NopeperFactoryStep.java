package br.gov.ba.alba.step;

import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;


@Component
public class NopeperFactoryStep {

    @Autowired
    StepBuilderFactory stepBuilderFactory; 
    

   
	/**
	 * Primeira carga: Cargo
	 */
    @Bean
	public Step nopeperCargoStep(
			@Qualifier("unidadeItemReader") ItemReader<? extends UnidadeUsuario> unidadeItemReader,
			@Qualifier("nopaperCargoProcessor") ItemProcessor<UnidadeUsuario, NopaperCargoDTO> nopaperCargoProcessor,
			@Qualifier("nopaperCargoItemWriter") ItemWriter<NopaperCargoDTO>  nopaperCargoItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperCargoStep")
            	.<UnidadeUsuario, NopaperCargoDTO>chunk(1)
                .reader(unidadeItemReader)
                .processor(nopaperCargoProcessor)
                .writer(nopaperCargoItemWriter)
                .faultTolerant()
                .skipLimit(1000)
                .skip(HttpClientErrorException.class)                
                .build();
    }
    
	/**
	 * Primeira carga: Grupo (departamento)
	 */
    @Bean
	public Step nopeperGrupoStep(
			@Qualifier("lotacaoItemReader") ItemReader<? extends Lotacao> lotacaoItemReader,
			@Qualifier("nopaperGrupoProcessor") ItemProcessor<Lotacao, NopaperGrupoDTO> nopaperGrupoProcessor,
			@Qualifier("nopaperGrupoItemWriter") ItemWriter<NopaperGrupoDTO>  nopaperGrupoItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperGrupoStep")
            	.<Lotacao, NopaperGrupoDTO>chunk(1)
                .reader(lotacaoItemReader)
                .processor(nopaperGrupoProcessor)
                .writer(nopaperGrupoItemWriter)
                .faultTolerant()
                .skipLimit(5000)
                .skip(HttpClientErrorException.class) 
                .build();
    }    
    
	/**
	 * Primeira carga: Usuario
	 */
    @Bean
	public Step nopeperUsuarioStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("nopaperUsuarioProcessor") ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> nopaperUsuarioProcessor,
			@Qualifier("nopaperUsuarioItemWriter") ItemWriter<NopaperUsuarioDTO>  nopaperUsuarioItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperUsuarioStep")
            	.<ServidorSincronizacaoRh, NopaperUsuarioDTO>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(nopaperUsuarioProcessor)
                .writer(nopaperUsuarioItemWriter)
                .faultTolerant()
                .skipLimit(5000)
                .skip(HttpClientErrorException.class) 
                .build();
    } 
    

}
