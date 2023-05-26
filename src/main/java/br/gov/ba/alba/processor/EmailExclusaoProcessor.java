package br.gov.ba.alba.processor;

import java.time.Duration;
import java.time.LocalDate;

import javax.servlet.http.HttpServletRequest;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.producao.EmailTemporaria;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.EmailTemporariaRepository;
import br.gov.ba.alba.service.EmailService;

public class EmailExclusaoProcessor implements ItemProcessor<UsuarioAlbanet, EmailTemporaria> {
	
	@Autowired
	private EmailService emailService;
	
	@Autowired
	private EmailTemporariaRepository emailTemporariaRepository; 
	
	@Autowired
	private AlbanetUsuarioRepository albanetUsuarioRepository;
	
	
	
 public EmailTemporaria process(final UsuarioAlbanet usuarioAlbanet) throws Exception {   		
		
	 	EmailTemporaria emailTemporaria = new EmailTemporaria();
		
		Long quantidadeDias = null;		
		quantidadeDias = calcularQuantidadeDias(usuarioAlbanet); 
		
		if (quantidadeDias > 30L) {			
			Boolean jaEnviouEmail = emailTemporariaRepository.verificarSeJaEnviouEmail(usuarioAlbanet);
			if (!jaEnviouEmail) {
				HttpServletRequest request = null;
				emailService.enviarEmailExonerado(usuarioAlbanet, request);		
				emailTemporaria = setarEmailTemporaria(usuarioAlbanet);	
			}
		}
		return emailTemporaria;		
	}	


   public Long calcularQuantidadeDias(UsuarioAlbanet usuarioAlbanet) {
	
	   LocalDate dataHoje = LocalDate.now();
	   LocalDate dataDemissao = usuarioAlbanet.getDataDemissao();
	
	   Duration duracao = Duration.between(dataDemissao.atStartOfDay(), dataHoje.atStartOfDay() );  	
	   Long dias = duracao.toDays(); 
	
	   return dias;		
   }


	public 	EmailTemporaria  setarEmailTemporaria(UsuarioAlbanet usuarioAlbanet) {

		EmailTemporaria emailTemporaria = new EmailTemporaria();
	
		emailTemporaria.setId(usuarioAlbanet.getCodigo());
		emailTemporaria.setEmail(usuarioAlbanet.getEmail());
		emailTemporaria.setNome(usuarioAlbanet.getNome());
		emailTemporaria.setDataAtualizacao(LocalDate.now());	

		return emailTemporaria;	
	}	


}
