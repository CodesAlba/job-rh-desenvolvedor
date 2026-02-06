package br.gov.ba.alba.step;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.Militar;
import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.EmailTemporaria;
import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.service.ItemWriterEmailUsuarioAlbanetService;
import br.gov.ba.alba.service.ItemWriterFotoWriterService;
import br.gov.ba.alba.service.ItemWriterGrupoAcessoUsuarioWriterService;
import br.gov.ba.alba.service.ItemWriterLotacaoService;
import br.gov.ba.alba.service.ItemWriterMilitarWriterService;
import br.gov.ba.alba.service.ItemWriterServidorSincronizacaoRhService;
import br.gov.ba.alba.service.ItemWriterUsuarioAlbanetService;
import br.gov.ba.alba.service.ItemWriterUsuarioNopaperService;


@Component
public class SincronizacaoWriter {
	
	@Autowired
	EntityManagerFactory entityManagerFactory;
	
	@Autowired
	ItemWriterServidorSincronizacaoRhService servidorSincronizacaoRhWriterService;
	
	@Autowired
	ItemWriterLotacaoService lotacaoWriterService;
	
	@Autowired
	ItemWriterUsuarioAlbanetService usuarioAlbanetWriterService;
	
	@Autowired
	ItemWriterGrupoAcessoUsuarioWriterService grupoAcessoUsuarioWriterService;
	
	@Autowired
	ItemWriterFotoWriterService fotoWriterService;
	
	@Autowired
	ItemWriterUsuarioNopaperService usuarioNopaperService;
	
	
	@Qualifier("servidorSincronizacaoRhItemWriter")
	@Bean
	public ItemWriter<ServidorSincronizacaoRh> servidorSincronizacaoRhItemWriter(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ItemWriterServidorSincronizacaoRhService();
	}
	
	@Qualifier("lotacaoItemWriter")
	@Bean
	public ItemWriter<Lotacao> writerJpaLotacao(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ItemWriterLotacaoService();
	}
	
	@Qualifier("usuarioAlbanetItemWriter")
	@Bean
	public ItemWriter<UsuarioAlbanet> writerJpaUsuario(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ItemWriterUsuarioAlbanetService();
	}
	
	@Qualifier("fotoUsuarioItemWriter")
	@Bean
	public ItemWriter<Foto> writerJpaFoto(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ItemWriterFotoWriterService();
	}
	
	@Qualifier("grupoAcessoUsuarioItemWriter")
	@Bean
	public ItemWriter<Usuario> writerJpaAcessoGrupoUsuario(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ItemWriterGrupoAcessoUsuarioWriterService();
	}
	
	@Qualifier("militarItemWriter")
	@Bean
	public ItemWriter<Militar> writerJpaMilitar(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ItemWriterMilitarWriterService();
	}
		
	@Qualifier("envioEmailItemWriter")
	@Bean
	public ItemWriter<EmailTemporaria> writerJpaEmailUsuario(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ItemWriterEmailUsuarioAlbanetService();
	}


}
