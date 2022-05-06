package br.gov.ba.alba.step;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.al.catraca.CredencialPessoa;


@Component
public class SincronizacaoWriter {
	
	@Autowired
	EntityManagerFactory entityManagerFactory;
	
	
	@Qualifier("servidorSincronizacaoRhItemWriter")
	@Bean
	public ItemWriter<ServidorSincronizacaoRh> servidorSincronizacaoRhItemWriter(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
	      return new JpaItemWriterBuilder<ServidorSincronizacaoRh>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}	
	
	@Qualifier("lotacaoItemWriter")
	@Bean
	public ItemWriter<Lotacao> writerJpaLotacao(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
	      return new JpaItemWriterBuilder<Lotacao>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}
	
	@Qualifier("usuarioAlbanetItemWriter")
	@Bean
	public ItemWriter<UsuarioAlbanet> writerJpaUsuario(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
	      return new JpaItemWriterBuilder<UsuarioAlbanet>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}
	
	@Qualifier("fotoUsuarioItemWriter")
	@Bean
	public ItemWriter<Foto> writerJpaFoto(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
	      return new JpaItemWriterBuilder<Foto>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}
	
	@Qualifier("grupoAcessoUsuarioItemWriter")
	@Bean
	public ItemWriter<Usuario> writerJpaAcessoGrupoUsuario(@Qualifier(value = "entityManagerFactory") EntityManagerFactory entityManagerFactory) {
	      return new JpaItemWriterBuilder<Usuario>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}


}
