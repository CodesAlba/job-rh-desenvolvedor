package br.gov.ba.alba.service;


import javax.persistence.EntityManagerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.alba.repository.UnidadeNopaperRepository;

@Service
public class UnidadeNopaperService {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	@Autowired
	private UnidadeNopaperRepository unidadeNopaperRepository;
	
	
	@Transactional(transactionManager = "transactionManager")
	public void salvarUnidadeNopaper(UnidadeNopaper unidade) {
		
		UnidadeNopaper unidadeNopaper = new UnidadeNopaper();
		unidadeNopaper = unidade;
		
		unidadeNopaperRepository.save(unidadeNopaper);		
	}

}
