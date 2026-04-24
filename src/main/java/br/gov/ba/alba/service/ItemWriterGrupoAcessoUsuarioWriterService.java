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

import br.gov.ba.al.albamodel.Usuario;

@Service
public class ItemWriterGrupoAcessoUsuarioWriterService implements ItemWriter<Usuario> {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	
	private JpaItemWriter<Usuario> writer;

	@Override
	@Transactional(transactionManager = "transactionManager")
	public void write(List<? extends Usuario> items) throws Exception {		
		 if (writer == null) {
			 writer = new JpaItemWriterBuilder<Usuario>()
	              .entityManagerFactory(factory)
	              .build();
			 writer.afterPropertiesSet();
		 }
		 writer.write(items);
	}

}
