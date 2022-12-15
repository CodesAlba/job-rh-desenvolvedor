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

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.alba.dto.NopaperCargoDTO;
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
                .build();
    }
    
    //
    // Primeira carga: inclusão de grupos (departamento)
    //
    @Bean
	public Step nopeperGrupoStep(
			@Qualifier("usuariosRhItemReader") ItemReader<? extends ServidorSincronizacaoRh> usuariosRhItemReader,
			@Qualifier("nopaperUsuarioProcessor") ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> nopaperUsuarioProcessor,
			@Qualifier("nopaperUsuarioItemWriter") ItemWriter<NopaperUsuarioDTO>  nopaperUsuarioItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperGrupoStep")
            	.<ServidorSincronizacaoRh, NopaperUsuarioDTO>chunk(1)
                .reader(usuariosRhItemReader)
                .processor(nopaperUsuarioProcessor)
                .writer(nopaperUsuarioItemWriter)
                .build();
    }    
    
    //
    // Primeira carga: inclusão de todos os usuários
    //
    @Bean
	public Step nopeperUsuarioStep(
			@Qualifier("usuariosRhItemReader") ItemReader<? extends ServidorSincronizacaoRh> usuariosRhItemReader,
			@Qualifier("nopaperUsuarioProcessor") ItemProcessor<ServidorSincronizacaoRh, NopaperUsuarioDTO> nopaperUsuarioProcessor,
			@Qualifier("nopaperUsuarioItemWriter") ItemWriter<NopaperUsuarioDTO>  nopaperUsuarioItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperUsuarioStep")
            	.<ServidorSincronizacaoRh, NopaperUsuarioDTO>chunk(1)
                .reader(usuariosRhItemReader)
                .processor(nopaperUsuarioProcessor)
                .writer(nopaperUsuarioItemWriter)
                .build();
    }
    
	
}
