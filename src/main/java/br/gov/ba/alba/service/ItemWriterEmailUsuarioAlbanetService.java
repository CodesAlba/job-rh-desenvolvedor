package br.gov.ba.alba.service;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.producao.EmailTemporaria;

public class ItemWriterEmailUsuarioAlbanetService implements ItemWriter<EmailTemporaria> {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void write(List<? extends EmailTemporaria> items) throws Exception {		
		 for(EmailTemporaria o : items)    {		   
			 if (o.getId() != null ) {				 				 
				 JpaItemWriter<EmailTemporaria> writer =  new JpaItemWriterBuilder<EmailTemporaria>()
		              .entityManagerFactory(factory)
		              .build();	
				 writer.write(items);	 
			 }
		 }
	}

}



