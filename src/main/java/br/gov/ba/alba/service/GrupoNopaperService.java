package br.gov.ba.alba.service;

import javax.persistence.EntityManagerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.alba.repository.GrupoNopaperRepository;

@Service
public class GrupoNopaperService {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	@Autowired
	private GrupoNopaperRepository grupoNopaperRepository;
	
	@Transactional(transactionManager = "transactionManager")
	public void salvarGrupoNopaper(GrupoNopaper grupo) {
		
		GrupoNopaper grupoNopaper = new GrupoNopaper();
		grupoNopaper = grupo;
		
		grupoNopaperRepository.save(grupoNopaper);		
	}

}
