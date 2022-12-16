package br.gov.ba.alba.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.alba.dto.NopaperCargoDTO;

public class NopaperCargoProcessor implements ItemProcessor<UnidadeUsuario, NopaperCargoDTO> {
	
	private static final String ID_TIPO_CARGO_DEPUTADO =  "cbeb3955-e309-49c9-b771-21053d5c97b7";
	private static final String ID_TIPO_CARGO_SERVIDOR =  "f00cc563-3355-48da-b842-e3fb214be24e";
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
		System.out.println("======UNIDADE===>"+nopaperCargoDTO.getDescription()+" = "+nopaperCargoDTO.getOrder()+" = ID ="+nopaperCargoDTO.getExternalId());
		
		
		
		return nopaperCargoDTO;
	}
	


}
