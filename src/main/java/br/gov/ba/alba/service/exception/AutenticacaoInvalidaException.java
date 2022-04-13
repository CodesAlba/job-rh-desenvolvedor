package br.gov.ba.alba.service.exception;

public class AutenticacaoInvalidaException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public AutenticacaoInvalidaException(String msg) {
		super(msg);
	}
} 

