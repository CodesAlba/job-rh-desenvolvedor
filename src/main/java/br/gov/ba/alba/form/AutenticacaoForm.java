package br.gov.ba.alba.form;

public class AutenticacaoForm {


	public static final String USUARIO = "webservice_servidores_v1@alba.ba.gov.br";	
	public static final String SENHA = "ws_servidores_v1";
	
	private String email;
	private String password;

	public AutenticacaoForm(String email, String password) {
		super();
		this.email = email;
		this.password = password;
	}
	public AutenticacaoForm() {

	}
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
