package br.gov.ba.alba.processor;

import java.util.ArrayList;
import java.util.List;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.GrupoNopaper;
import br.gov.ba.al.albamodel.producao.UnidadeUsuario;
import br.gov.ba.alba.dto.Items;
import br.gov.ba.alba.dto.ItemsGrupo;
import br.gov.ba.alba.repository.GrupoNopaperRepository;
import br.gov.ba.alba.service.NopaperRestService;

public class NopaperGrupoGetProcessor implements ItemProcessor<UnidadeUsuario, List<GrupoNopaper>> {
	
	@Autowired
	private NopaperRestService writeNopaperService;
	
	@Autowired
	private GrupoNopaperRepository grupoNopaperRepository;
	
	@Override
	public List<GrupoNopaper> process(UnidadeUsuario item) throws Exception {
		
		List<GrupoNopaper> lista = new ArrayList<GrupoNopaper>();
		
		if (item.getCodigo().contentEquals("1")) {
			
			List<ItemsGrupo>  grupos = executarJsonGetGrupoNopaper();	
			
			for (ItemsGrupo items : grupos) {		
				if (items.getExternalId() != null) {		
					
					GrupoNopaper grupoExistente = grupoNopaperRepository.findByCodigoGrupo(items.getExternalId());
					if (grupoExistente == null) {
						GrupoNopaper grupo = new GrupoNopaper();
						grupo.setCodigoGrupo(items.getExternalId());
						grupo.setExternalId(items.getExternalId());
						grupo.setIdNopaper(items.getId());
						grupo.setNomeNopaper(items.getName());
						grupo.setTypeIdNopaper(items.getTypeId());	
						lista.add(grupo) ;	
						
						System.out.println("=====INSERT TABELA GRUPO_NOPAPER=====>"+grupo.getCodigoGrupo()+" GRUPO "+ grupo.getNomeNopaper());						
					}						
				}
			}			
		}
		
		return lista;
	}
	
	
	public List<ItemsGrupo>  executarJsonGetGrupoNopaper() {
		
		List<ItemsGrupo>  grupos = new ArrayList<ItemsGrupo>();
		
		 int totalPaginas = writeNopaperService.calcularTotalPaginas();
		 
		 grupos = writeNopaperService.getGrupoNopaper(totalPaginas);	
		 
		return grupos; 
	}
	

}
