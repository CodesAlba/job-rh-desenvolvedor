package br.gov.ba.alba.processor;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.catraca.PessoaCatraca;
import br.gov.ba.alba.repositorycatraca.PessoaCatracaRepository;
import br.gov.ba.alba.service.CatracaService;

public class CatracaAtualizarPessoaProcessor implements ItemProcessor<ServidorSincronizacaoRh, PessoaCatraca> {
	
	private static final Logger log = LoggerFactory.getLogger(CatracaAtualizarPessoaProcessor.class);
	
	@Autowired
	private PessoaCatracaRepository pessoaCatracaRepository;	
	
	@Autowired
	private CatracaService catracaService;
	
	@Override
	public PessoaCatraca process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {
	
		Long   matriculaComUnidade = catracaService.montarMatriculaPessoaCatraca(servidorSincronizacaoRh.getCodigo(), servidorSincronizacaoRh.getUnidade_id());			
		String matriculaSemUnidade = servidorSincronizacaoRh.getCodigo();

		PessoaCatraca pessoaCatraca = pessoaCatracaRepository.buscarPessoaCatracaPorMatriculaRh(matriculaComUnidade, Long.valueOf(matriculaSemUnidade)); 
				
		if (pessoaCatraca != null) {
			pessoaCatraca = catracaService.setarNomeStatusPessoaCatraca(pessoaCatraca, servidorSincronizacaoRh);
	        log.debug("-- PessoaCatraca -- ALTERAÇÃO  ------------------>" + pessoaCatraca.getMatricula());
		}	
	
		return pessoaCatraca;
	 }
}
