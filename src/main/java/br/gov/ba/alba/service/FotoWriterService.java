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

import br.gov.ba.al.albamodel.producao.Foto;

@Service
public class FotoWriterService implements ItemWriter<Foto> {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void write(List<? extends Foto> items) throws Exception {		
		 for(Foto o : items)    {		   
			 if (o.getCodigo() != null ) {
				 
				 if (o.getConteudo().length < 5300000) {
					 JpaItemWriter<Foto> writer =  new JpaItemWriterBuilder<Foto>().entityManagerFactory(factory).build();			 
					 writer.write(items);	
				 }else {
					 System.out.println("===========================================================FOTO MAIOR QUE 5300000========="+o.getConteudo().length );
				 }
			 }
		 }
	}

}
