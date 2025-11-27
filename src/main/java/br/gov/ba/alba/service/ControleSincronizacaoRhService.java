package br.gov.ba.alba.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.launch.JobExecutionNotRunningException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;


@Service
public class ControleSincronizacaoRhService implements ControlUpdate {
	
	private static final Logger log = LoggerFactory.getLogger(ControleSincronizacaoRhService.class);
	
    @Autowired	
	@Qualifier("entityManagerFactory")
	private EntityManager manager;
	
	@Autowired
	JobOperator jobOperator;	
	
	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;
	
	

	
	@Override
	public void stopJobExecution(final Long jobExecutionId) throws NoSuchJobExecutionException, JobExecutionNotRunningException  {
		
		try {
		  jobOperator.stop(jobExecutionId);
			
		} catch (NoSuchJobExecutionException e1) {
		    e1.printStackTrace();
		    
		} catch (JobExecutionNotRunningException e1) {
		    e1.printStackTrace();
		}	    
	}
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void desmarcarIndicadorDeAtualizacao() {	  	
		
		List<ServidorSincronizacaoRh> listaServidoresMarcados = new ArrayList<ServidorSincronizacaoRh>();

		listaServidoresMarcados = servidorSincronizacaoRhRepository.buscarServidoresMarcadosParaAtualizacao();

		if (!listaServidoresMarcados.isEmpty()) {
			for (ServidorSincronizacaoRh servidorSincronizacaoRh : listaServidoresMarcados) {				
				Boolean atualizacaoOk = verificarSeUsuarioJaFoiAtualizado(servidorSincronizacaoRh);				
				if (atualizacaoOk) {
					servidorSincronizacaoRh.setIndicadorAtualizacao(0);
			        log.info("-- FinalizacaoSincronizacaoRhService -------------------->" +servidorSincronizacaoRh.getCodigo()+" = "+servidorSincronizacaoRh.getIndicadorAtualizacao()) ;
			        servidorSincronizacaoRhRepository.saveAndFlush(servidorSincronizacaoRh);
				}
			}
		}
	}
	
	
	public Boolean verificarSeUsuarioJaFoiAtualizado(ServidorSincronizacaoRh servidorSincronizacaoRh) {

		Boolean servidorAtualizado = true;

		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));		
		
		if (userAlbanet == null) {
			servidorAtualizado = false;			
		}		
		
		if (userAlbanet != null) {
			
			if (!(servidorSincronizacaoRh.getCpf() == null)) {
				if (userAlbanet.getCpf() == null) {
					servidorAtualizado = false;
				} else if (!servidorSincronizacaoRh.getCpf().replace(".", "").replace("-", "").trim()
						.equalsIgnoreCase(userAlbanet.getCpf().replace(".", "").replace("-", "").trim())) {
					servidorAtualizado = false;
				}
			}

			if (!(servidorSincronizacaoRh.getEmail() == null)) {
				if (userAlbanet.getEmail() == null) {
					servidorAtualizado = false;
			    } else if (!servidorSincronizacaoRh.getEmail().toLowerCase().trim().equals(userAlbanet.getEmail().trim().toLowerCase())						
						&& !(userAlbanet.getEmail().trim().contains("@alba.ba.gov.br"))
						&& !(userAlbanet.getEmail().trim().contains("@ALBA.BA.GOV.BR"))) {
					servidorAtualizado = false;
				}
			}

			if (!(servidorSincronizacaoRh.getNome() == null)
					&& !servidorSincronizacaoRh.getNome().trim().equalsIgnoreCase(userAlbanet.getNome().trim())) {
				servidorAtualizado = false;
			}

			if (!(servidorSincronizacaoRh.getStatus() == null)
					&& !servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(userAlbanet.getStatus().trim())) {
				servidorAtualizado = false;
			}

			if (!(servidorSincronizacaoRh.getUnidade_id() == null)
					&& !servidorSincronizacaoRh.getUnidade_id().equals(userAlbanet.getCodigoUnidade())) {
				servidorAtualizado = false;
			}
			
			if (!userAlbanet.isSincronizacao()) {
				servidorAtualizado = true; 
			}
			
			
		}
		return servidorAtualizado;
	}
	@Override
	public boolean verificarSeExistemIndicadoresMarcadosParaAtualizacao() {	
		
		boolean temIndicadorMarcado = false;
		
		List<ServidorSincronizacaoRh> listaServidoresMarcados = new ArrayList<ServidorSincronizacaoRh>();

		listaServidoresMarcados = servidorSincronizacaoRhRepository.buscarServidoresMarcadosParaAtualizacao();
		
		if (!listaServidoresMarcados.isEmpty()) {
			temIndicadorMarcado = true;
		}		
		return temIndicadorMarcado;
	}
	
	@Override
	public boolean verificarJobExecution() {	
		
		boolean temParalelismo = false;

		String jobIdExecution = servidorSincronizacaoRhRepository.buscarJobIdExecution();		
		Long jobId = Long.valueOf(jobIdExecution) - 1;
		
		String status = servidorSincronizacaoRhRepository.buscarStatusUltimoJobIdExecution(jobId);	
		if (status != null)   {
			temParalelismo = true;
		}		
		return temParalelismo;
	}

	
	
}
	


