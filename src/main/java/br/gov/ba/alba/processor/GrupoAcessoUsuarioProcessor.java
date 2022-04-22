package br.gov.ba.alba.processor;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.repository.GrupoRepository;
import br.gov.ba.alba.repository.UsuarioRepository;



public class GrupoAcessoUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, Usuario>{
	
	@Autowired
	private UsuarioRepository usuarioRepository;
	
	@Autowired
	private GrupoRepository grupoRepository;
	
	 @Override
	 public Usuario process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {
		 

		 
		 return null;
		 
	 }

}
