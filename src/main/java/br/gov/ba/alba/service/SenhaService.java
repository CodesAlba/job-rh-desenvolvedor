package br.gov.ba.alba.service;

import java.util.Random;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.config.AlbaPasswordEnconder;
import br.gov.ba.alba.dto.EsqueciSenhaDTO;
import br.gov.ba.alba.mail.Mailer;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.service.exception.DadosNaoConferemException;

@Service
public class SenhaService {

	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;

	@Autowired
	private AlbaPasswordEnconder passwordEncoder;
	
    @Autowired
    public Mailer mailer; 
    
    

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
	
	
	public void enviarEmail(EsqueciSenhaDTO esqueciSenhaDTO, UsuarioAlbanet usuarioAlbanet, HttpServletRequest request) {
		String url = "";			
		mailer.enviarEmailNovaSenha(usuarioAlbanet, url);		
	}
	
	

}
