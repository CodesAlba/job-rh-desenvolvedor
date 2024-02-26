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
	
	private static final String ID_TIPO_CARGO_DEPUTADO =  "dfac6e21-f1c5-4396-b426-08dc33d01e91";  //valor de produção
	private static final String ID_TIPO_CARGO_SERVIDOR =  "2ec16aac-900d-49b3-b427-08dc33d01e91";  //valor de produção
	private static final String UNIDADE_DEPUTADO  =  "1";	
	private Integer order = 0;
	
//	private static final String ID_TIPO_CARGO_SERVIDOR =  "e869c80e-7029-4900-59e9-08dc2d792d29";  //valor de homologação
//	private static final String ID_TIPO_CARGO_DEPUTADO =  "f143ec03-866e-41d9-59e8-08dc2d792d29";  //valor de homologação	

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
		nopaperCargoDTO.setName(unidadeUsuario.getNome());
		nopaperCargoDTO.setDescription(unidadeUsuario.getNome());
		order = 999;
		nopaperCargoDTO.setOrder(order);			
		nopaperCargoDTO.setTypeName("");
		
		System.out.println("POSITIONS (Cargos) = "+ nopaperCargoDTO.getName() + " = " + nopaperCargoDTO.getTypeId());
		
		return nopaperCargoDTO;		
	}
	
	
}
