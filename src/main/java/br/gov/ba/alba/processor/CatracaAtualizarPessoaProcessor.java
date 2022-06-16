package br.gov.ba.alba.processor;


import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.catraca.PessoaCatraca;
import br.gov.ba.alba.repositorycatraca.PessoaCatracaRepository;
import br.gov.ba.alba.service.CatracaService;

public class CatracaAtualizarPessoaProcessor implements ItemProcessor<ServidorSincronizacaoRh, PessoaCatraca> {
	
	@Autowired
	private PessoaCatracaRepository pessoaCatracaRepository;	
	
	@Autowired
	private CatracaService catracaService;
	
	@Override
	public PessoaCatraca process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {
	
		System.out.println("-- PESSOA ------> " + servidorSincronizacaoRh.getCodigo() );
		Long   matriculaComUnidade = catracaService.montarMatriculaPessoaCatraca(servidorSincronizacaoRh.getCodigo(), servidorSincronizacaoRh.getUnidade_id());			
		String matriculaSemUnidade = servidorSincronizacaoRh.getCodigo();

		PessoaCatraca pessoaCatraca = pessoaCatracaRepository.buscarPessoaCatracaPorMatriculaRh(matriculaComUnidade, Long.valueOf(matriculaSemUnidade)); 
				
		if (pessoaCatraca != null) {
			pessoaCatraca = catracaService.setarNomeStatusPessoaCatraca(pessoaCatraca, servidorSincronizacaoRh);
			System.out.println("-- PESSOA -->"+pessoaCatraca.getMatricula());
		}	
	
		return pessoaCatraca;
	 }
}
