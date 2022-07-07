package br.gov.ba.alba.processor;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.PerfilUsuario;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repositorypaperless.UsuarioProcessoRepository;
import br.gov.ba.alba.service.PaperlessService;


public class PaperlessUsuarioPerfilProcessor implements ItemProcessor<ServidorSincronizacaoRh, List<PerfilUsuario>> {
	
	private static final Logger log = LoggerFactory.getLogger(PaperlessUsuarioPerfilProcessor.class);
	
    @Autowired
    @Qualifier("paperlessEntityManagerFactory")
    private EntityManagerFactory paperlessEntityManagerFactory;
	
	@Autowired
	private UsuarioProcessoRepository usuarioProcessoRepository;
	
	@Autowired
	private PaperlessService paperlessService;
	
	
	
	public List<PerfilUsuario> process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {  
		
		
		List<PerfilUsuario> listaPerfilUsuarios = new ArrayList<PerfilUsuario>();	
	
		UsuarioProcesso usuarioPaperless = usuarioProcessoRepository.buscarUsuarioPaperlessPorCadastro(servidorSincronizacaoRh.getCodigo());

		if (usuarioPaperless == null) {
	        log.debug("-- PaperlessUsuarioPerfilProcessor -------------------->" + servidorSincronizacaoRh.getCodigo());
			listaPerfilUsuarios = paperlessService.incluirUsuarioPaperless(servidorSincronizacaoRh);
		}	
		
		return listaPerfilUsuarios;
	}	




}
