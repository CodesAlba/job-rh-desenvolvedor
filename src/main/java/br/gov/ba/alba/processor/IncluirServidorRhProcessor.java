package br.gov.ba.alba.processor;

import org.springframework.batch.item.ItemProcessor;

import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.model.ServidorSincronizacaoRh;

public class IncluirServidorRhProcessor 	implements ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> {
	    
	    @Override
	    public ServidorSincronizacaoRh process(final ServidorDTO servidorDTO) throws Exception {
	    	
	    	ServidorSincronizacaoRh servidorRh = new ServidorSincronizacaoRh();
	    	
	    	servidorRh.setCodigo( Long.parseLong(servidorDTO.getMatricula()));
	    	servidorRh.setNome(servidorDTO.getNome());
	    	servidorRh.setFoto(servidorDTO.getFoto());
	    	servidorRh.setUnidade(servidorDTO.getUnidade());
	    	servidorRh.setUnidade_id(servidorDTO.getUnidade_id());
	    	servidorRh.setLotacao(servidorDTO.getLotacao());
	    	servidorRh.setLotacao_id(servidorDTO.getLotacao_id());
	    	servidorRh.setStatus(servidorDTO.getStatus());
	    	servidorRh.setCpf(servidorDTO.getCpf());
	    	servidorRh.setEmail(servidorDTO.getEmail());
	    	servidorRh.setRefeitorio(servidorDTO.getRefeitorio());
	    	servidorRh.setVacinado(servidorDTO.getVacinado());
//	    	servidorRh.setDataUltimaAtualizacao(LocalDateTime.now());
	    	
	        return servidorRh;
	         
	        } 

}
