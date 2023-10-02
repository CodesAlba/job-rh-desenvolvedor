package br.gov.ba.alba.mail;

import java.util.Optional;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.config.AlbaPasswordEnconder;
import br.gov.ba.alba.repository.UnidadeUsuarioRepository;

@Component
public class Mailer {
	
	private static Logger logger = LoggerFactory.getLogger(Mailer.class);
	
	
	@Value("${app.mailer.component.email.excluido}")
	private String emailExcluido;
	
	@Value("${app.mailer.component.email.novo}")
	private String emailNovo;
	
	
	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	private AlbaPasswordEnconder passwordEncoder;
	
	
	@Autowired
	private UnidadeUsuarioRepository unidadeUsuarioRepository;
	
	
	@Async
	public void enviarEmailNovaSenha(UsuarioAlbanet usuarioAlbanet, String url) {
		
		String emailEnvio = null;
		
		if (emailNovo.isEmpty()) {
			emailEnvio = usuarioAlbanet.getEmail().toLowerCase();
		}

		try {									
			StringBuilder textoEmail = new StringBuilder();		
			
			textoEmail.append("</br>");
			textoEmail.append("Olá,  "+usuarioAlbanet.getNome()+",</br></br>");	
			
			textoEmail.append("Seja bem-vindo(a) à Assembleia Legislativa da Bahia (ALBA)! É uma imensa satisfação tê-lo(a) como colaborador(a) e ");
			textoEmail.append("</br>");	
			textoEmail.append("esperamos que esteja entusiasmado(a) em fazer parte da nossa equipe.");
			textoEmail.append("</br></br>");	
			
			textoEmail.append("Gostaríamos de apresentar algumas informações que ajudarão no seu dia a dia na ALBA, como setores e serviços oferecidos, ");
			textoEmail.append("</br>");	
			textoEmail.append("além de orientações de acesso aos nossos sistemas. Para isso, você pode contar com a ajuda da AVA – a Assistente Virtual da ");
			textoEmail.append("</br>");	
			textoEmail.append("ALBA, através da página ");
			textoEmail.append("<a href=\"http://ava.alba.ba.gov.br/ava/login\" target=\"_blank\"><span class=\"text-leg fe-color-red\"></span>http://ava.alba.ba.gov.br/ava/login</a>");
			textoEmail.append("</br></br>");	
			
			textoEmail.append("Aproveitamos para fornecer o seu login e a sua senha provisória para acessar o portal AVA, nossos sistemas e a Albanet, a nossa ");
			textoEmail.append("</br>");	
			textoEmail.append("intranet: ");	
			textoEmail.append("</br></br>");
			
			textoEmail.append("<b>Login : </b> "+usuarioAlbanet.getCodigo());
			textoEmail.append("</br>");	
			textoEmail.append("<b>Senha Provisória : </b> "+ passwordEncoder.decrypt(usuarioAlbanet.getSenha()));	
			textoEmail.append("</br></br>");	
			
			textoEmail.append("Para sua segurança, recomendamos que a sua senha provisória seja alterada, através do ");
			textoEmail.append("<a href=\"http://ava.alba.ba.gov.br/ava\" target=\"_blank\"><span class=\"text-leg fe-color-red\"></span>Portal AVA</a>");
			textoEmail.append("</br></br>");	
			
			textoEmail.append("Qualquer tipo de solicitação, entre em contato com a Central de Atendimento: Interno (5) 1100 / Externo (55) (71) 3115-1100 ");	

			textoEmail.append("</br></br>");		
			textoEmail.append("Desejamos boas-vindas e sucesso!");			
			textoEmail.append("</br>");
			textoEmail.append("</br></br>");	

			textoEmail.append("<font size=\"2\"> Esta mensagem não deve ser respondida</font> </br>");			
			textoEmail.append("<font size=\"2\"> @2020 ALBA - Assembleia Legislativa do Estado da Bahia. Versão 1.0</font>");
			
            MimeMessage mimeMessage = mailSender.createMimeMessage();	
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
			
			helper.setFrom("dirinfo@alba.ba.gov.br");	
			helper.setTo(emailEnvio.toLowerCase());
			helper.setSubject("Alba - Troca de Senha");			
			helper.setText(textoEmail.toString(), true);
				
			mailSender.send(mimeMessage);	
			
		} catch (MessagingException e) {
			logger.error("Erro enviando e-mail", e);
		}

	}
	
	
	@Async
	public void enviarEmailParaExclusao(UsuarioAlbanet usuarioAlbanet, String url) {

		try {									
			StringBuilder textoEmail = new StringBuilder();		
			
			Optional<UnidadeUsuario> unidade = unidadeUsuarioRepository.findById(usuarioAlbanet.getCodigoUnidade().toString());
			
			textoEmail.append("</br></br>");
			textoEmail.append("O servidor "+ usuarioAlbanet.getCodigo()+" - "+ usuarioAlbanet.getNome()+ " da unidade: "+ unidade.get().getNome() + " foi desativado. ");
			textoEmail.append("</br></br>");
			textoEmail.append("Favor excluir o e-mail corporativo da ALBA: ");
			textoEmail.append("</br>");	
			textoEmail.append("         <b> "+ usuarioAlbanet.getEmail()+ " </b> ");
			textoEmail.append("</br></br>");	
			textoEmail.append("</br></br>");	
			textoEmail.append("</br></br>");	
			textoEmail.append("</br></br>");
			textoEmail.append("<font size=\"2\"> Esta mensagem não deve ser respondida</font> </br>");			
			textoEmail.append("<font size=\"2\"> @2020 ALBA - Assembleia Legislativa do Estado da Bahia. Versão 1.0</font>");
			
            MimeMessage mimeMessage = mailSender.createMimeMessage();	
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
			
			helper.setFrom("dirinfo@alba.ba.gov.br");	
			helper.setTo(emailExcluido.toLowerCase());	
			helper.setSubject("Alba - Exclusão de Email - "+ usuarioAlbanet.getEmail());	
			helper.setText(textoEmail.toString(), true);
				
			mailSender.send(mimeMessage);	
			
		} catch (MessagingException e) {
			logger.error("Erro enviando e-mail", e);
		}

	}
	
	
}
