package br.gov.ba.alba.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.catraca.Credencial;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.catraca.CredencialPessoaId;
import br.gov.ba.al.catraca.PessoaCatraca;
import br.gov.ba.alba.repositorycatraca.PessoaCatracaRepository;

@Service
public class CatracaService  {
	
	public static final Long SITUACAO_CATRACA_LIBERADA = 11l;
	public static final Long SITUACAO_CATRACA_BLOQUEADA = 12l;	
	
	@Autowired
	private PessoaCatracaRepository pessoaCatracaRepository;
	
	
	
	public PessoaCatraca setarNomeStatusPessoaCatraca(PessoaCatraca pessoaCatraca, ServidorSincronizacaoRh servidorSincronizacaoRh) {			
		Long situacaoCatracaLiberada  = 11l;
		Long situacaoCatracaBloqueada = 12l;
		String ativo = "A";		
		
		Long situacaoCatracaVacinado = null;		
		
  		if ( !(servidorSincronizacaoRh.getNome() == null)	&&  
  			 !servidorSincronizacaoRh.getNome().trim().equalsIgnoreCase(pessoaCatraca.getNome().trim()) ) {
			pessoaCatraca.setNome(servidorSincronizacaoRh.getNome());	
		}		
		if ( servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(ativo)  &&  
			!pessoaCatraca.getSituacao().equals(situacaoCatracaLiberada)) {
			pessoaCatraca.setSituacao(situacaoCatracaLiberada);	
			pessoaCatraca.setPerfilAcesso(1l);
		}		
		if ( !servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(ativo)  &&  
			 !pessoaCatraca.getSituacao().equals(situacaoCatracaBloqueada)) {
			pessoaCatraca.setSituacao(situacaoCatracaBloqueada);	
		}	
		
		if ( servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(ativo) ) {
			situacaoCatracaVacinado = autorizacaoCatracaPorVacina(servidorSincronizacaoRh);
			if (situacaoCatracaVacinado != null) {
			pessoaCatraca.setSituacao(situacaoCatracaVacinado);
			}
		}
		return pessoaCatraca;
		
	}
	
	public PessoaCatraca setarPessoaCatracaCompleta(Long matricula, ServidorSincronizacaoRh servidorSincronizacaoRh) {	
		
		PessoaCatraca pessoaCatraca = new PessoaCatraca();
		
		Long situacaoCatracaVacinado = null;
		
		Long situacaoCatracaLiberada  = 11l;
		Long situacaoCatracaBloqueada = 12l;
		String ativo = "A";		
		
		pessoaCatraca.setMatricula(matricula);
		pessoaCatraca.setNome(servidorSincronizacaoRh.getNome());
		pessoaCatraca.setEstruturaOrganizacional(1l);
		pessoaCatraca.setEstruturaOrganizacionalEmpresa(238l);
		pessoaCatraca.setPerfilAcesso(1l);
		
		if ( servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(ativo)) {
			pessoaCatraca.setSituacao(situacaoCatracaLiberada);	
		}		
		if ( !servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(ativo)) {
			pessoaCatraca.setSituacao(situacaoCatracaBloqueada);	
		}	
		
		if ( servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(ativo) ) {
			situacaoCatracaVacinado = autorizacaoCatracaPorVacina(servidorSincronizacaoRh);
			if (situacaoCatracaVacinado != null) {
			pessoaCatraca.setSituacao(situacaoCatracaVacinado);
			}
		}		
		return pessoaCatraca;		
	}
	
	public Credencial setarCredencialCrachaVelho(Long matricula, PessoaCatraca pessoaCatraca , ServidorSincronizacaoRh servidorSincronizacaoRh) {			
		Credencial credencial = new Credencial();		
		credencial.setNumeroCredencial(matricula);
		credencial.setTipoCredencial(1l);
		credencial.setTipoTecnologia(1l);
		credencial.setEstruturaOrganizacional(1l);		
		credencial.setTipoMaster(0l);
		credencial.setCredencialPublica(0l);
		credencial.setReentrada(0l);		
		return credencial;
	}
	
	public CredencialPessoa setarCredencialPessoaCrachaVelho(Credencial credencial, PessoaCatraca pessoaCatraca , ServidorSincronizacaoRh servidorSincronizacaoRh) {			
		CredencialPessoaId credencialPessoaId = new CredencialPessoaId();
		CredencialPessoa credencialPessoa = new CredencialPessoa();			
		credencialPessoaId.setDataInicio(LocalDateTime.now());	
		credencialPessoa.setCredencial(credencial);
		credencialPessoa.setPessoaCatraca(pessoaCatraca);
		credencialPessoa.setFlPermanente(1l);
		credencialPessoa.setTipoTecnologia(1l);
		credencialPessoa.setId(credencialPessoaId);		
		return credencialPessoa;
	}
	
