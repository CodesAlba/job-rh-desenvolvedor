package br.gov.ba.alba.processor;

import java.time.LocalDateTime;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.alba.dto.NopaperGrupoDTO;
import br.gov.ba.alba.repository.GrupoNopaperRepository;

public class NopaperGrupoProcessor implements ItemProcessor<Lotacao, NopaperGrupoDTO> {
	
	@Autowired
	private GrupoNopaperRepository  grupoNopaperRepository;
		
//	private static final String TYPE_ID =  "43a32811-af48-4e31-a64b-2a7c63e55386";  //valor de produção

	private static final String TEMPORARY =  "Temporary";	
	private static final String ATIVO =  "S";
	private static final String STATUS_ENABLED =  "Enabled";	
	
	private static final String TYPE_ID =  "6aa6bb87-c71f-4c96-7e4c-08dc18cbeaba";  //valor de homologação
	
	
	@Override
	public NopaperGrupoDTO process(Lotacao lotacao) throws Exception {

		NopaperGrupoDTO nopaperGrupoDTO = new NopaperGrupoDTO();
		GrupoNopaper grupoNopaper = new GrupoNopaper();

		if   ( lotacao.getAtivo() != null  &&  (lotacao.getAtivo().equals(ATIVO) ) )  {		
			 grupoNopaper = grupoNopaperRepository.findByExternalId(lotacao.getCodigo());
			
			if (grupoNopaper == null) {
				nopaperGrupoDTO.setExternalId(lotacao.getCodigo());
				nopaperGrupoDTO.setName(lotacao.getNome()+"_TESTE2");
				nopaperGrupoDTO.setDescription(lotacao.getNome()+"_TESTE2");
				nopaperGrupoDTO.setAcronym(lotacao.getSigla());
				nopaperGrupoDTO.setStatus(STATUS_ENABLED);
				nopaperGrupoDTO.setTemporality(TEMPORARY);
				nopaperGrupoDTO.setTypeId(TYPE_ID);
				nopaperGrupoDTO.setBeginDate(LocalDateTime.now().toString());
				nopaperGrupoDTO.setEndDate(LocalDateTime.now().toString());
				System.out.println("===POST GRUPO NOPAPER=======>" + nopaperGrupoDTO.getName() + " = " + nopaperGrupoDTO.getDescription());
			}
		}
		
		return nopaperGrupoDTO;
	}

}
