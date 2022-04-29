package br.gov.ba.alba.step;

import java.util.List;

import javax.persistence.EntityManager;
import javax.transaction.Transactional;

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
	private EntityManager manager;
	
 
	@Override
	@Transactional
	public void write(List<? extends List<CredencialPessoa>> items) throws Exception {			
	
		 JpaItemWriter<CredencialPessoa> writer = new JpaItemWriter<>(); 
		 
		 for(List<CredencialPessoa> o : items)    {
			 writer.setEntityManagerFactory(manager.getEntityManagerFactory());
			 writer.setUsePersist(true);
			 writer.afterPropertiesSet();
		     writer.write(o);
		 }
		
	}	
	
}
