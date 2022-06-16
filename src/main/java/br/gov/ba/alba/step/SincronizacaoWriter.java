package br.gov.ba.alba.step;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.service.FotoWriterService;
import br.gov.ba.alba.service.GrupoAcessoUsuarioWriterService;
import br.gov.ba.alba.service.LotacaoWriterService;
import br.gov.ba.alba.service.ServidorSincronizacaoRhWriterService;
import br.gov.ba.alba.service.UsuarioAlbanetWriterService;


@Component
public class SincronizacaoWriter {
	
	@Autowired
	EntityManagerFactory entityManagerFactory;
	
	@Autowired
	ServidorSincronizacaoRhWriterService servidorSincronizacaoRhWriterService;
	
	@Autowired
	LotacaoWriterService lotacaoWriterService;
	
	@Autowired
	UsuarioAlbanetWriterService usuarioAlbanetWriterService;
	
	@Autowired
	GrupoAcessoUsuarioWriterService grupoAcessoUsuarioWriterService;
	
	@Autowired
	FotoWriterService fotoWriterService;
	
	
	@Qualifier("servidorSincronizacaoRhItemWriter")
	@Bean
	public ItemWriter<ServidorSincronizacaoRh> servidorSincronizacaoRhItemWriter(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new ServidorSincronizacaoRhWriterService();
	}

	
	@Qualifier("lotacaoItemWriter")
	@Bean
	public ItemWriter<Lotacao> writerJpaLotacao(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new LotacaoWriterService();
	}
	
	@Qualifier("usuarioAlbanetItemWriter")
	@Bean
	public ItemWriter<UsuarioAlbanet> writerJpaUsuario(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new UsuarioAlbanetWriterService();
	}
	
	@Qualifier("fotoUsuarioItemWriter")
	@Bean
	public ItemWriter<Foto> writerJpaFoto(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new FotoWriterService();
	}
	
	@Qualifier("grupoAcessoUsuarioItemWriter")
	@Bean
	public ItemWriter<Usuario> writerJpaAcessoGrupoUsuario(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
		return new GrupoAcessoUsuarioWriterService();
	}


}
