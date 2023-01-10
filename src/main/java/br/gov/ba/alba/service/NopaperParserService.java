package br.gov.ba.alba.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperResquestPost;

@Service
public class NopaperParserService {	
	
	public NopaperResquestPost nopaperParserCargo(NopaperCargoDTO  nopaperCargoDTO ) {
		
		NopaperResquestPost nopaperRequest = new NopaperResquestPost();
		
		List<Items> items = new ArrayList<>();
		
		Items item = new Items();
		
//		item.setDescription(nopaperCargoDTO.getDescription());
//		item.setExternalId(nopaperCargoDTO.getExternalId());
//		item.setName(nopaperCargoDTO.getName());
//		item.setOrder(nopaperCargoDTO.getOrder());
//		item.setTypeId(nopaperCargoDTO.getTypeId());
//		item.setTypeName(nopaperCargoDTO.getTypeName());
//		items.add(item);
		
		nopaperRequest.setItems(items);		
		
		return nopaperRequest;		
	}	
	
	

}
