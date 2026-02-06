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

import br.gov.ba.al.albamodel.Militar;
import br.gov.ba.al.albamodel.Usuario;

@Service
public class ItemWriterMilitarWriterService implements ItemWriter<Militar> {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void write(List<? extends Militar> items) throws Exception {		
		 for(Militar o : items)    {		   
			 if (o.getPessoaFisica() != null ) {
				 JpaItemWriter<Militar> writer =  new JpaItemWriterBuilder<Militar>()
		              .entityManagerFactory(factory)
		              .build();			 
				 writer.write(items);	 
			 }
		 }
	}

}
