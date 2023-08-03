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
		
	private static final String TYPE_ID =  "43a32811-af48-4e31-a64b-2a7c63e55386";  //valor de produção
	private static final String TYPE_NAME_EXTERNO =  "Unidade Administrativa";

	private static final String TEMPORARY =  "Temporary";	
	private static final String ATIVO =  "S";
	private static final String STATUS_ENABLED =  "Enabled";	
	
	
	@Override
	public NopaperGrupoDTO process(Lotacao lotacao) throws Exception {

		NopaperGrupoDTO nopaperGrupoDTO = new NopaperGrupoDTO();
		GrupoNopaper grupoNopaper = new GrupoNopaper();

		if   ( lotacao.getAtivo() != null  &&  (lotacao.getAtivo().equals(ATIVO) ) )  {		
			 grupoNopaper = grupoNopaperRepository.findByExternalId(lotacao.getCodigo());
			
			if (grupoNopaper == null) {
				nopaperGrupoDTO.setExternalId(lotacao.getCodigo());
				nopaperGrupoDTO.setName(lotacao.getNome());
				nopaperGrupoDTO.setDescription(lotacao.getNome());
				nopaperGrupoDTO.setAcronym(lotacao.getSigla());
				nopaperGrupoDTO.setTypeName(TYPE_NAME_EXTERNO);
				nopaperGrupoDTO.setStatus(STATUS_ENABLED);
				nopaperGrupoDTO.setTemporality(TEMPORARY);
				nopaperGrupoDTO.setTypeId(TYPE_ID);
				nopaperGrupoDTO.setBeginDate(LocalDateTime.now().toString());
				nopaperGrupoDTO.setEndDate(LocalDateTime.now().toString());
				System.out.println("===POST GRUPO NOPAPER=======>" + nopaperGrupoDTO.getExternalId() + " = " + nopaperGrupoDTO.getName() + " = " + nopaperGrupoDTO.getDescription());
			}
		}
		
		return nopaperGrupoDTO;

	}

}
