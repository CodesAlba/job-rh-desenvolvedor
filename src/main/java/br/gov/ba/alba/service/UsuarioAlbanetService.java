package br.gov.ba.alba.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.processor.AlbanetProcessor;
import br.gov.ba.alba.repository.LotacaoRepository;

@Service
public class UsuarioAlbanetService {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	
	@Autowired
	private LotacaoRepository lotacaoRepository;
	
	public static String  LOTACAO_NAO_IDENTIFICADA   = "CP";
	
	private static final Logger log = LoggerFactory.getLogger(AlbanetProcessor.class);
	
	
	public UsuarioAlbanet setarDadosDoUsuarioAlbanet(ServidorSincronizacaoRh servidorSincronizacaoRh) {		
		
		UsuarioAlbanet userAlbanet =  new UsuarioAlbanet();
		
        log.info("-- AlbanetProcessor -- ALBANET ------------------>" + servidorSincronizacaoRh.getCodigo() );
		
		if ( (servidorSincronizacaoRh.getLotacao_id() == null)  ||  (servidorSincronizacaoRh.getLotacao_id().equals(0L) )  ) {
			Optional<Lotacao> semLotacao = lotacaoRepository.findById(LOTACAO_NAO_IDENTIFICADA);	
			userAlbanet.setLotacao(semLotacao.get());
	        log.info("-- AlbanetProcessor -- SEM LOTACAO ------------------>" + servidorSincronizacaoRh.getCodigo() );
		} else {		
			List<Lotacao> listaDTOLotacao = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
			if (!listaDTOLotacao.isEmpty()) {
				userAlbanet.setLotacao(listaDTOLotacao.get(0));
			}
		}
		
		if (userAlbanet.getDataAdmissao() == null)	{		
			userAlbanet.setDataAdmissao(LocalDate.now());
		}
		
		if ((userAlbanet.getDataDemissao() == null) && (servidorSincronizacaoRh.getStatus().contains("D"))) {
			userAlbanet.setDataDemissao(LocalDate.now());
		}
		
		userAlbanet.setCodigo(Long.valueOf(servidorSincronizacaoRh.getCodigo()));
		userAlbanet.setCpf(servidorSincronizacaoRh.getCpf());
		userAlbanet.setNome(servidorSincronizacaoRh.getNome());
		userAlbanet.setStatus(servidorSincronizacaoRh.getStatus());
		userAlbanet.setCodigoUnidade(servidorSincronizacaoRh.getUnidade_id());
		userAlbanet.setRefeitorio("N");
		userAlbanet.setEmail(servidorSincronizacaoRh.getEmail());
		userAlbanet.setSincronizacao(true);

		return userAlbanet;
		
	}
	
	
}
