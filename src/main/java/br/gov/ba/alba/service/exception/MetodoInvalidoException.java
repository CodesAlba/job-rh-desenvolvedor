package br.gov.ba.alba.service.exception;

public class MetodoInvalidoException extends RuntimeException {
	
	private static final long serialVersionUID = 1L;
	
	public MetodoInvalidoException(String msg) {
		super(msg);
	}

}
