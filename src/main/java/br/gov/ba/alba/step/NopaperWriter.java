package br.gov.ba.alba.step;

import java.util.List;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.service.ItemWriterCargoNopaperService;
import br.gov.ba.alba.service.ItemWriterGrupoGetNopaperService;
import br.gov.ba.alba.service.ItemWriterGrupoNopaperService;
import br.gov.ba.alba.service.ItemWriterUnidadeNopaperService;
import br.gov.ba.alba.service.ItemWriterUsuarioNopaperService;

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
	
	@Qualifier("nopaperUsuarioItemWriter")
	@Bean
	public ItemWriter<NopaperUsuarioDTO> nopaperUsuarioItemWriter() {
		return new ItemWriterUsuarioNopaperService();
	}	
	
	//Insert tabela UNIDADE_NOPAPER
	@Qualifier("unidadeNopaperItemWriter")
	@Bean
	public ItemWriter<List<UnidadeNopaper>> unidadeNopaperItemWriter() {
		return new ItemWriterUnidadeNopaperService();
	}
	
	//Insert tabela GRUPO_NOPAPER 
	@Qualifier("grupoNopaperItemWriter")
	@Bean
	public ItemWriter<List<GrupoNopaper>> grupoNopaperItemWriter() {
		return new ItemWriterGrupoGetNopaperService();
	}
	
}
