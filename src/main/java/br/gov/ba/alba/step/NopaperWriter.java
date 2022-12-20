package br.gov.ba.alba.step;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.service.ItemWriterCargoNopaperService;
import br.gov.ba.alba.service.ItemWriterGrupoNopaperService;

@Component
public class NopaperWriter {
	
	@Qualifier("nopaperCargoItemWriter")
	@Bean
	public ItemWriter<NopaperCargoDTO> nopaperCargoItemWriter() {
		return new ItemWriterCargoNopaperService();
	}
	
	
	@Qualifier("nopaperGrupoItemWriter")
	@Bean
	public ItemWriter<NopaperGrupoDTO> nopaperGrupoItemWriter() {
		return new ItemWriterGrupoNopaperService();
	}

}
