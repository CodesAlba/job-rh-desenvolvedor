package br.gov.ba.alba.processor;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.catraca.Credencial;
import br.gov.ba.al.catraca.CredencialPessoa;
import br.gov.ba.al.catraca.PessoaCatraca;
import br.gov.ba.alba.dto.CatracaDTO;
import br.gov.ba.alba.repositorycatraca.CredencialRepository;
import br.gov.ba.alba.repositorycatraca.PessoaCatracaRepository;
import br.gov.ba.alba.service.CatracaParserService;
import br.gov.ba.alba.service.CatracaService;

public class CatracaCredencialPessoaProcessor implements ItemProcessor<ServidorSincronizacaoRh, List<CredencialPessoa>> {
	
	private static final Logger log = LoggerFactory.getLogger(CatracaCredencialPessoaProcessor.class);
	
	@Autowired
	private CredencialRepository credencialRepository;
	
	@Autowired
	private PessoaCatracaRepository pessoaCatracaRepository;	
	
	@Autowired
	private CatracaService catracaService;
	
	@Autowired
	private CatracaParserService catracaParserService;
	
	
	@Override
	public List<CredencialPessoa> process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {
		Long   matriculaComUnidade = catracaService.montarMatriculaPessoaCatraca(servidorSincronizacaoRh.getCodigo(), servidorSincronizacaoRh.getUnidade_id());			
		String matriculaSemUnidade = servidorSincronizacaoRh.getCodigo();
		
		List<CredencialPessoa> listaCredencialPessoa = new ArrayList<CredencialPessoa>();	
		
		CatracaDTO catracaDTO = new CatracaDTO();
		
		PessoaCatraca pessoaCatraca = pessoaCatracaRepository.buscarPessoaCatracaPorMatriculaRh(matriculaComUnidade, Long.valueOf(matriculaSemUnidade)); 
	
		if (pessoaCatraca == null) {
			pessoaCatraca = catracaService.setarPessoaCatracaCompleta(matriculaComUnidade, servidorSincronizacaoRh);
	        log.debug("-- CatracaCredencialPessoaProcessor -------------------->" +pessoaCatraca.getNome()+" = "+ pessoaCatraca.getMatricula()+" = "+matriculaComUnidade);
			catracaDTO.setPessoaCatraca(pessoaCatraca);
	
			Credencial credencial = obterCredencial(Long.getLong(matriculaSemUnidade));
			if (credencial == null) {
				credencial = catracaService.setarCredencialCrachaNovoQrCode(matriculaSemUnidade, pessoaCatraca , servidorSincronizacaoRh);
				catracaDTO.setCredencialNova(credencial);
				catracaDTO.setCredencialPessoaNova(catracaService.setarCredencialPessoaCrachaNovoQrCode(credencial, pessoaCatraca, servidorSincronizacaoRh));
			}
			
			 credencial = obterCredencial(matriculaComUnidade);
			if (credencial == null) {
				credencial = catracaService.setarCredencialCrachaVelho(matriculaComUnidade, pessoaCatraca , servidorSincronizacaoRh);
				catracaDTO.setCredencialVelha(credencial);
				catracaDTO.setCredencialPessoaVelha(catracaService.setarCredencialPessoaCrachaVelho(credencial, pessoaCatraca, servidorSincronizacaoRh));
			}
			
			listaCredencialPessoa = catracaParserService.gerarListaCredencialPessoa(catracaDTO);
		}
		return listaCredencialPessoa;		 
	 }
	
	

	
	public Credencial  obterCredencial(Long matricula) {
		
		Credencial credencial= new Credencial();			
		credencial = credencialRepository.buscarCredencialPorMatricula(matricula);		
		return credencial;
	}

}
