package br.gov.ba.alba.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.processor.AlbanetProcessor;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;


@Service
public class FinalizacaoSincronizacaoRhService implements ControlUpdate {
	
	private static final Logger log = LoggerFactory.getLogger(FinalizacaoSincronizacaoRhService.class);
	
    @Autowired	
	@Qualifier("entityManagerFactory")
	private EntityManager manager;
	
	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	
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
			        log.debug("-- FinalizacaoSincronizacaoRhService -------------------->" +servidorSincronizacaoRh.getCodigo()+" = "+servidorSincronizacaoRh.getIndicadorAtualizacao()) ;
				}
			}
			servidorSincronizacaoRhRepository.saveAll(listaServidoresMarcados);
		}
	}
	
	
	public Boolean verificarSeUsuarioJaFoiAtualizado(ServidorSincronizacaoRh servidorSincronizacaoRh) {

		Boolean servidorAtualizado = true;

		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));
		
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
				} else if (!servidorSincronizacaoRh.getEmail().trim().equals(userAlbanet.getEmail().trim())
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
		}
		return servidorAtualizado;
	}
	
	
}
	


