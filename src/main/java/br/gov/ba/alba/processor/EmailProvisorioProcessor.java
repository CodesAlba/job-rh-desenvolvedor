package br.gov.ba.alba.processor;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.EsqueciSenhaDTO;
import br.gov.ba.alba.mail.Mailer;
import br.gov.ba.alba.mail.ValidarEmailMail;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.service.SenhaService;

public class EmailProvisorioProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> {
	
	private static final Logger log = LoggerFactory.getLogger(EmailProvisorioProcessor.class);
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;
	
	@Autowired
	private SenhaService senhaService;
	
    @Autowired
    public Mailer mailer; 
    
    @Autowired
    public ValidarEmailMail validarEmailMail;
    
    
	
	public UsuarioAlbanet process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception { 	
		
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo())); 

		if (userAlbanet != null) {
			if ( ( (userAlbanet.getSenha() == null)  ||  (userAlbanet.getSenha().isEmpty()) )   &&
				 ( (!servidorSincronizacaoRh.getEmail().toString().isEmpty())  &&  (servidorSincronizacaoRh.getEmail() != null) )  ) {

				boolean emailValido = validarEmailMail.isValidEmailAddressRegex(servidorSincronizacaoRh.getEmail());
				
				if (emailValido) {
					
				 	log.debug("-- EmailProvisorioProcessor -------------------->" + servidorSincronizacaoRh.getCodigo()+ " - "+  servidorSincronizacaoRh.getEmail() );
					
					HttpServletRequest request = null;
					EsqueciSenhaDTO esqueciSenhaDTO = new EsqueciSenhaDTO();
					esqueciSenhaDTO.setCadastro(servidorSincronizacaoRh.getCodigo());
					esqueciSenhaDTO.setCpf(servidorSincronizacaoRh.getCpf());
					esqueciSenhaDTO.setEmail(servidorSincronizacaoRh.getEmail());

					userAlbanet = senhaService.salvarNovaSenha(esqueciSenhaDTO, userAlbanet);
					senhaService.enviarEmail(esqueciSenhaDTO, userAlbanet, request);
					return userAlbanet;
				}				
			}			
		}
		
		return null;
	}
	

}
