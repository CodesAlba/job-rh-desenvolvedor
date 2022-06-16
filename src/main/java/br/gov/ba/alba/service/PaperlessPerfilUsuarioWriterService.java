package br.gov.ba.alba.service;

import java.time.LocalDateTime;
import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.paperless.Perfil;
import br.gov.ba.al.paperless.PerfilUsuario;
import br.gov.ba.al.paperless.PerfilUsuarioId;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repositorypaperless.PerfilRepository;
import br.gov.ba.alba.repositorypaperless.PerfilUsuarioRepository;
import br.gov.ba.alba.repositorypaperless.UsuarioProcessoRepository;


@Service
public class PaperlessPerfilUsuarioWriterService implements ItemWriter<List<PerfilUsuario>> {
	
	@Autowired
	private UsuarioProcessoRepository usuarioProcessoRepository;
	
	@Autowired
	private PerfilUsuarioRepository perfilUsuarioRepository;	
	
	@Autowired
	@Qualifier("paperlessEntityManagerFactory") 
	private EntityManagerFactory factory;	


	@Override
	@Transactional(transactionManager = "paperlessTransactionManager")
	public void write(List<? extends List<PerfilUsuario>> items) throws Exception {	
	
		 JpaItemWriter<PerfilUsuario> writer = new JpaItemWriter<>(); 
		 
		 Perfil perfil = new Perfil();
		 UsuarioProcesso usuarioProcesso = new UsuarioProcesso();
		 PerfilUsuario perfilUsuario = new PerfilUsuario();
		 PerfilUsuarioId perfilUsuarioId = new PerfilUsuarioId();
		 
		 for(List<PerfilUsuario> o : items)    {
			 writer.setEntityManagerFactory(factory);
			 writer.setUsePersist(true);
			 writer.afterPropertiesSet();
			 
				if (!o.isEmpty()) {
					usuarioProcesso = o.get(0).getId().getUsuarioProcesso();
					perfil = o.get(0).getId().getPerfil();
					usuarioProcessoRepository.saveAndFlush(usuarioProcesso);
					perfilUsuarioId.setPerfil(perfil);
					perfilUsuarioId.setUsuarioProcesso(usuarioProcesso);
					perfilUsuarioId.setDataCriacao(LocalDateTime.now());
					perfilUsuario.setId(perfilUsuarioId);
					perfilUsuarioRepository.save(perfilUsuario);
//					writer.write(o);
				}
		 }
	}	

}
