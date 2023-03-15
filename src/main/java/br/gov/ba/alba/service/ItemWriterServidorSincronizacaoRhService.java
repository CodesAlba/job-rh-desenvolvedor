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

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;


@Service
public class ItemWriterServidorSincronizacaoRhService implements ItemWriter<ServidorSincronizacaoRh>  {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	


	@Override
	@Transactional(transactionManager = "transactionManager")
	public void write(List<? extends ServidorSincronizacaoRh> items) throws Exception {		
		 for(ServidorSincronizacaoRh o : items)    {		   
			 if (o.getCodigo() != null ) {
				 JpaItemWriter<ServidorSincronizacaoRh> writer =  new JpaItemWriterBuilder<ServidorSincronizacaoRh>()
		              .entityManagerFactory(factory)
		              .build();			 
				 writer.write(items);	 
			 }
		 }
	}

}
