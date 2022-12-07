package br.gov.ba.alba.dto;

import java.io.Serializable;

public class NopaperUsuarioDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;
	
	private String matricula;	
	private String nome;	
	private String nomeGuerraDeputado;		
	private String cpf;	
	private String email;		
	private Long unidade_id;	
	private String unidade;	
	private String lotacao;		
	private String lotacao_id;	
	private String status;	
	private String foto;
	

	
	
	
	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getNomeGuerraDeputado() {
		return nomeGuerraDeputado;
	}

	public void setNomeGuerraDeputado(String nomeGuerraDeputado) {
		this.nomeGuerraDeputado = nomeGuerraDeputado;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Long getUnidade_id() {
		return unidade_id;
	}

	public void setUnidade_id(Long unidade_id) {
		this.unidade_id = unidade_id;
	}

	public String getUnidade() {
		return unidade;
	}

	public void setUnidade(String unidade) {
		this.unidade = unidade;
	}

	public String getLotacao() {
		return lotacao;
	}

	public void setLotacao(String lotacao) {
		this.lotacao = lotacao;
	}

	public String getLotacao_id() {
		return lotacao_id;
	}

	public void setLotacao_id(String lotacao_id) {
		this.lotacao_id = lotacao_id;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getFoto() {
		return foto;
	}

	public void setFoto(String foto) {
		this.foto = foto;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((matricula == null) ? 0 : matricula.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		NopaperUsuarioDTO other = (NopaperUsuarioDTO) obj;
		if (matricula == null) {
			if (other.matricula != null)
				return false;
		} else if (!matricula.equals(other.matricula))
			return false;
		return true;
	}
	
	
	

}
