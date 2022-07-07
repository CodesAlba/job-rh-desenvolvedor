package br.gov.ba.alba.processor;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.alba.dto.LotacaoDTO;
import br.gov.ba.alba.repository.LotacaoRepository;


public class LotacaoProcessor implements ItemProcessor<LotacaoDTO, Lotacao> {
	
	private static final Logger log = LoggerFactory.getLogger(LotacaoProcessor.class);
	
	@Autowired
	private LotacaoRepository lotacaoRepository;
	
	 @Override
	 public Lotacao process(final LotacaoDTO lotacaoDTO) throws Exception {   
	     	    	
    	Lotacao lotacao = new Lotacao();    	
  		List<Lotacao> listaDTOLotacao  = lotacaoRepository.findBylotacaoCodigoRH(lotacaoDTO.getId());
  		
  		if(listaDTOLotacao.isEmpty()) {	
		 	log.debug("-- LotacaoProcessor -------------------->" +lotacaoDTO.getId()+" = "+lotacaoDTO.getNome());
  			lotacao.setNome(lotacaoDTO.getNome());
  			lotacao.setLotacaoCodigoRH(lotacaoDTO.getId());
  			lotacao.setCodigo(lotacaoDTO.getId().toString());
  			lotacao.setCodigoBackup(lotacaoDTO.getId().toString());
  			lotacao.setSigla(lotacaoDTO.getSigla());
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
	 
		
	private boolean isGabinete(Lotacao lotacao) {
			return lotacao.getNome().contains("GAB");
	}

}
