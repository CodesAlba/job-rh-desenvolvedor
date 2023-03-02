package br.gov.ba.alba.service;
import java.time.LocalDateTime;

import javax.persistence.EntityManagerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.producao.LogJobSync;
import br.gov.ba.alba.repository.LogJobSyncRepository;




@Service
public class LogService { 
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	@Autowired
	private LogJobSyncRepository logJobSyncRepository;	
	
	
	@Transactional(transactionManager = "transactionManager")
	public void gerarLog(Integer login, String logWS, String logAlbanet) {
		
		LogJobSync logJobSync = new LogJobSync();

		logJobSync.setUsuario(login);
		logJobSync.setLogWs(logWS);
		logJobSync.setLogAlbanet(logAlbanet);		
	    LocalDateTime localDateTime = LocalDateTime.now();
		logJobSync.setDataUltimaSincronizacao(localDateTime);
		
		logJobSyncRepository.save(logJobSync);		
	}
	
}
