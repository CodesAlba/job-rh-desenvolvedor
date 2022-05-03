package br.gov.ba.alba.step;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionManager;

import br.gov.ba.al.paperless.DepartamentoUsuario;


@Component
public class PaperlessWriter {
	
	@Autowired
	@Qualifier("paperlessEntityManagerFactory") 
	EntityManagerFactory paperlessEntityManagerFactory;
	
	
	

	@Qualifier("paperlessDepartamentoItemWriter")
	@Bean
	public ItemWriter<DepartamentoUsuario> paperlessDepartamentoItemWriter() {
	      return new JpaItemWriterBuilder<DepartamentoUsuario>()
	              .entityManagerFactory(paperlessEntityManagerFactory)
	              .build();
	}	

}
