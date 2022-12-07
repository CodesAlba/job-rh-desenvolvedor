package br.gov.ba.alba.service;

import java.util.List;

import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



import br.gov.ba.alba.dto.NopaperUsuarioDTO;

@Service
public class ItemWriterUsuarioNopaperService implements ItemWriter<NopaperUsuarioDTO> {
	
	@Autowired
	WriteUsuarioNopaperService writeUsuarioNopaperService;
	
	@Override
	public void write(List<? extends NopaperUsuarioDTO> items) throws Exception {	
		
		for (NopaperUsuarioDTO nopaperUsuarioDTO : items) {
			
			System.out.println("===MATRICULA==>"+nopaperUsuarioDTO.getMatricula()+"="+nopaperUsuarioDTO.getCpf()+"="+nopaperUsuarioDTO.getEmail()+"="+nopaperUsuarioDTO.getNome()+"="+nopaperUsuarioDTO.getLotacao_id()+"="+nopaperUsuarioDTO.getLotacao()+"="+nopaperUsuarioDTO.getUnidade()+"="+nopaperUsuarioDTO.getUnidade());
			
			writeUsuarioNopaperService.writeUsuarioNopaper(nopaperUsuarioDTO);	
		}		
	 }


}
