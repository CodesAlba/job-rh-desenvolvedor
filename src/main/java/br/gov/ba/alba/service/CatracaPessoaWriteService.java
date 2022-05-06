package br.gov.ba.alba.service;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import br.gov.ba.al.catraca.PessoaCatraca;

@Service
public class CatracaPessoaWriteService implements ItemWriter<PessoaCatraca>  {
	
	@Autowired
	@Qualifier("catracaEntityManagerFactory") 
	private EntityManagerFactory factory;	


	@Override
	@Transactional(transactionManager = "catracaTransactionManager")
	public void write(List<? extends PessoaCatraca> items) throws Exception {
		
		 JpaItemWriter<PessoaCatraca> writer =  new JpaItemWriterBuilder<PessoaCatraca>()
	              .entityManagerFactory(factory)
	              .build();
		 
		 writer.write(items);
		
	}
	

}
