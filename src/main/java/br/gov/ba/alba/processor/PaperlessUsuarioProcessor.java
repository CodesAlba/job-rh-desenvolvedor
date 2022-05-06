package br.gov.ba.alba.processor;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repository.LotacaoRepository;
import br.gov.ba.alba.repositorypaperless.UsuarioProcessoRepository;

public class PaperlessUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioProcesso> {
	
    @Autowired
    @Qualifier("paperlessEntityManagerFactory")
    EntityManagerFactory paperlessEntityManagerFactory;
	
	@Autowired
	UsuarioProcessoRepository usuarioProcessoRepository;
	
	
	public UsuarioProcesso process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {  
		
		UsuarioProcesso usuarioProcesso = new UsuarioProcesso();
	
		UsuarioProcesso usuarioPaperless = usuarioProcessoRepository.buscarUsuarioPaperlessPorCadastro(servidorSincronizacaoRh.getCodigo());

		if (!servidorSincronizacaoRh.getStatus().equals("A") && usuarioPaperless != null ) {			
			usuarioProcesso = inativarUsuarioPaperless(usuarioPaperless);
			System.out.println("===USUARIO===>"+usuarioProcesso.getLoginUsuario());
		}			
		return usuarioProcesso;
	}		
		

	private UsuarioProcesso inativarUsuarioPaperless(UsuarioProcesso usuarioPaperless ) {	
		int inativo = 0;
		
		if (usuarioPaperless.getSituacaoUsuario() != inativo) {
			usuarioPaperless.setSituacaoUsuario(inativo);				
			usuarioPaperless.setRespCriacaoUsuario("sincronização ALBA - Inativar Usuario");
			System.out.println("====>INATIVAR====>"+usuarioPaperless.getLoginUsuario()+" == "+usuarioPaperless.getNomeUsuario()+" == "+usuarioPaperless.getSituacaoUsuario());
		}
		return usuarioPaperless;
	}
	


}
