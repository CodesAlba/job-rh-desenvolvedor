package br.gov.ba.alba.service;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.catraca.Credencial;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.catraca.PessoaCatraca;
import br.gov.ba.al.paperless.PerfilUsuario;
import br.gov.ba.alba.repositorycatraca.CredencialPessoaRepository;
import br.gov.ba.alba.repositorycatraca.CredencialRepository;
import br.gov.ba.alba.repositorycatraca.PessoaCatracaRepository;


@Service
public class PaperlessPerfilUsuarioWriterService implements ItemWriter<List<PerfilUsuario>> {
	
	@Autowired
	@Qualifier("paperlessEntityManagerFactory") 
	private EntityManagerFactory factory;	
	
 
	@Override
	@Transactional(transactionManager = "paperlessEntityManagerFactory")
	public void write(List<? extends List<PerfilUsuario>> items) throws Exception {	
	
		 JpaItemWriter<PerfilUsuario> writer = new JpaItemWriter<>(); 
		 
		 for(List<PerfilUsuario> o : items)    {
			 writer.setEntityManagerFactory(factory);
			 writer.setUsePersist(true);
			 writer.afterPropertiesSet();
		     writer.write(o);			 
		 }
		
	}	

}