	public Credencial setarCredencialCrachaNovoQrCode(String matricula, PessoaCatraca pessoaCatraca , ServidorSincronizacaoRh servidorSincronizacaoRh) {		
		Credencial credencial = new Credencial();	
		credencial.setNumeroCredencial(Long.valueOf(matricula));
		credencial.setTipoCredencial(1l);
		credencial.setTipoTecnologia(3l);
		credencial.setEstruturaOrganizacional(1l);		
		credencial.setTipoMaster(0l);
		credencial.setCredencialPublica(0l);
		credencial.setReentrada(0l);		
		return credencial;
	}	
	
	public CredencialPessoa setarCredencialPessoaCrachaNovoQrCode(Credencial credencial, PessoaCatraca pessoaCatraca , ServidorSincronizacaoRh servidorSincronizacaoRh) {		
		CredencialPessoaId credencialPessoaId = new CredencialPessoaId();
		CredencialPessoa credencialPessoa = new CredencialPessoa();			
		credencialPessoaId.setDataInicio(LocalDateTime.now());	
		credencialPessoa.setCredencial(credencial);
		credencialPessoa.setPessoaCatraca(pessoaCatraca);
		credencialPessoa.setFlPermanente(1l);
		credencialPessoa.setTipoTecnologia(3l);
		credencialPessoa.setId(credencialPessoaId);
		credencialPessoa.setId(credencialPessoaId);		
		return credencialPessoa;
	}

	
	public Long autorizacaoCatracaPorVacina(ServidorSincronizacaoRh servidorSincronizacaoRh) {
		Long situacaoCatraca = null;
		
		if (servidorSincronizacaoRh.getVacinado() != null) {
			if (servidorSincronizacaoRh.getVacinado().equalsIgnoreCase("N")) {
				bloqueioAcessoCatraca(servidorSincronizacaoRh, true);
			} else if (servidorSincronizacaoRh.getVacinado().equalsIgnoreCase("S")) {
				bloqueioAcessoCatraca(servidorSincronizacaoRh, false);
			}
		}
		return situacaoCatraca;
	}
	
	public Long bloqueioAcessoCatraca(ServidorSincronizacaoRh servidorSincronizacaoRh, boolean bloqueio) {
		
		Long situacaoCatraca = null;
		
		Long   matriculaComUnidade = montarMatriculaPessoaCatraca(servidorSincronizacaoRh.getCodigo(), servidorSincronizacaoRh.getUnidade_id());			
		String matriculaSemUnidade = servidorSincronizacaoRh.getCodigo();
		
		PessoaCatraca pessoaCatraca = pessoaCatracaRepository.buscarPessoaCatracaPorMatriculaRh(matriculaComUnidade, Long.valueOf(matriculaSemUnidade)); 		
		if (pessoaCatraca!= null) { 
			if ( bloqueio && pessoaCatraca.getSituacao() != SITUACAO_CATRACA_BLOQUEADA) {
				pessoaCatraca.setSituacao(SITUACAO_CATRACA_BLOQUEADA);
			}
			if ( !bloqueio && pessoaCatraca.getSituacao() != SITUACAO_CATRACA_LIBERADA) {
				pessoaCatraca.setSituacao(SITUACAO_CATRACA_LIBERADA);	
				pessoaCatraca.setPerfilAcesso(1l);	
			}
		}
		return situacaoCatraca;
	}
	
		
	public Long montarMatriculaPessoaCatraca(String matricula, Long unidade){
		
		StringBuilder codigoPessoa = new StringBuilder(matricula);	
		
		if (matricula.length() > 5) {
			codigoPessoa.insert(0, unidade.toString());	 		
		}
		if (matricula.length() == 5) {
			codigoPessoa.insert(0, unidade.toString()+"0");		
		}
		if (matricula.length() == 4) {
			codigoPessoa.insert(0, unidade.toString()+"00");	
		}
		if (matricula.length() == 3) {
			codigoPessoa.insert(0, unidade.toString()+"000");	
		}
		if (matricula.length() == 2) {
			codigoPessoa.insert(0, unidade.toString()+"0000");		
		}
		if (matricula.length() == 1) {
			codigoPessoa.insert(0, unidade.toString()+"00000");		
		}
		
		return  Long.parseLong(codigoPessoa.toString()) ;
	}
	

}



