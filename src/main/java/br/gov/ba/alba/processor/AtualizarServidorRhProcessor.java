package br.gov.ba.alba.processor;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;


public class AtualizarServidorRhProcessor implements ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> {
	
	final Integer INDICADOR_ATUALIZACAO_INSERT = 1;
	final Integer INDICADOR_ATUALIZACAO_UPDATE = 2;
	
	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;	

	
    @Override
    public ServidorSincronizacaoRh process(final ServidorDTO servidorDTO) throws Exception {   
     	    	
    	ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
    	
    	Optional<ServidorSincronizacaoRh> servidor = servidorSincronizacaoRhRepository.findByCodigo(servidorDTO.getMatricula());   		
    			    	
    	if ( !servidor.isPresent() ) {	
    		System.out.println("INCLUIDO====>"+servidorDTO.getMatricula());	
    		servidorSincronizacaoRh = setarDadosServidor(servidorDTO);  
    		servidorSincronizacaoRh.setIndicadorAtualizacao(INDICADOR_ATUALIZACAO_INSERT);
    	}
    	
    	if ( servidor.isPresent() ) {	
    		if ( (!(servidorDTO.getCpf()   == null)  &&  !servidorDTO.getCpf().trim().equalsIgnoreCase(servidor.get().getCpf().trim()) )   ||
    		     (!(servidorDTO.getEmail() == null)  &&  !servidorDTO.getEmail().trim().equals(servidor.get().getEmail().trim())       )   ||
		         (!servidorDTO.getNome().trim().equalsIgnoreCase(servidor.get().getNome().trim())      								   )   ||
		         (!servidorDTO.getStatus().trim().equalsIgnoreCase(servidor.get().getStatus().trim())  								   )   ||
  			     (!servidorDTO.getUnidade_id().equals(servidor.get().getUnidade_id())                  								   )   ||
  			     (!servidorDTO.getRefeitorio().trim().equals(servidor.get().getRefeitorio().trim())    								   )   ||
  			     (!servidorDTO.getLotacao_id().equals(servidor.get().getLotacao_id())   	   	       								   )   ||
  			     (!servidorDTO.getVacinado().equals(servidor.get().getVacinado())	)   ) { 
		    		System.out.println("ALTERADO====>"+servidorDTO.getMatricula());	
		        	servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
		        	servidorSincronizacaoRh.setIndicadorAtualizacao(INDICADOR_ATUALIZACAO_UPDATE);
	    	}	    		
       }    
       return servidorSincronizacaoRh;
    } 
  	    
    
	public ServidorSincronizacaoRh setarDadosServidor(ServidorDTO servidorDTO) {
		ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
		servidorSincronizacaoRh.setNome(servidorDTO.getNome());
		servidorSincronizacaoRh.setFoto(servidorDTO.getFoto());
		servidorSincronizacaoRh.setUnidade(servidorDTO.getUnidade());
		servidorSincronizacaoRh.setUnidade_id(servidorDTO.getUnidade_id());
		servidorSincronizacaoRh.setLotacao(servidorDTO.getLotacao());
		servidorSincronizacaoRh.setLotacao_id(servidorDTO.getLotacao_id());
		servidorSincronizacaoRh.setStatus(servidorDTO.getStatus());
		servidorSincronizacaoRh.setCpf(servidorDTO.getCpf());
		servidorSincronizacaoRh.setEmail(servidorDTO.getEmail());
		servidorSincronizacaoRh.setRefeitorio(servidorDTO.getRefeitorio());
		servidorSincronizacaoRh.setVacinado(servidorDTO.getVacinado());
		servidorSincronizacaoRh.setIndicadorAtualizacao(INDICADOR_ATUALIZACAO_INSERT);
		servidorSincronizacaoRh.setCodigo(servidorDTO.getMatricula());		
		return servidorSincronizacaoRh;
		
	}
    
    
    
	    
}
