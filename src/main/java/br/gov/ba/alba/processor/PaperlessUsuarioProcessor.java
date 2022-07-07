package br.gov.ba.alba.processor;


import javax.persistence.EntityManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repositorypaperless.UsuarioProcessoRepository;
import br.gov.ba.alba.service.PaperlessService;

public class PaperlessUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioProcesso> {	
	
	private static final Logger log = LoggerFactory.getLogger(PaperlessUsuarioProcessor.class);
	
    @Autowired
    @Qualifier("paperlessEntityManagerFactory")
    private EntityManagerFactory paperlessEntityManagerFactory;

	@Autowired
	private UsuarioProcessoRepository usuarioProcessoRepository;
	
	@Autowired
	private PaperlessService paperlessService;
	
	
	public UsuarioProcesso process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {  
		
		UsuarioProcesso usuarioProcesso = new UsuarioProcesso();

		UsuarioProcesso usuarioPaperless = usuarioProcessoRepository.buscarUsuarioPaperlessPorCadastro(servidorSincronizacaoRh.getCodigo());

		if (usuarioPaperless != null) {		
	        log.debug("-- PaperlessUsuarioProcessor -------------------->" +usuarioPaperless.getLoginUsuario()+" = "+usuarioPaperless.getCodDepartamento());
			usuarioProcesso = paperlessService.alterarUsuarioPaperless(servidorSincronizacaoRh, usuarioPaperless);
		}		
		return usuarioProcesso;
	}	

}
