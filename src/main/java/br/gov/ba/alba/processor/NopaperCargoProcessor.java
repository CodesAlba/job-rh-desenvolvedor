package br.gov.ba.alba.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.alba.dto.NopaperCargoDTO;

public class NopaperCargoProcessor implements ItemProcessor<UnidadeUsuario, NopaperCargoDTO> {
	
	private static final String ID_TIPO_CARGO_DEPUTADO =  "728b7c61-6829-4339-8043-07cc7d3acd3c";
	private static final String ID_TIPO_CARGO_SERVIDOR =  "e72b98d5-f748-42fd-abd6-6f93fd9433cd";
	private static final String UNIDADE_DEPUTADO  =  "1";	
	private Integer order = 0;
	
	

	@Override
	public NopaperCargoDTO process(UnidadeUsuario unidadeUsuario) throws Exception {

		NopaperCargoDTO nopaperCargoDTO = new NopaperCargoDTO();
		
		nopaperCargoDTO.setExternalId(unidadeUsuario.getCodigo());
		
		if ( unidadeUsuario.getCodigo().equals(UNIDADE_DEPUTADO) ) {
			nopaperCargoDTO.setTypeId(ID_TIPO_CARGO_DEPUTADO);
			nopaperCargoDTO.setTypeName("Deputado");
		}else {
			nopaperCargoDTO.setTypeId(ID_TIPO_CARGO_SERVIDOR);
			nopaperCargoDTO.setTypeName("Servidor");
		}		
		nopaperCargoDTO.setName(unidadeUsuario.getNome());
		nopaperCargoDTO.setDescription(unidadeUsuario.getNome());
		order = 999;
		nopaperCargoDTO.setOrder(order);			
		nopaperCargoDTO.setTypeName("");
		
		System.out.println("POSITIONS = "+nopaperCargoDTO.getExternalId()+ " unidade = "+ nopaperCargoDTO.getName() + " = " + nopaperCargoDTO.getTypeId());
		
		return nopaperCargoDTO;
	}
	


}
