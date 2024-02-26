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
		
	private static final String TYPE_ID = "aba1f7b0-f8cc-4eff-4ce6-08dc33cddb4f";  //valor de produção

	private static final String TEMPORARY =  "Temporary";	
	private static final String ATIVO =  "S";
	private static final String STATUS_ENABLED =  "Enabled";	
	
//	private static final String TYPE_ID =  "edb71ff3-9933-475f-524c-08dc2d77a843";  //valor de homologação
	
	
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
