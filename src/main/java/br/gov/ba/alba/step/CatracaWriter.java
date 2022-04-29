package br.gov.ba.alba.step;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.TransactionManager;

import br.gov.ba.al.catraca.CredencialPessoa;

@Component
public class CatracaWriter   {
	
	@Autowired
	@Qualifier("catracaEntityManagerFactory") 
	EntityManagerFactory catracaEntityManagerFactory;
	
	@Autowired
	@Qualifier("catracaTransactionManager") 
	private TransactionManager catracaTransactionManager;

	@Qualifier("catracaItemWriter")
	@Bean
	public ItemWriter<List<CredencialPessoa>> catracaItemWriter()   throws Exception {
		
	  JpaItemWriter<CredencialPessoa> itemWriter = new JpaItemWriter<>(); 
	  
//	  JpaItemWriter<CredencialPessoa> itemWriter = new JpaItemWriterBuilder<CredencialPessoa>()
//			  .entityManagerFactory(catracaEntityManagerFactory)
//		      .build();
	  
	  itemWriter.setEntityManagerFactory(catracaEntityManagerFactory);	  
	  itemWriter.setUsePersist(true);
	  itemWriter.afterPropertiesSet();	
	  
	  List<CredencialPessoa> itens = new ArrayList<CredencialPessoa>();
	  itemWriter.write(itens);	
		  
	  return null;
	}
	
}	


	



//@Qualifier("catracaItemWriter")
//@Bean
//public ItemWriter<List<CredencialPessoa>> catracaItemWriter() {
//      return new JpaItemWriterList();
//}
//
//	
//	@Qualifier("catracaItemWriter")
//	@Bean
//	public void write(List<PessoaCatraca> catracaItemWriter) {	
//		
//		 JpaItemWriter<PessoaCatraca> writer = new JpaItemWriter<>();	
//			
//		 writer.write(catracaItemWriter);
//		 
//	
//	}
	
	
//	@Qualifier("usuarioAlbanetItemWriter")
//	@Bean
//	public ItemWriter<UsuarioAlbanet> writerJpaUsuario() {
//	      return new JpaItemWriterBuilder<UsuarioAlbanet>()
//	              .entityManagerFactory(entityManagerFactory)
//	              .build();
//	}
	
//	public ItemWriter<List<CredencialPessoa>> writerJpaCatraca() {
//	      return new JpaItemWriterBuilder<List<CredencialPessoa>>()
//	              .entityManagerFactory(catracaEntityManagerFactory)
//	              .build();
//	}
	
	    


