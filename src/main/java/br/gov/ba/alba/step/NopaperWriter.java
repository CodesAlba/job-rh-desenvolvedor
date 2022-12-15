package br.gov.ba.alba.step;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.service.ItemWriterCargoNopaperService;
import br.gov.ba.alba.service.ItemWriterUsuarioNopaperService;

@Component
public class NopaperWriter {
	
	@Qualifier("nopaperCargoItemWriter")
	@Bean
	public ItemWriter<NopaperCargoDTO> writerNopaperCargoDTO() {
		return new ItemWriterCargoNopaperService();
	}
	
	
	@Qualifier("nopaperUsuarioItemWriter")
	@Bean
	public ItemWriter<NopaperUsuarioDTO> writerNopaperUsuarioDTO() {
		return new ItemWriterUsuarioNopaperService();
	}

}
