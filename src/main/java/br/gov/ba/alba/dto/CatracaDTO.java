package br.gov.ba.alba.dto;

import java.io.Serializable;

import br.gov.ba.al.catraca.Credencial;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.catraca.PessoaCatraca;

public class CatracaDTO implements Serializable{
	
	private static final long serialVersionUID = 1L;
	
	private PessoaCatraca pessoaCatraca;
	private Credencial credencialNova;	
	private Credencial credencialVelha;	
	private CredencialPessoa credencialPessoaNova;	
	private CredencialPessoa credencialPessoaVelha;		
	

	public PessoaCatraca getPessoaCatraca() {
		return pessoaCatraca;
	}

	public void setPessoaCatraca(PessoaCatraca pessoaCatraca) {
		this.pessoaCatraca = pessoaCatraca;
	}

	public Credencial getCredencialNova() {
		return credencialNova;
	}

	public void setCredencialNova(Credencial credencialNova) {
		this.credencialNova = credencialNova;
	}

	public Credencial getCredencialVelha() {
		return credencialVelha;
	}

	public void setCredencialVelha(Credencial credencialVelha) {
		this.credencialVelha = credencialVelha;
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
