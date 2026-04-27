package br.gov.ba.alba.processor;

import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;
import br.gov.ba.alba.service.LogService;


public class ServidorRhProcessor implements ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> {
	
	private static final Logger log = LoggerFactory.getLogger(ServidorRhProcessor.class);
	
	final int identificadorAtualizacao = 1;
	
	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;	
	
	@Autowired
	private LogService 	logService;

	
    @Override
    public ServidorSincronizacaoRh process(final ServidorDTO servidorDTO) throws Exception {  
     	    	
    	ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
    	
    	Optional<ServidorSincronizacaoRh> servidor = servidorSincronizacaoRhRepository.findByCodigo(servidorDTO.getMatricula());   		
    			    	
		if (!servidor.isPresent()) {
	        log.info("-- ServidorRhProcessor -- INCLUSÃO  ------------------>" + servidorDTO.getMatricula());		
			logService.gerarLog(Integer.parseInt(servidorDTO.getMatricula()), servidorDTO.getNome(), "NOVO SERVIDOR" );
			servidorSincronizacaoRh = setarDadosServidor(servidorDTO);
		}
		if (servidor.isPresent()) {
			servidorSincronizacaoRh = compararDadosServidor(servidorDTO, servidor.get());
		}	
		
       return servidorSincronizacaoRh;
    } 
  	    
    

	public ServidorSincronizacaoRh  compararDadosServidor(ServidorDTO servidorDTO, ServidorSincronizacaoRh servidor) {
		
    	ServidorSincronizacaoRh servidorSincronizacaoRh = new ServidorSincronizacaoRh();
    	
    	Integer matricula = Integer.parseInt(servidorDTO.getMatricula());
    	
    	Boolean atualiza = false;
    	
		if (!(servidorDTO.getEmail() == null)) {
			if (servidor.getEmail() == null) {
				logService.gerarLog(matricula, servidorDTO.getEmail(), servidor.getEmail() );
				atualiza = true;
			} else if (!servidorDTO.getEmail().toLowerCase().trim().equals(servidor.getEmail().toLowerCase().trim())
					&& !(servidor.getEmail().toString().contains("@alba.ba.gov.br"))
					&& !(servidor.getEmail().toString().contains("@ALBA.BA.GOV.BR"))) {
				atualiza = true;
				logService.gerarLog(matricula, servidorDTO.getEmail(), servidor.getEmail() );
			}
		}
			
		if (servidorDTO.getNome() == null) {
			servidorDTO.setNome("NOME NÃO INFORMADO PELO RH");
			logService.gerarLog(matricula, servidorDTO.getNome(), servidor.getNome() );
			atualiza = true;
		} else {
			if (!servidorDTO.getNome().trim().equalsIgnoreCase(servidor.getNome().trim())) {
				logService.gerarLog(matricula, servidorDTO.getNome(), servidor.getNome() );
				atualiza = true;
			}
		}
			
		if (!(servidorDTO.getCpf() == null)  &&  !servidorDTO.getCpf().trim().equalsIgnoreCase(servidor.getCpf().trim())) {
			logService.gerarLog(matricula, servidorDTO.getCpf(), servidor.getCpf() );
			atualiza = true;
		}
		
		if (!(servidorDTO.getStatus() == null)  &&  !servidorDTO.getStatus().trim().equalsIgnoreCase(servidor.getStatus().trim())) {
			logService.gerarLog(matricula, servidorDTO.getStatus(), servidor.getStatus() );
			atualiza = true;
		}
		if (!(servidorDTO.getUnidade_id() == null)  &&  !servidorDTO.getUnidade_id().equals(servidor.getUnidade_id())) {
			logService.gerarLog(matricula, servidorDTO.getUnidade_id().toString(), servidor.getUnidade_id().toString());
			atualiza = true;
		}
		if (!(servidorDTO.getLotacao_id() == null)  &&  !servidorDTO.getLotacao_id().equals(servidor.getLotacao_id())) {
			logService.gerarLog(matricula, servidorDTO.getLotacao_id().toString(), servidor.getLotacao_id().toString());
			atualiza = true;
		}
//		if (servidorDTO.getRefeitorio() != null && !java.util.Objects.equals(servidorDTO.getRefeitorio().trim(), (servidor.getRefeitorio() != null ? servidor.getRefeitorio().trim() : null))) {
//			logService.gerarLog(matricula, servidorDTO.getRefeitorio(), servidor.getRefeitorio());
//			atualiza = true;
//		}
//		if (servidorDTO.getVacinado() != null && !java.util.Objects.equals(servidorDTO.getVacinado(), servidor.getVacinado())) {
//			logService.gerarLog(matricula, servidorDTO.getVacinado(), servidor.getVacinado());
//			atualiza = true;
//		}
		if (!java.util.Objects.equals(servidorDTO.getFoto(), servidor.getFoto())) {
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
		servidorSincronizacaoRh.setDataUltimaSincronizacao(LocalDateTime.now());
		
		return servidorSincronizacaoRh;		
	}    
	    
}
