package br.gov.ba.alba.processor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.paperless.Perfil;
import br.gov.ba.al.paperless.PerfilUsuario;
import br.gov.ba.al.paperless.PerfilUsuarioId;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repository.LotacaoRepository;
import br.gov.ba.alba.repositorypaperless.PerfilRepository;
import br.gov.ba.alba.repositorypaperless.UsuarioProcessoRepository;


public class PaperlessUsuarioPerfilProcessor implements ItemProcessor<ServidorSincronizacaoRh, List<PerfilUsuario>> {
	
    @Autowired
    @Qualifier("paperlessEntityManagerFactory")
    private EntityManagerFactory paperlessEntityManagerFactory;
	
	@Autowired
	private UsuarioProcessoRepository usuarioProcessoRepository;
	
	@Autowired
	private PerfilRepository perfilRepository;
	
	@Autowired
	private LotacaoRepository lotacaoRepository;
	
	
	
	public List<PerfilUsuario> process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {  
		
		PerfilUsuario perfilUsuario = new PerfilUsuario();
		
		List<PerfilUsuario> listaPerfilUsuarios = new ArrayList<PerfilUsuario>();	
	
		UsuarioProcesso usuarioPaperless = usuarioProcessoRepository.buscarUsuarioPaperlessPorCadastro(servidorSincronizacaoRh.getCodigo());

		if (servidorSincronizacaoRh.getStatus().equals("A")  &&  usuarioPaperless == null) {
			usuarioPaperless = setarUsuarioPaperless(servidorSincronizacaoRh);
			perfilUsuario = setarPerfilUsuarioPaperless(usuarioPaperless);
			listaPerfilUsuarios.add(perfilUsuario);
		}	
		
		return listaPerfilUsuarios;
	}	


	private UsuarioProcesso setarUsuarioPaperless(ServidorSincronizacaoRh servidorSincronizacaoRh) {	
	
		UsuarioProcesso usuarioPaperless = new UsuarioProcesso();		
		
		int situacaoUsuarioAtivo = 1;
		long indefinido = 1l;
		usuarioPaperless.setCodTipoUsuario(indefinido);
		usuarioPaperless.setCpfUsuario(servidorSincronizacaoRh.getCpf());
		usuarioPaperless.setLoginUsuario(servidorSincronizacaoRh.getCodigo());
		usuarioPaperless.setNomeUsuario(servidorSincronizacaoRh.getNome());
		usuarioPaperless.setSituacaoUsuario(situacaoUsuarioAtivo);	
		usuarioPaperless.setRespCriacaoUsuario("Job Batch ALBA");
		List<Lotacao> listaDTOLotacao  = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
		usuarioPaperless.setCodDepartamento(Long.getLong(listaDTOLotacao.get(0).getCodigo()));	
		
		return usuarioPaperless;
	}
	
	
	private PerfilUsuario   setarPerfilUsuarioPaperless(UsuarioProcesso usuarioPaperless) {
		
		PerfilUsuario perfilUsuario = new PerfilUsuario();
		PerfilUsuarioId perfilUsuarioId = new PerfilUsuarioId();
	
		Optional<Perfil> perfilServidor = perfilRepository.findById(2l);
	
		perfilUsuarioId.setPerfil(perfilServidor.get());
		perfilUsuarioId.setUsuarioProcesso(usuarioPaperless);
		perfilUsuarioId.setDataCriacao(LocalDateTime.now());		
		perfilUsuario.setId(perfilUsuarioId);
	
		return perfilUsuario;	
	}

}
