package br.gov.ba.alba.form;

import java.io.Serializable;

import com.sun.istack.NotNull;


public class AssinaturaMultiplaForm implements Serializable {
	

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@NotNull 
	private String codigoDocumentoOriginal;
	
	@NotNull
	private String cpf;
	
	@NotNull 
	private String senhaCertificado;
	
	
	public AssinaturaMultiplaForm() {
		
	}
	
	public String getCodigoDocumentoOriginal() {
		return codigoDocumentoOriginal;
	}

	public void setCodigoDocumentoOriginal(String codigoDocumentoOriginal) {
		this.codigoDocumentoOriginal = codigoDocumentoOriginal;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public String getSenhaCertificado() {
		return senhaCertificado;
	}

	public void setSenhaCertificado(String senhaCertificado) {
		this.senhaCertificado = senhaCertificado;
	}
		
	
	

}
