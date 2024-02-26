package br.gov.ba.alba.service;

import java.util.Random;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.config.AlbaPasswordEnconder;
import br.gov.ba.alba.dto.EsqueciSenhaDTO;
import br.gov.ba.alba.mail.Mailer;
import br.gov.ba.alba.mail.ValidarEmailMail;
import br.gov.ba.alba.processor.EmailProvisorioProcessor;


@Service
public class EmailService {

	@Autowired
	private AlbaPasswordEnconder passwordEncoder;
	
    @Autowired
    public Mailer mailer; 
    
    @Autowired
    public ValidarEmailMail validarEmailMail;
    
    @Autowired
    private UsuarioAlbanetService usuarioAlbanetService;
    
	private static final Logger log = LoggerFactory.getLogger(EmailProvisorioProcessor.class);
    

	public UsuarioAlbanet salvarNovaSenha(EsqueciSenhaDTO esqueciSenhaDTO, UsuarioAlbanet usuarioAlbanet) {
		usuarioAlbanet.setSenha(passwordEncoder.encode(gerarNovaSenhaUsuario()));
		return usuarioAlbanet;
	}
    

    public String gerarNovaSenhaUsuario() {
    	String novaSenha;
    	UUID codigoAleatorio = UUID.randomUUID();
    	String alfaNumerico = codigoAleatorio.toString();
    	Random ultimoDigito = new Random();
    	Random penultimoDigito = new Random();	
    	novaSenha = alfaNumerico.substring(0,6)+ultimoDigito.nextInt(9)+penultimoDigito.nextInt(9);	   	 
    	return novaSenha ;	 		    
   }
    
    
    public void enviarEmailUsuarioNovo(UsuarioAlbanet userAlbanet ) {    	

		if (   ( ( userAlbanet.getEmail() != null) )  &&  (!userAlbanet.getEmail().toString().isEmpty())  &&  ( userAlbanet.getStatus().equals("A")) ) {
			
			boolean emailValido = validarEmailMail.isValidEmailAddressRegex(userAlbanet.getEmail().toLowerCase());
			
			if (emailValido) {			
			 	log.debug("-- EmailProvisorioProcessor2 -------------------->" + userAlbanet.getCodigo()+ " - "+  userAlbanet.getEmail().toLowerCase() );
				HttpServletRequest request = null;
				EsqueciSenhaDTO esqueciSenhaDTO = new EsqueciSenhaDTO();
				esqueciSenhaDTO.setCadastro(userAlbanet.getCodigo().toString());
				esqueciSenhaDTO.setCpf(userAlbanet.getCpf());				
				String email = usuarioAlbanetService.tratarEmail(userAlbanet.getEmail().toLowerCase());
				esqueciSenhaDTO.setEmail(email.toLowerCase());				
				userAlbanet = salvarNovaSenha(esqueciSenhaDTO, userAlbanet);
				enviarEmail(esqueciSenhaDTO, userAlbanet, request);
			}				
		}
    }
    
	
	public void enviarEmail(EsqueciSenhaDTO esqueciSenhaDTO, UsuarioAlbanet usuarioAlbanet, HttpServletRequest request) {
		String url = "";			
		mailer.enviarEmailNovaSenha(usuarioAlbanet, url);		
	}
	
	
	public 	void	enviarEmailExonerado(UsuarioAlbanet usuarioAlbanet, HttpServletRequest request) {
		String url = "";			
		mailer.enviarEmailParaExclusao(usuarioAlbanet, url);		
	}

	
	

}
