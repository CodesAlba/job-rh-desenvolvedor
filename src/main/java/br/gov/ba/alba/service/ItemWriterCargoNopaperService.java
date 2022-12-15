package br.gov.ba.alba.service;

import java.util.List;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.gov.ba.alba.dto.NopaperCargoDTO;


@Service
public class ItemWriterCargoNopaperService implements ItemWriter<NopaperCargoDTO> {
	
	@Autowired
	WriteUsuarioNopaperService writeUsuarioNopaperService;
	
	@Override
	public void write(List<? extends NopaperCargoDTO> items) throws Exception {	
		
		for (NopaperCargoDTO nopaperCargoDTO : items) {			
			writeUsuarioNopaperService.writeCargoNopaper(nopaperCargoDTO);	
		}		
	 }

}
