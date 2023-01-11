package br.gov.ba.alba.service;

import java.util.List;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



import br.gov.ba.alba.dto.NopaperUsuarioDTO;

@Service
public class ItemWriterUsuarioNopaperService implements ItemWriter<NopaperUsuarioDTO> {
	
	@Autowired
	NopaperRestService writeUsuarioNopaperService;
	
	@Override
	public void write(List<? extends NopaperUsuarioDTO> items) throws Exception {	
		
		for (NopaperUsuarioDTO nopaperUsuarioDTO : items) {
			if (nopaperUsuarioDTO != null) {
				writeUsuarioNopaperService.writeUsuarioNopaper(nopaperUsuarioDTO);
			}	
		}		
	 }


}
