package br.gov.ba.alba.processor;

import org.springframework.batch.item.ItemProcessor;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.paperless.PerfilUsuarioId;

public class PaperlessProcessor implements ItemProcessor<ServidorSincronizacaoRh, PerfilUsuarioId> {
	
	public PerfilUsuarioId process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		
		return null;		
	}


}
