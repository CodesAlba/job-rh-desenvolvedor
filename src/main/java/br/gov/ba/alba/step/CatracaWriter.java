package br.gov.ba.alba.step;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.catraca.PessoaCatraca;
import br.gov.ba.alba.service.CatracaPessoaWriteService;
import br.gov.ba.alba.service.CatracaCredencialPessoaWriterService;

@Component
public class CatracaWriter   {
	
	@Autowired
	EntityManagerFactory catracaEntityManagerFactory;
	
	@Autowired
	CatracaPessoaWriteService catracaPessoaWriteService;
	
	@Autowired
	CatracaCredencialPessoaWriterService catracaCredencialPessoaWriterService;
	
	
	@Qualifier("catracaPessoaItemWriter")
	@Bean
	public ItemWriter<PessoaCatraca> catracaPessoaItemWriter(@Qualifier(value = "catracaEntityManagerFactory") EntityManagerFactory catracaEntityManagerFactory) {
		return new CatracaPessoaWriteService();
	}

	@Qualifier("catracaItemWriter")
	@Bean
	public ItemWriter<List<CredencialPessoa>> catracaItemWriter(@Qualifier(value = "catracaEntityManagerFactory") EntityManagerFactory catracaEntityManagerFactory) {
	      return new CatracaCredencialPessoaWriterService();
	}
	
	
	
}
	    


