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
import br.gov.ba.alba.repositorycatraca.CredencialPessoaRepository;
import br.gov.ba.alba.repositorycatraca.CredencialRepository;
import br.gov.ba.alba.repositorycatraca.PessoaCatracaRepository;


@Service
public class CatracaCredencialPessoaWriterService implements ItemWriter<List<CredencialPessoa>> {
	
	@Autowired
	@Qualifier("catracaEntityManagerFactory") 
	private EntityManagerFactory factory;
	
	@Autowired
	private CredencialRepository credencialRepository;
	
	@Autowired
	private PessoaCatracaRepository pessoaCatracaRepository;
	
	@Autowired
	private CredencialPessoaRepository credencialPessoaRepository;
	
	
 
	@Override
	@Transactional(transactionManager = "catracaTransactionManager")
	public void write(List<? extends List<CredencialPessoa>> items) throws Exception {	
		
		PessoaCatraca pc = new PessoaCatraca();
		Credencial cr = new Credencial();
	
		 JpaItemWriter<CredencialPessoa> writer = new JpaItemWriter<>(); 
		 
		 for(List<CredencialPessoa> o : items)    {
			 writer.setEntityManagerFactory(factory);
			 writer.setUsePersist(true);
			 writer.afterPropertiesSet();
			 
			 if (!o.isEmpty()) {			 
					pc = o.get(0).getPessoaCatraca();
					cr = o.get(0).getCredencial();
					pessoaCatracaRepository.saveAndFlush(pc);
					credencialRepository.saveAndFlush(cr);
					o.get(0).getId().setCodigoCedencial(cr.getCodigo());
					o.get(0).getId().setCodigoPessoa(pc.getCodigo());
					credencialPessoaRepository.saveAndFlush(o.get(0));

					cr = o.get(1).getCredencial();
					credencialRepository.saveAndFlush(cr);
					o.get(1).getId().setCodigoPessoa(pc.getCodigo());
					o.get(1).getId().setCodigoCedencial(cr.getCodigo());
					credencialPessoaRepository.saveAndFlush(o.get(1));
					System.out.println("-- CREDENCIAL_PESSOA_INCLUIDA -->"+ cr.getCodigo()+" = "+pc.getCodigo());
			 }
//		     writer.write(o);			 
		 }
		
	}	

}
