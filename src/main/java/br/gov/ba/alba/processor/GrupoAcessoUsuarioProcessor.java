package br.gov.ba.alba.processor;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.acessoalba.Grupo;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.repository.GrupoRepository;
import br.gov.ba.alba.repository.UsuarioRepository;



public class GrupoAcessoUsuarioProcessor implements ItemProcessor<ServidorSincronizacaoRh, Usuario>{
	
	private static final Logger log = LoggerFactory.getLogger(GrupoAcessoUsuarioProcessor.class);
	
	@Autowired
	private UsuarioRepository usuarioRepository;
	
	@Autowired
	private GrupoRepository grupoRepository;
	
	 @Override
	 public Usuario process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {
		 
		Optional<Usuario> usuarioIntranet = usuarioRepository.buscarUsuarioPorLogin(servidorSincronizacaoRh.getCodigo());
			
		if (usuarioIntranet.isPresent()) {

			System.out.println("===================USUARIO 1====================" + usuarioIntranet.get().getLogin());

			if (usuarioIntranet.get().getGrupos().isEmpty()) {

				log.info("-- GrupoAcessoUsuarioProcessor -------------------->" + servidorSincronizacaoRh.getCodigo());
				List<Grupo> listaGrupos = grupoRepository.buscarGrupoPorNome();
				usuarioIntranet.get().setGrupos(listaGrupos);
				return usuarioIntranet.get();
			}
		}

		if (!usuarioIntranet.isPresent()) {
			log.error("######## Usuario não encontrado na Intranet ");
		}
		return null;
	}

}
