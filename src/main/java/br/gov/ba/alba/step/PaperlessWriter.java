package br.gov.ba.alba.step;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.al.paperless.DepartamentoUsuario;
import br.gov.ba.al.paperless.PerfilUsuario;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.service.PaperlessDepartamentoWriteService;
import br.gov.ba.alba.service.PaperlessPerfilUsuarioWriterService;
import br.gov.ba.alba.service.PaperlessUsuarioWriteService;


@Component
public class PaperlessWriter {
	
	@Autowired
	EntityManagerFactory paperlessEntityManagerFactory;
	
	@Autowired
	PaperlessDepartamentoWriteService paperlessDepartamentoWriteService;
	
	@Autowired
	PaperlessUsuarioWriteService PaperlessUsuarioWriteService;
	
	@Autowired
	PaperlessPerfilUsuarioWriterService paperlessPerfilUsuarioWriterService;
	
	
	
	@Qualifier("paperlessDepartamentoItemWriter")
	@Bean
	public ItemWriter<DepartamentoUsuario> paperlessDepartamentoItemWriter(@Qualifier(value = "paperlessEntityManagerFactory") EntityManagerFactory paperlessEntityManagerFactory) {
		return new PaperlessDepartamentoWriteService();
	}
	
	@Qualifier("paperlessUsuarioItemWriter")
	@Bean
	public ItemWriter<UsuarioProcesso> paperlessUsuarioItemWriter(@Qualifier(value = "paperlessEntityManagerFactory") EntityManagerFactory paperlessEntityManagerFactory) {
		return new PaperlessUsuarioWriteService();
	}
	
	@Qualifier("paperlessUsuarioPerfilItemWriter")
	@Bean
	public ItemWriter<List<PerfilUsuario>> paperlessUsuarioPerfilItemWriter(@Qualifier(value = "paperlessEntityManagerFactory") EntityManagerFactory paperlessEntityManagerFactory) {
		return new PaperlessPerfilUsuarioWriterService();
	}


}
