package br.gov.ba.alba.service;

import java.util.List;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.gov.ba.alba.dto.NopaperGrupoDTO;

@Service
public class ItemWriterGrupoNopaperService implements ItemWriter<NopaperGrupoDTO> {

	@Autowired
	private NopaperRestService writeNopaperService;
	
	
	
	@Override
	public void write(List<? extends NopaperGrupoDTO> items) throws Exception {	
		
		for (NopaperGrupoDTO nopaperGrupoDTO : items) {				
			if (nopaperGrupoDTO.getExternalId() != null) {
				writeNopaperService.postGrupoNopaper(nopaperGrupoDTO);
			}
		}		
	 }

}
