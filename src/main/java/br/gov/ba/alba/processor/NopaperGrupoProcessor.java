package br.gov.ba.alba.processor;

import org.springframework.batch.item.ItemProcessor;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.alba.dto.NopaperGrupoDTO;

public class NopaperGrupoProcessor implements ItemProcessor<Lotacao, NopaperGrupoDTO> {
	
	private static final String TYPE_ID =  "8be89c72-9961-425e-98f4-7b3590d3e92a";
	private static final String TEMPORARY =  "Permanent";	
	private static final String STATUS_ENABLED =  "Enabled";	
	private static final String TYPE_NAME_EXTERNO =  "Externo";
	private static final String ATIVO =  "S";
	
	
	@Override
	public NopaperGrupoDTO process(Lotacao lotacao) throws Exception {

		NopaperGrupoDTO nopaperGrupoDTO = new NopaperGrupoDTO();

		if   ( (lotacao.getAtivo() != null)   &&  (lotacao.getAtivo().equals(ATIVO) ) )  {
			if   ( lotacao.getNome() != null  &&  (!lotacao.getNome().isEmpty()) &&  (lotacao.getAtivo().equals(ATIVO) ) )  {
			
				nopaperGrupoDTO.setExternalId(lotacao.getCodigo());
				nopaperGrupoDTO.setName(lotacao.getNome());
				nopaperGrupoDTO.setDescription(lotacao.getNome());
				nopaperGrupoDTO.setAcronym(lotacao.getSigla());
				nopaperGrupoDTO.setTypeName(TYPE_NAME_EXTERNO);
				nopaperGrupoDTO.setStatus(STATUS_ENABLED);
				nopaperGrupoDTO.setTemporality(TEMPORARY);
				nopaperGrupoDTO.setTypeId(TYPE_ID);

				System.out.println("===POST GRUPO NOPAPER=======>" + nopaperGrupoDTO.getExternalId() + " = "
						+ nopaperGrupoDTO.getName() + " = " + nopaperGrupoDTO.getDescription());
			}
		}
		
		return nopaperGrupoDTO;

	}

}
