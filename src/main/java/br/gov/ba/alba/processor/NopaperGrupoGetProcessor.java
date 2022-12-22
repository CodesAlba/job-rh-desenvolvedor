package br.gov.ba.alba.processor;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.service.WriteNopaperService;

public class NopaperGrupoGetProcessor implements ItemProcessor<UnidadeUsuario, List<GrupoNopaper>> {
	
	@Autowired
	private WriteNopaperService writeNopaperService;
	
	@Override
	public List<GrupoNopaper> process(UnidadeUsuario item) throws Exception {
		
		List<GrupoNopaper> lista = new ArrayList<GrupoNopaper>();
		
		if (item.getCodigo().contentEquals("1")) {
			
			List<Items>  grupos = executarJsonGetGrupoNopaper();	
			
			for (Items items : grupos) {		
				if (items.getExternalId() != null) {						
						GrupoNopaper grupo = new GrupoNopaper();
						grupo.setCodigoGrupo(items.getExternalId());
						grupo.setExternalId(items.getExternalId());
						grupo.setIdNopaper(items.getId());
						grupo.setNomeNopaper(items.getName());
						grupo.setTypeIdNopaper(items.getTypeId());	
						lista.add(grupo);							
				}
			}			
		}
		
		return lista;
	}
	
	
	public List<Items>  executarJsonGetGrupoNopaper() {
		
		List<Items>  grupos = new ArrayList<Items>();
		
		 int totalPaginas = writeNopaperService.calcularTotalPaginas();
		 
		 grupos = writeNopaperService.getGrupoNopaper(totalPaginas);	
		 
		return grupos; 
	}
	

}
