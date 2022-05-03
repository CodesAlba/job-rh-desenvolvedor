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

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.DepartamentoUsuario;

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
//				.faultTolerant()
//				.retryLimit(3)
//				.retry(DeadlockLoserDataAccessException.class)
//				.skipLimit(1000)
//				.skip(Exception.class)
                .build();
    }
    
	
	   

}
