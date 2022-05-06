package br.gov.ba.alba.step;

import java.util.List;

import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.catraca.PessoaCatraca;

@Component
public  class CatracaFactoryStep  {	
	 
    @Autowired
    StepBuilderFactory stepBuilderFactory;     
    
	
    
    
    @Bean
	public Step catracaPessoaStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("catracaPessoaProcessor") ItemProcessor<ServidorSincronizacaoRh, PessoaCatraca> catracaPessoaProcessor,
			@Qualifier("catracaPessoaItemWriter") ItemWriter<PessoaCatraca>  catracaPessoaItemWriter )  {   	
            return stepBuilderFactory
            	.get("catracaPessoaStep")
            	.<ServidorSincronizacaoRh, PessoaCatraca>chunk(40)
                .reader(sincronizacaoItemReader)
                .processor(catracaPessoaProcessor)
                .writer(catracaPessoaItemWriter)
//				.faultTolerant()
//				.retryLimit(3)
//				.retry(DeadlockLoserDataAccessException.class)
//				.skipLimit(1000)
//				.skip(Exception.class)
                .build();
    }
    
    
	   
    @Bean
	public Step catracaCredencialPessoaStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("catracaCredencialPessoaProcessor") ItemProcessor<ServidorSincronizacaoRh, List<CredencialPessoa>> catracaCredencialPessoaProcessor,
			@Qualifier("catracaItemWriter") ItemWriter<List<CredencialPessoa>>  catracaItemWriter )  {   	
            return stepBuilderFactory
            	.get("catracaCredencialPessoaStep")
            	.<ServidorSincronizacaoRh, List<CredencialPessoa>>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(catracaCredencialPessoaProcessor)
                .writer(catracaItemWriter)
				.faultTolerant()
				.retryLimit(3)
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(1000)
				.skip(Exception.class)
                .build();
    }
    

}
