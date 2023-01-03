package br.gov.ba.alba.step;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;


@Component
public class NopeperFactoryStep {

    @Autowired
    StepBuilderFactory stepBuilderFactory; 
    
	/**
	 * Insert tabela UNIDADE_NOPAPER
	 */
    @Bean
	public Step nopeperCarregarTabelaUnidadeStep(
			@Qualifier("unidadeItemReader") ItemReader<? extends UnidadeUsuario> unidadeItemReader,
			@Qualifier("nopaperCargoGetProcessor") ItemProcessor<UnidadeUsuario, List<UnidadeNopaper>> nopaperCargoGetProcessor,
			@Qualifier("unidadeNopaperItemWriter") ItemWriter< List<UnidadeNopaper>>  unidadeNopaperItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperCarregarTabelaUnidadeStep")
            	.<UnidadeUsuario,  List<UnidadeNopaper>>chunk(500)
                .reader(unidadeItemReader)
                .processor(nopaperCargoGetProcessor)
                .writer(unidadeNopaperItemWriter)
                .faultTolerant()
                .skipLimit(5000)
                .skip(HttpClientErrorException.class) 
                .skip(SQLException.class)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
	/**
	 * Insert a tabela GRUPO_NOPAPER
	 */
    @Bean
	public Step nopeperCarregarTabelaGrupoStep(
			@Qualifier("unidadeItemReader") ItemReader<? extends UnidadeUsuario> unidadeItemReader,
			@Qualifier("nopaperGrupoGetProcessor") ItemProcessor<UnidadeUsuario, List<GrupoNopaper>> nopaperGrupoGetProcessor,
			@Qualifier("grupoNopaperItemWriter") ItemWriter< List<GrupoNopaper>>  grupoNopaperItemWriter )  {   
            return stepBuilderFactory
            	.get("nopeperCarregarTabelaGrupoStep")
            	.<UnidadeUsuario,  List<GrupoNopaper>>chunk(5000)
                .reader(unidadeItemReader)
                .processor(nopaperGrupoGetProcessor)
                .writer(grupoNopaperItemWriter)
                .faultTolerant()
                .skipLimit(10000)
                .skip(HttpClientErrorException.class) 
                .skip(SQLException.class)
                .skip(ConstraintViolationException.class)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException.class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }

   
	/**
	 * Primeira carga: POST Cargo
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
	 * Primeira carga: POST Grupo NOPAPER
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
	 * Primeira carga: POST Usuario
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
                .skipLimit(10000)
                .skip(HttpClientErrorException.class) 
                .build();
    } 
    

}
