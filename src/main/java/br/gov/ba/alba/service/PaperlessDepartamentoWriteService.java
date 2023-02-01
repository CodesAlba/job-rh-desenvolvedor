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

import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.paperless.DepartamentoUsuario;

@Service
public class PaperlessDepartamentoWriteService implements ItemWriter<DepartamentoUsuario>  {
	
	@Autowired
	@Qualifier("paperlessEntityManagerFactory") 
	private EntityManagerFactory factory;	


	@Override
	@Transactional(transactionManager = "paperlessTransactionManager")
	public void write(List<? extends DepartamentoUsuario> items) throws Exception {
		
		 for(DepartamentoUsuario o : items)    {		   
			 if (o.getCodDepartamentoCliente() != null ) {
				 JpaItemWriter<DepartamentoUsuario> writer =  new JpaItemWriterBuilder<DepartamentoUsuario>()
		              .entityManagerFactory(factory)
		              .build();			 
				 writer.write(items);
				 System.out.println("===================DEPARTAMENTO ==================>"+o.getNomeDepartamento()+ " = "+ o.getCodDepartamentoCliente()+ " = "+ o.getCodDepartamento());
			 }
		 }
	}
	
}
