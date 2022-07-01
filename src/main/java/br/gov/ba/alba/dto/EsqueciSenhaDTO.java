package br.gov.ba.alba.dto;

import java.io.Serializable;



public class EsqueciSenhaDTO implements Serializable {


	private static final long serialVersionUID = 1L;

	private String cpf;
	
	private String cadastro;
	
	private String email;
		
	private String url;
	
	public EsqueciSenhaDTO() {
		
	}
	

	public String getCpf() {
		return this.cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getCadastro() {
		return cadastro;
	}

	public void setCadastro(String cadastro) {
		this.cadastro = cadastro;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	
	public String getCpfSemMascara() {
		return this.cpf.replace(".", "").replace("-", "");
	}
	
	
	public String getUrl() {
		return url;
	}





	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((cadastro == null) ? 0 : cadastro.hashCode());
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
		EsqueciSenhaDTO other = (EsqueciSenhaDTO) obj;
		if (cadastro == null) {
			if (other.cadastro != null)
				return false;
		} else if (!cadastro.equals(other.cadastro))
			return false;
		return true;
	}

	
	
	

}


