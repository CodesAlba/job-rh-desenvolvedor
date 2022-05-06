package br.gov.ba.alba.step;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import br.gov.ba.al.catraca.CredencialPessoa;

@Component
public class JpaItemWriterList implements ItemWriter<List<CredencialPessoa>> {
	
	@Autowired
	@Qualifier("catracaEntityManagerFactory") 
	private EntityManagerFactory factory;
	
 
	@Override
	public void write(List<? extends List<CredencialPessoa>> items) throws Exception {			
	
		 JpaItemWriter<CredencialPessoa> writer = new JpaItemWriter<>(); 
		 
		 for(List<CredencialPessoa> o : items)    {
			 writer.setEntityManagerFactory(factory);
			 writer.setUsePersist(true);
			 writer.afterPropertiesSet();
		     writer.write(o);
		 }
		
	}	
	
}
