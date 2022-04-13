package br.gov.ba.alba.processor;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.model.ServidorSincronizacaoRh;

public class TransformProcessor  implements ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> {

    private static final Logger log = LoggerFactory.getLogger(TransformProcessor.class);  
    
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
//    	servidorRh.setDataUltimaAtualizacao(LocalDateTime.now());
    	
        return servidorRh;
         
        } 
    } 

