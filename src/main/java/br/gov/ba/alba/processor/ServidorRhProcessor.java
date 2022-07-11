package br.gov.ba.alba.processor;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;


public class ServidorRhProcessor implements ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> {
	
	private static final Logger log = LoggerFactory.getLogger(ServidorRhProcessor.class);
	
	final int identificadorAtualizacao = 1;
	
	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;	

	
    @Override
    public ServidorSincronizacaoRh process(final ServidorDTO servidorDTO) throws Exception {  
     	    	
    	ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
    	
    	Optional<ServidorSincronizacaoRh> servidor = servidorSincronizacaoRhRepository.findByCodigo(servidorDTO.getMatricula());   		
    			    	
		if (!servidor.isPresent()) {
	        log.info("-- ServidorRhProcessor -- INCLUSÃO  ------------------>" + servidorDTO.getMatricula());
			servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
		}

		if (servidor.isPresent()) {
			servidorSincronizacaoRh = compararDadosServidor(servidorDTO, servidor.get());
		}	
		
       return servidorSincronizacaoRh;
    } 
  	    
    

	public ServidorSincronizacaoRh  compararDadosServidor(ServidorDTO servidorDTO, ServidorSincronizacaoRh servidor) {
		
    	ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
    	
    	Boolean atualiza = false;
    	
		if (!(servidorDTO.getEmail() == null)) {
			if (servidor.getEmail() == null) {
				atualiza = true;
			} else if (!servidorDTO.getEmail().trim().equals(servidor.getEmail().trim())
					&& !(servidor.getEmail().toString().contains("@alba.ba.gov.br"))
					&& !(servidor.getEmail().toString().contains("@ALBA.BA.GOV.BR"))) {
				System.out.println("2=EMAIL= "+ servidorDTO.getMatricula()+ " - "+ servidorDTO.getEmail() + " - "+ servidor.getEmail());
				atualiza = true;
			}
		}
			
			if (servidorDTO.getNome() == null) {
				servidorDTO.setNome("NOME NÃO INFORMADO PELO RH");
				System.out.println("1=NOME= "+ servidorDTO.getMatricula()+ " - "+ servidorDTO.getNome() + " - "+ servidor.getNome());
				atualiza = true;
			} else {
				if (!servidorDTO.getNome().trim().equalsIgnoreCase(servidor.getNome().trim())) {
					System.out.println("2=NOME= "+ servidorDTO.getMatricula()+ " - "+ servidorDTO.getNome() + " - "+ servidor.getNome());
					atualiza = true;
				}
			}
			
		if (!(servidorDTO.getCpf() == null)
				&& !servidorDTO.getCpf().trim().equalsIgnoreCase(servidor.getCpf().trim())) {
			atualiza = true;
		}
		
		if (!(servidorDTO.getStatus() == null)
				&& !servidorDTO.getStatus().trim().equalsIgnoreCase(servidor.getStatus().trim())) {
			atualiza = true;
		}
		if (!(servidorDTO.getUnidade_id() == null)
				&& !servidorDTO.getUnidade_id().equals(servidor.getUnidade_id())) {
			atualiza = true;
		}
		if (!(servidorDTO.getLotacao_id() == null)
				&& !servidorDTO.getLotacao_id().equals(servidor.getLotacao_id())) {
			atualiza = true;
		}
		if (!servidorDTO.getRefeitorio().trim().equals(servidor.getRefeitorio().trim())) {
			atualiza = true;
		}
		if (!servidorDTO.getVacinado().equals(servidor.getVacinado())) {
			atualiza = true;
		}
		if ( !servidorDTO.getFoto().equals(servidor.getFoto())) {
			atualiza = true;
		}
		
		if (atualiza) {
	        log.info("-- ServidorRhProcessor ALTERAÇÃO ------------------>" + servidorDTO.getMatricula());
			servidorSincronizacaoRh = setarDadosServidor(servidorDTO);	
			return servidorSincronizacaoRh;
		}
		
	   return null;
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
		servidorSincronizacaoRh.setPagina(servidorDTO.getPagina());
		servidorSincronizacaoRh.setIndicadorAtualizacao(identificadorAtualizacao);
		return servidorSincronizacaoRh;		
	}    
	    
}
