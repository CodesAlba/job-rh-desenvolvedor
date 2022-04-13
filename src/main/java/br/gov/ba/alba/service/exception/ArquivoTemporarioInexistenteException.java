package br.gov.ba.alba.service.exception;

public class ArquivoTemporarioInexistenteException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public ArquivoTemporarioInexistenteException(String message) {
		super(message);
	}

}
