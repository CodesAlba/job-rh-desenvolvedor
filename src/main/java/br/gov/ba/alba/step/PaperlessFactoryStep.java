package br.gov.ba.alba.step;



import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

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
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.DepartamentoUsuario;
import br.gov.ba.al.paperless.PerfilUsuario;
import br.gov.ba.al.paperless.UsuarioProcesso;



@Component
public  class PaperlessFactoryStep  {	
	 
    @Autowired
    StepBuilderFactory stepBuilderFactory;  

  
    @Bean
	public Step paperlessDepartamentoStep(
			@Qualifier("lotacaoItemReader") ItemReader<? extends Lotacao> lotacaoItemReader,
			@Qualifier("paperlessDepartamentoProcessor") ItemProcessor<Lotacao, DepartamentoUsuario> paperlessDepartamentoProcessor,
			@Qualifier("paperlessDepartamentoItemWriter") ItemWriter<DepartamentoUsuario>  paperlessDepartamentoItemWriter ) { 
            return stepBuilderFactory
            	.get("paperlessDepartamentoStep")
            	.<Lotacao, DepartamentoUsuario>chunk(1)
                .reader(lotacaoItemReader)
                .processor(paperlessDepartamentoProcessor)
                .writer(paperlessDepartamentoItemWriter)
				.faultTolerant()
				.skipLimit(1000)
                .skip(SQLException.class)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
    
    @Bean
	public Step paperlessUsuarioStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("paperlessUsuarioProcessor") ItemProcessor<ServidorSincronizacaoRh, UsuarioProcesso> paperlessUsuarioProcessor,
			@Qualifier("paperlessUsuarioItemWriter") ItemWriter<UsuarioProcesso>  paperlessUsuarioItemWriter ) {  
            return stepBuilderFactory
            	.get("paperlessUsuarioStep")
            	.<ServidorSincronizacaoRh, UsuarioProcesso>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(paperlessUsuarioProcessor)
                .writer(paperlessUsuarioItemWriter)
				.faultTolerant()
				.skipLimit(1000)
                .skip(SQLException.class)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
    
    
    @Bean
	public Step paperlessUsuarioPerfilStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("paperlessUsuarioPerfilProcessor") ItemProcessor<ServidorSincronizacaoRh, List<PerfilUsuario>> paperlessUsuarioPerfilProcessor,
			@Qualifier("paperlessUsuarioPerfilItemWriter") ItemWriter<List<PerfilUsuario>>  paperlessUsuarioPerfilItemWriter ) { 
            return stepBuilderFactory
            	.get("paperlessUsuarioPerfilStep")
            	.<ServidorSincronizacaoRh, List<PerfilUsuario>>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(paperlessUsuarioPerfilProcessor)
                .writer(paperlessUsuarioPerfilItemWriter)
				.faultTolerant()
				.skipLimit(1000)
				.skip(DeadlockLoserDataAccessException.class)
				.skip(SQLIntegrityConstraintViolationException .class)
				.skip(DataIntegrityViolationException.class)
                .build();
    }
	   

}
