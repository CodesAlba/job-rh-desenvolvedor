package br.gov.ba.alba.processor;


import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repositorypaperless.UsuarioProcessoRepository;
import br.gov.ba.alba.service.PaperlessService;

public class PaperlessUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioProcesso> {	
	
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
			System.out.println("-- USUARIO PAPERLESS1 -->"+usuarioPaperless.getLoginUsuario()+" = "+usuarioPaperless.getCodDepartamento());
			usuarioProcesso = paperlessService.alterarUsuarioPaperless(servidorSincronizacaoRh, usuarioPaperless);
		}		
		return usuarioProcesso;
	}	

}
