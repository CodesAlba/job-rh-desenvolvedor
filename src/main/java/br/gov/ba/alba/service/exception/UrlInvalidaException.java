package br.gov.ba.alba.service.exception;

public class UrlInvalidaException extends RuntimeException{

	private static final long serialVersionUID = 1L;
	
	public UrlInvalidaException(String msg) {
		super(msg);
	}

}