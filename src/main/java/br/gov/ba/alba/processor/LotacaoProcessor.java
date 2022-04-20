package br.gov.ba.alba.processor;

import java.util.List;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.repository.LotacaoRepository;


public class LotacaoProcessor implements ItemProcessor<ServidorSincronizacaoRh, Lotacao> {
	
	@Autowired
	private LotacaoRepository lotacaoRepository;
	
	 @Override
	 public Lotacao process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
	     	    	
	    	Lotacao lotacao = new Lotacao();
	    	
	  		List<Lotacao> listaDTOLotacao  = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
	
	  		System.out.println("=====>LOTACAO===>"+servidorSincronizacaoRh.getCodigo()+" = "+servidorSincronizacaoRh.getLotacao());
	  		
	  		if(listaDTOLotacao.isEmpty()) {	
		  		System.out.println("=====>incluida===>");
	  			lotacao.setNome(servidorSincronizacaoRh.getLotacao());
	  			lotacao.setLotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
	  			lotacao.setCodigo(servidorSincronizacaoRh.getLotacao_id().toString());
	  			lotacao.setCodigoBackup(servidorSincronizacaoRh.getLotacao_id().toString());
	  			lotacao.setSigla(criarSiglaPorNome(servidorSincronizacaoRh.getLotacao()));
	  			lotacao.setAtivo("S");
	  			lotacao.setSetor("1");		
	  			if(isGabinete(lotacao)) {
	  				lotacao.setGabinete("1");
	  			}else {
	  				lotacao.setGabinete("0");
	  			}	  		
			}
	  		return lotacao;	       
	    } 
	 
	 private String criarSiglaPorNome(String nome) {
			String sigla = "";		
			if (nome.length() >= 20) {		
				sigla = nome.toLowerCase().trim().substring(0, 19);
			}else {
				sigla = nome;
			}
			return sigla;
	}
		
	private boolean isGabinete(Lotacao lotacao) {
			return lotacao.getNome().contains("GAB");
	}

}
