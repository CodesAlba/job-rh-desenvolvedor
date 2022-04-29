package br.gov.ba.alba.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.gov.ba.al.catraca.Credencial;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.catraca.PessoaCatraca;
import br.gov.ba.alba.dto.CatracaDTO;


@Service
public class CatracaParserService {
	
	private PessoaCatraca pessoaCatraca;	
	private Credencial credencial;	
	private CredencialPessoa credencialPessoaNova;	
	private CredencialPessoa credencialPessoaVelha;	
	private List<CredencialPessoa> listaCredencialPessoa;
	
	
	public List<CredencialPessoa> gerarListaCredencialPessoa(CatracaDTO catracaDTO) {
		
		List<CredencialPessoa> listaCredencialPessoa = new ArrayList<CredencialPessoa>();
		
		System.out.println("PARSER====>");
		
		if (catracaDTO.getCredencialPessoaNova() != null) {	
			listaCredencialPessoa.add(catracaDTO.getCredencialPessoaNova());
		}		
		if (catracaDTO.getCredencialPessoaVelha() != null) {
			listaCredencialPessoa.add(catracaDTO.getCredencialPessoaVelha());
		}
		return listaCredencialPessoa;
	}
	
	
	public List<CredencialPessoa> getListaCredencialPessoa() {
		return listaCredencialPessoa;
	}

	public void setListaCredencialPessoa(List<CredencialPessoa> listaCredencialPessoa) {
		this.listaCredencialPessoa = listaCredencialPessoa;
	}

	public PessoaCatraca parserPessoaCatraca(CatracaDTO catracaDTO) {	
		return catracaDTO.getPessoaCatraca();
	}
	
	public Credencial parserCredencialNovaCatraca(CatracaDTO catracaDTO) {	
		return catracaDTO.getCredencialNova();
	}
	
	public Credencial parserCredencialVelhaCatraca(CatracaDTO catracaDTO) {	
		return catracaDTO.getCredencialVelha();
	}
	
	public CredencialPessoa parserCredencialPessoaNovaCatraca(CatracaDTO catracaDTO) {	
		System.out.println("==setarCredencialPessoaCrachaNovoQrCode CREDENCIAL ===>"+catracaDTO.getCredencialNova().getNumeroCredencial()+"= PESSOA ==>"+catracaDTO.getPessoaCatraca().getMatricula());
		this.credencialPessoaNova = catracaDTO.getCredencialPessoaNova();
		return this.credencialPessoaNova;
	}
	
	public CredencialPessoa parserCredencialPessoaVelhaCatraca(CatracaDTO catracaDTO) {	
		System.out.println("==parserCredencialPessoaVelhaCatraca CREDENCIAL ===>"+catracaDTO.getCredencialVelha().getNumeroCredencial()+"= PESSOA ==>"+catracaDTO.getPessoaCatraca().getMatricula());
		this.credencialPessoaVelha = catracaDTO.getCredencialPessoaVelha();
		return this.credencialPessoaVelha;
	}
	
	

	public PessoaCatraca getPessoaCatraca() {
		return pessoaCatraca;
	}

	public void setPessoaCatraca(PessoaCatraca pessoaCatraca) {
		this.pessoaCatraca = pessoaCatraca;
	}

	public Credencial getCredencial() {
		return credencial;
	}



	public void setCredencial(Credencial credencial) {
		this.credencial = credencial;
	}


	public CredencialPessoa getCredencialPessoaNova() {
		return credencialPessoaNova;
	}


	public void setCredencialPessoaNova(CredencialPessoa credencialPessoaNova) {
		this.credencialPessoaNova = credencialPessoaNova;
	}


	public CredencialPessoa getCredencialPessoaVelha() {
		return credencialPessoaVelha;
	}


	public void setCredencialPessoaVelha(CredencialPessoa credencialPessoaVelha) {
		this.credencialPessoaVelha = credencialPessoaVelha;
	}


}
