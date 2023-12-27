package br.gov.ba.alba.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)
public class DadosServidorDTO implements Serializable {
	
	private static final long serialVersionUID = 1L;
	

	private PaginacaoDTO[] paginacao;	

	private ServidorDTO[] data;
	

	public ServidorDTO[] getData() {    
		return data;
	}

	public void setData(ServidorDTO[] data) {
		this.data = data;
	}

	public PaginacaoDTO[] getPaginacao() {
		return paginacao;
	}

	public void setPaginacao(PaginacaoDTO[] paginacao) {
		this.paginacao = paginacao;
	}
	
	
}
