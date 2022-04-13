package br.gov.ba.alba.processor;

import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.model.ServidorSincronizacaoRh;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;


public class AtualizarServidorRhProcessor implements ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> {

    
	@Qualifier("servidorSincronizacaoRhRepository")
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;
	
//  @Autowired
//  public ReadRHService readRHService;
	    
	@Override
	public ServidorSincronizacaoRh process(final ServidorDTO servidorDTO) throws Exception {	    	
    	
	    	ServidorSincronizacaoRh servidorRh = new ServidorSincronizacaoRh();
	    	
	    	Optional<ServidorSincronizacaoRh> servidor = servidorSincronizacaoRhRepository.findById(Long.parseLong(servidorDTO.getMatricula()));
		
	    	if (!servidor.isPresent()) {	    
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
		    	servidorRh.setIndicadorAtualizacao(1);
//		    	servidorRh.setPagina(readRHService.getPagina());
		    	servidorRh.setCodigo( Long.parseLong(servidorDTO.getMatricula()));
	    	}else {
	    		if (!servidorDTO.getCpf().trim().equalsIgnoreCase(servidor.get().getCpf().trim())       ||
	    		    !servidorDTO.getEmail().trim().equals(servidor.get().getEmail().trim())             ||
			        !servidorDTO.getNome().trim().equalsIgnoreCase(servidor.get().getNome().trim())     ||
			        !servidorDTO.getStatus().trim().equalsIgnoreCase(servidor.get().getStatus().trim()) ||
      			    !servidorDTO.getUnidade_id().equals(servidor.get().getUnidade_id())                 ||
      			    !servidorDTO.getRefeitorio().trim().equals(servidor.get().getRefeitorio().trim())   ||
      			    !servidorDTO.getLotacao_id().equals(servidor.get().getLotacao_id())   			    ||
      			    !servidorDTO.getVacinado().equals(servidor.get().getVacinado())			) {     		    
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
				    	servidorRh.setIndicadorAtualizacao(1);
//				    	servidorRh.setPagina(readRHService.getPagina());
	    		}
	    	}
	    	
	        return servidorRh;
	         
	        } 
	
	
	
	    

//	    public 	 ServidorSincronizacaoRh setarServidorSincronizacaoRh(ServidorDTO servidorDTO) {
//	    	
//	    	ServidorSincronizacaoRh servidorRh = new ServidorSincronizacaoRh();
//	    
//	    	servidorRh.setNome(servidorDTO.getNome());
//	    	servidorRh.setFoto(servidorDTO.getFoto());
//	    	servidorRh.setUnidade(servidorDTO.getUnidade());
//	    	servidorRh.setUnidade_id(servidorDTO.getUnidade_id());
//	    	servidorRh.setLotacao(servidorDTO.getLotacao());
//	    	servidorRh.setLotacao_id(servidorDTO.getLotacao_id());
//	    	servidorRh.setStatus(servidorDTO.getStatus());
//	    	servidorRh.setCpf(servidorDTO.getCpf());
//	    	servidorRh.setEmail(servidorDTO.getEmail());
//	    	servidorRh.setRefeitorio(servidorDTO.getRefeitorio());
//	    	servidorRh.setVacinado(servidorDTO.getVacinado());
//	    	servidorRh.setDataUltimaAtualizacao(LocalDateTime.now());
//	    	
//	        return servidorRh;
//
//		}
	    
	    
}
