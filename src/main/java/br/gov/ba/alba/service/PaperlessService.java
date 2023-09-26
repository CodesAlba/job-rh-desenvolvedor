package br.gov.ba.alba.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManagerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.DepartamentoUsuario;
import br.gov.ba.al.paperless.Perfil;
import br.gov.ba.al.paperless.PerfilUsuario;
import br.gov.ba.al.paperless.PerfilUsuarioId;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repository.LotacaoRepository;
import br.gov.ba.alba.repositorypaperless.DepartamentoUsuarioRepository;
import br.gov.ba.alba.repositorypaperless.PerfilRepository;


@Service
public class PaperlessService {    
	
	static final Long REDA_REG_ESP_DE_DIREITO_ADMINISTRAT  = 1024l;
	
    @Autowired
    @Qualifier("paperlessEntityManagerFactory")
    private EntityManagerFactory paperlessEntityManagerFactory;
  
    @Autowired
	private PerfilRepository perfilRepository;
	
	@Autowired
	private LotacaoRepository lotacaoRepository;	
	
	@Autowired
	private DepartamentoUsuarioRepository departamentoUsuarioRepository;
	
	
	
	
	public UsuarioProcesso alterarUsuarioPaperless(ServidorSincronizacaoRh servidorSincronizacaoRh, UsuarioProcesso usuarioPaperless) {

		UsuarioProcesso usuarioProcesso = new UsuarioProcesso();

		if (!servidorSincronizacaoRh.getStatus().equals("A")) {
			usuarioProcesso = inativarUsuarioPaperless(usuarioPaperless);			
		}
		
		if (servidorSincronizacaoRh.getStatus().equals("A") 
				&& !servidorSincronizacaoRh.getLotacao_id().equals(REDA_REG_ESP_DE_DIREITO_ADMINISTRAT) ) {
			usuarioProcesso = mudancaDeDepartamentoUsuarioPaperless(servidorSincronizacaoRh, usuarioPaperless);			
		}
		
		return usuarioProcesso;	
	}
	
	
	public List<PerfilUsuario> incluirUsuarioPaperless(ServidorSincronizacaoRh servidorSincronizacaoRh) {

		UsuarioProcesso usuarioProcesso = new UsuarioProcesso();
		
		PerfilUsuario perfilUsuario = new PerfilUsuario();
		
		List<PerfilUsuario> listaPerfilUsuarios = new ArrayList<PerfilUsuario>();
		
		if (servidorSincronizacaoRh.getStatus().equals("A") 
				&& (!servidorSincronizacaoRh.getCpf().isEmpty())
				&& (!servidorSincronizacaoRh.getNome().isEmpty())
				&& (servidorSincronizacaoRh.getLotacao_id() != null)) {
				usuarioProcesso = setarUsuarioPaperless(servidorSincronizacaoRh);
				if (usuarioProcesso != null) {
					perfilUsuario = setarPerfilUsuarioPaperless(usuarioProcesso);
					listaPerfilUsuarios.add(perfilUsuario);
				}
		}		
		return listaPerfilUsuarios;
	}
	
	
	private UsuarioProcesso inativarUsuarioPaperless(UsuarioProcesso usuarioPaperless ) {	
		int inativo = 0;
		
		if (usuarioPaperless.getSituacaoUsuario() != inativo) {
			usuarioPaperless.setSituacaoUsuario(inativo);				
			usuarioPaperless.setRespCriacaoUsuario("sincronização ALBA - Inativar Usuario");
			System.out.println("-- INATIVAR -->"+usuarioPaperless.getLoginUsuario()+" == "+usuarioPaperless.getNomeUsuario()+" == "+usuarioPaperless.getSituacaoUsuario());
		}
		return usuarioPaperless;
	}
	
	private UsuarioProcesso mudancaDeDepartamentoUsuarioPaperless(ServidorSincronizacaoRh servidorSincronizacaoRh, UsuarioProcesso usuarioPaperless ) {	
	  	
  		List<Lotacao> listaLotacao  = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
  		  		
		if   (!listaLotacao.isEmpty() ) {
			DepartamentoUsuario departamento = departamentoUsuarioRepository.buscarDepartamentoPorCodigo(listaLotacao.get(0).getCodigo());	
			
			if  (departamento != null)  {
				
				if  (usuarioPaperless.getCodDepartamento() ==  null )   {
					usuarioPaperless.setCodDepartamento(departamento.getCodDepartamento());	
				}
				if   (!usuarioPaperless.getCodDepartamento().equals(departamento.getCodDepartamento()))   {
			    	usuarioPaperless.setCodDepartamento(departamento.getCodDepartamento());		
			    }
			 }
		}	    
		return usuarioPaperless;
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
		
		if (servidorSincronizacaoRh.getEmail() == null ) {
			usuarioPaperless.setEmailUsuario(servidorSincronizacaoRh.getEmail());
		}else {
			usuarioPaperless.setEmailUsuario(servidorSincronizacaoRh.getEmail().toLowerCase());
		}
		usuarioPaperless.setRespCriacaoUsuario("Job Batch ALBA");
		
		List<Lotacao> listaDTOLotacao  = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
		if (!listaDTOLotacao.isEmpty()) {
			DepartamentoUsuario departamento = departamentoUsuarioRepository.buscarDepartamentoPorCodigo(listaDTOLotacao.get(0).getCodigo());			
			if (departamento != null) {
				usuarioPaperless.setCodDepartamento(departamento.getCodDepartamento());
			}
			return usuarioPaperless;
		}		
		return null;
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
