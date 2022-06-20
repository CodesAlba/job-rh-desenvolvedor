package br.gov.ba.alba.processor;

import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;


public class ServidorRhProcessor implements ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> {
	
	final int INDICADOR_ATUALIZACAO = 1;
	
	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;	

	
    @Override
    public ServidorSincronizacaoRh process(final ServidorDTO servidorDTO) throws Exception {   
     	    	
    	ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
    	
    	Optional<ServidorSincronizacaoRh> servidor = servidorSincronizacaoRhRepository.findByCodigo(servidorDTO.getMatricula());   		
    			    	
		if (!servidor.isPresent()) {
			System.out.println("-- INCLUSÃO SERVIDOR -->" + servidorDTO.getMatricula());
			servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
		}

		if (servidor.isPresent()) {		
			if  (!(servidorDTO.getEmail() == null) ) {		
				if   (servidor.get().getEmail() == null ) {
					servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
				}else
					if (!servidorDTO.getEmail().trim().equals(servidor.get().getEmail().trim()) && 
						!(servidor.get().toString().contains("@alba.ba.gov.br"))                && 							                                                                   
						!(servidor.get().toString().contains("@ALBA.BA.GOV.BR")) ) {	
						servidorSincronizacaoRh = setarDadosServidor(servidorDTO);

					}
			}
	  		if (!(servidorDTO.getNome() == null)  && !servidorDTO.getNome().trim().equalsIgnoreCase(servidor.get().getNome().trim()) ) {
				servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
			}
			if (!(servidorDTO.getCpf() == null )  &&  !servidorDTO.getCpf().trim().equalsIgnoreCase(servidor.get().getCpf().trim()) )  {
				servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
			}	
	  		if (!(servidorDTO.getStatus() == null)	  &&   !servidorDTO.getStatus().trim().equalsIgnoreCase(servidor.get().getStatus().trim()) ) {
				servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
			}	  		
	  		if (!(servidorDTO.getUnidade_id() == null)	  &&   !servidorDTO.getUnidade_id().equals(servidor.get().getUnidade_id())	 ) {	  		
				servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
			}			
	  		if (!(servidorDTO.getLotacao_id() == null)  &&   !servidorDTO.getLotacao_id().equals(servidor.get().getLotacao_id()) ) { 
				servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
			}			
			if (!servidorDTO.getRefeitorio().trim().equals(servidor.get().getRefeitorio().trim())) {
				servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
			}				
			if (!servidorDTO.getVacinado().equals(servidor.get().getVacinado())) {
				servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
			}			
		}
		
       return servidorSincronizacaoRh;
    } 
  	    
    
	public ServidorSincronizacaoRh setarDadosServidor(ServidorDTO servidorDTO) {
		ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
		servidorSincronizacaoRh.setCodigo(servidorDTO.getMatricula());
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
		servidorSincronizacaoRh.setIndicadorAtualizacao(INDICADOR_ATUALIZACAO);
		return servidorSincronizacaoRh;		
	}    
	    
}
