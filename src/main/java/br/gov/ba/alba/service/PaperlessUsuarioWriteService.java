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

import br.gov.ba.al.paperless.UsuarioProcesso;

@Service
public class PaperlessUsuarioWriteService implements ItemWriter<UsuarioProcesso>  {
	
	@Autowired
	@Qualifier("paperlessEntityManagerFactory") 
	private EntityManagerFactory factory;	


	@Override
	@Transactional(transactionManager = "paperlessTransactionManager")
	public void write(List<? extends UsuarioProcesso> items) throws Exception {
		
		 for(UsuarioProcesso o : items)    {		   
			 if (o.getCodigo() != null ) {
				 JpaItemWriter<UsuarioProcesso> writer =  new JpaItemWriterBuilder<UsuarioProcesso>()
		              .entityManagerFactory(factory)
		              .build();			 
				 writer.write(items);	 
			 }
		 }
	}

}
