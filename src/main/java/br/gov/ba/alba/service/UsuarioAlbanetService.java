package br.gov.ba.alba.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.LotacaoRepository;

@Service
public class UsuarioAlbanetService {
	
	public static String  LOTACAO_NAO_IDENTIFICADA   = "CP";
	static final Long REDA_REG_ESP_DE_DIREITO_ADMINISTRAT  = 1024l;
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	@Autowired
	private LotacaoRepository lotacaoRepository;
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	private static final Logger log = LoggerFactory.getLogger(AlbanetProcessor.class);
	
	
	
	public UsuarioAlbanet setarDadosDoUsuarioAlbanet(ServidorSincronizacaoRh servidorSincronizacaoRh) {	
		
        log.info("-- AlbanetProcessor -- ALBANET INCLUIR ------------------>" + servidorSincronizacaoRh.getCodigo() );
		
		UsuarioAlbanet userAlbanet = new UsuarioAlbanet(); 		
		Lotacao  lotacao = verificarLotacaoDoUsuario(servidorSincronizacaoRh);
		userAlbanet.setLotacao(lotacao);
		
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
		
		if (servidorSincronizacaoRh.getEmail() == null ) {
			userAlbanet.setEmail(gerarEmail().toLowerCase());
			userAlbanet.setEmailRh(userAlbanet.getEmail());
	        log.info("-- email    ------------------>" + userAlbanet.getEmail() );
	        log.info("-- email RH ------------------>" + userAlbanet.getEmailRh() );
		} else {
			userAlbanet.setEmail(servidorSincronizacaoRh.getEmail().toLowerCase());	
			userAlbanet.setEmailRh(servidorSincronizacaoRh.getEmail().toLowerCase());	
	        log.info("-- email    ------------------>" + userAlbanet.getEmail() );
	        log.info("-- email RH ------------------>" + userAlbanet.getEmailRh() );
		}
		
		userAlbanet.setSincronizacao(true);

		return userAlbanet;		
	}
	
	public UsuarioAlbanet setarDadosDoUsuarioAlbanetUpdate(UsuarioAlbanet userAlbanet , ServidorSincronizacaoRh servidorSincronizacaoRh) {	
		
        log.info("-- AlbanetProcessor UPDATE -- ALBANET ------------------>" + servidorSincronizacaoRh.getCodigo() );
		
		Lotacao  lotacao = verificarLotacaoDoUsuario(servidorSincronizacaoRh);
		userAlbanet.setLotacao(lotacao);
		
		if (userAlbanet.getDataAdmissao() == null)	{		
			userAlbanet.setDataAdmissao(LocalDate.now());
		}
		
		if ((userAlbanet.getDataDemissao() == null) && (servidorSincronizacaoRh.getStatus().contains("D"))) {
			userAlbanet.setDataDemissao(LocalDate.now());
		}
		
		if (servidorSincronizacaoRh.getEmail() == null ) {
			userAlbanet.setEmailRh(gerarEmail().toLowerCase());		
	        log.info("-- email    ------------------>" + userAlbanet.getEmail() );
	        log.info("-- email RH ------------------>" + userAlbanet.getEmailRh() );
		} else {
			userAlbanet.setEmailRh(servidorSincronizacaoRh.getEmail().toLowerCase());		
	        log.info("-- email    ------------------>" + userAlbanet.getEmail() );
	        log.info("-- email RH ------------------>" + userAlbanet.getEmailRh() );
		}
		
		userAlbanet.setCodigo(Long.valueOf(servidorSincronizacaoRh.getCodigo()));
		userAlbanet.setCpf(servidorSincronizacaoRh.getCpf());
		userAlbanet.setNome(servidorSincronizacaoRh.getNome());
		userAlbanet.setStatus(servidorSincronizacaoRh.getStatus());
		userAlbanet.setCodigoUnidade(servidorSincronizacaoRh.getUnidade_id());
		userAlbanet.setRefeitorio("N");

		userAlbanet.setSincronizacao(true);

		return userAlbanet;		
	}
	
	
	public Lotacao  verificarLotacaoDoUsuario(ServidorSincronizacaoRh servidorSincronizacaoRh) {
		
		Lotacao lotacao = new Lotacao();
		
		if ( (servidorSincronizacaoRh.getLotacao_id() == null)  ||  (servidorSincronizacaoRh.getLotacao_id().equals(0L) )  ) {
			Optional<Lotacao> semLotacao = lotacaoRepository.findById(LOTACAO_NAO_IDENTIFICADA);	
			lotacao = semLotacao.get();
		} else {	
			List<Lotacao> listaDTOLotacao = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
			if (!listaDTOLotacao.isEmpty() ) { 
				lotacao = listaDTOLotacao.get(0);
			}
		}		
		
		if (lotacao.equals(REDA_REG_ESP_DE_DIREITO_ADMINISTRAT) ) {
			UsuarioAlbanet usuarioReda = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));
			if (usuarioReda != null) {
				lotacao = usuarioReda.getLotacao();
			}				
		}
		
		return lotacao;
	}
	
	
	
	public String    tratarEmail(String email) {

		if (email == null ) {
			email = gerarEmail();
		}
		return email;
	}
	

    public String gerarEmail() {
    	
    	String email = null;
    	
        UUID uuid = UUID.randomUUID();

        String uuidString = uuid.toString();
        
		email = uuidString + "@jobrh.ba.gov.br";
		
		System.out.println("===== Usuario sem email. Email gerado pelo JOB ====> " + email );
		
		return email;
		
	}
	
	
}
