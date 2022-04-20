package br.gov.ba.alba.dto;

import java.io.Serializable;
import java.util.List;

public class DadosLotacaoDTO implements Serializable{

	private Long id;
	
	private String status;
	
	private String code;

	private String[] messages;
	
	private String[] result;
	
	private LotacaoDTO[] data;
	
	
	
	
	public DadosLotacaoDTO() {
		
	}




	public String getStatus() {
		return status;
	}




	public void setStatus(String status) {
		this.status = status;
	}




	public Long getId() {
		return id;
	}




	public void setId(Long id) {
		this.id = id;
	}




	public String getCode() {
		return code;
	}




	public void setCode(String code) {
		this.code = code;
	}




	public String[] getMessages() {
		return messages;
	}




	public void setMessages(String[] messages) {
		this.messages = messages;
	}




	public String[] getResult() {
		return result;
	}




	public void setResult(String[] result) {
		this.result = result;
	}




	public LotacaoDTO[] getData() {
		return data;
	}




	public void setData(LotacaoDTO[] data) {
		this.data = data;
	}


	
	
	
}
