package br.gov.ba.alba.processor;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.UnidadeNopaper;
import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.repository.UnidadeNopaperRepository;

public class NopaperCargoProcessor implements ItemProcessor<UnidadeUsuario, NopaperCargoDTO> {
	
	@Autowired
	private UnidadeNopaperRepository unidadeNopaperRepository; 
	
//	private static final String ID_TIPO_CARGO_DEPUTADO =  "728b7c61-6829-4339-8043-07cc7d3acd3c";  //valor de produção
//	private static final String ID_TIPO_CARGO_SERVIDOR =  "e72b98d5-f748-42fd-abd6-6f93fd9433cd";  //valor de produção
	private static final String UNIDADE_DEPUTADO  =  "1";	
	private Integer order = 0;
	
	private static final String ID_TIPO_CARGO_SERVIDOR =  "e9cfe74a-7252-4de0-3fb7-08dc18d7cbab";  //valor de homologação
	private static final String ID_TIPO_CARGO_DEPUTADO =  "19d465e7-4e4e-4809-3fb6-08dc18d7cbab";  //valor de homologação	

	@Override
	public NopaperCargoDTO process(UnidadeUsuario unidadeUsuario) throws Exception {

		NopaperCargoDTO nopaperCargoDTO = new NopaperCargoDTO();		
		UnidadeNopaper unidadeNopaper = new UnidadeNopaper();
		
		unidadeNopaper = unidadeNopaperRepository.findByExternalId(unidadeUsuario.getCodigo());
		
		if (unidadeNopaper == null) {
			nopaperCargoDTO = setarnopaperCargoDTO(unidadeUsuario);
		}		
		return nopaperCargoDTO;
	}
	

	public NopaperCargoDTO  setarnopaperCargoDTO(UnidadeUsuario unidadeUsuario) {
		
		NopaperCargoDTO nopaperCargoDTO = new NopaperCargoDTO();
		
		nopaperCargoDTO.setExternalId(unidadeUsuario.getCodigo());
		
		if ( unidadeUsuario.getCodigo().equals(UNIDADE_DEPUTADO) ) {
			nopaperCargoDTO.setTypeId(ID_TIPO_CARGO_DEPUTADO);
			nopaperCargoDTO.setTypeName("Deputado");
		}else {
			nopaperCargoDTO.setTypeId(ID_TIPO_CARGO_SERVIDOR);
			nopaperCargoDTO.setTypeName("Servidor");
		}		
		nopaperCargoDTO.setName(unidadeUsuario.getNome()+"_TESTE");
		nopaperCargoDTO.setDescription(unidadeUsuario.getNome()+"_TESTE");
		order = 999;
		nopaperCargoDTO.setOrder(order);			
		nopaperCargoDTO.setTypeName("");
		
		System.out.println("POSITIONS (Cargos) = "+ nopaperCargoDTO.getName() + " = " + nopaperCargoDTO.getTypeId());
		
		return nopaperCargoDTO;		
	}
	
	
}
