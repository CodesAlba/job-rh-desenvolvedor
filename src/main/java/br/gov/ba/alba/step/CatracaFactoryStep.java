package br.gov.ba.alba.step;

import java.util.List;

import javax.persistence.EntityManagerFactory;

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

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.alba.dto.LotacaoDTO;
import br.gov.ba.alba.dto.ServidorDTO;

@Component
public  class CatracaFactoryStep  {	
	 
    @Autowired
    StepBuilderFactory stepBuilderFactory;     
    
	
	   
    @Bean
	public Step catracaStep(
			@Qualifier("sincronizacaoItemReader") ItemReader<? extends ServidorSincronizacaoRh> sincronizacaoItemReader,
			@Qualifier("catracaProcessor") ItemProcessor<ServidorSincronizacaoRh, List<CredencialPessoa>> catracaProcessor,
			@Qualifier("catracaItemWriter") ItemWriter<List<CredencialPessoa>>  catracaItemWriter  )  {   	
            return stepBuilderFactory
            	.get("catracaStep")
            	.<ServidorSincronizacaoRh, List<CredencialPessoa>>chunk(1)
                .reader(sincronizacaoItemReader)
                .processor(catracaProcessor)
                .writer(catracaItemWriter)
//				.faultTolerant()
//				.retryLimit(3)
//				.retry(DeadlockLoserDataAccessException.class)
//				.skipLimit(1000)
//				.skip(Exception.class)
                .build();
    }
    

}
