package br.gov.ba.alba.dto;

import java.io.Serializable;

public class ServidorDTO implements Serializable {
	
	private String matricula;
	
	private String nome;
	
	private String foto;
	
	private Long unidade_id;
	
	private String unidade;
	
	private String lotacao;
		
	
	private Long lotacao_id;
	
	private String refeitorio;
	
	private String status;
	
	private String cpf;
	
	private String email;
	
	private String vacinado;
	
	private Integer pagina;
	
	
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

	public String getFoto() {
		return foto;
	}

	public void setFoto(String foto) {
		this.foto = foto;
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

	public Long getLotacao_id() {
		return lotacao_id;
	}

	public void setLotacao_id(Long lotacao_id) {
		this.lotacao_id = lotacao_id;
	}

	public String getRefeitorio() {
		return refeitorio;
	}

	public void setRefeitorio(String refeitorio) {
		this.refeitorio = refeitorio;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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


	public String getVacinado() {
		return vacinado;
	}

	public void setVacinado(String vacinado) {
		this.vacinado = vacinado;
	}
	
	

	public Integer getPagina() {
		return pagina;
	}

	public void setPagina(Integer pagina) {
		this.pagina = pagina;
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
		ServidorDTO other = (ServidorDTO) obj;
		if (matricula == null) {
			if (other.matricula != null)
				return false;
		} else if (!matricula.equals(other.matricula))
			return false;
		return true;
	}
	
	
	
}
