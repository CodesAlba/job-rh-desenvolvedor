package br.gov.ba.alba.processor;

import java.util.ArrayList;
import java.util.List;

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

public class CatracaProcessor implements ItemProcessor<ServidorSincronizacaoRh, List<CredencialPessoa>> {
	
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
		
		System.out.println("===INICIO PROCESSOR===========================================>"+servidorSincronizacaoRh.getCodigo());
		
		PessoaCatraca pessoaCatraca = obterPessoaCatraca(servidorSincronizacaoRh);
		catracaDTO.setPessoaCatraca(pessoaCatraca);
		System.out.println("====>PESSOA====>"+pessoaCatraca.getMatricula()+" = codigo = "+pessoaCatraca.getCodigo());
		
		Credencial credencial = obterCredencial(matriculaComUnidade);
		if (credencial == null) {
			credencial = catracaService.setarCredencialCrachaVelho(matriculaComUnidade, pessoaCatraca , servidorSincronizacaoRh);
			System.out.println("====>INCLUSAO CREDENCIAL velha====>"+credencial.getNumeroCredencial()+" = codigo = "+pessoaCatraca.getCodigo());
		}	
		catracaDTO.setCredencialVelha(credencial);
		System.out.println("====>CREDENCIAL velha====>"+credencial.getNumeroCredencial()+" = codigo = "+pessoaCatraca.getCodigo());
		catracaDTO.setCredencialPessoaVelha(catracaService.setarCredencialPessoaCrachaVelho(credencial, pessoaCatraca, servidorSincronizacaoRh));
		
		credencial = obterCredencial(Long.getLong(matriculaSemUnidade));
		if (credencial == null) {
			credencial = catracaService.setarCredencialCrachaNovoQrCode(matriculaSemUnidade, pessoaCatraca , servidorSincronizacaoRh);
			System.out.println("====>INCLUSAO CREDENCIAL nova====>"+credencial.getNumeroCredencial()+" = codigo = "+pessoaCatraca.getCodigo());
		}
		catracaDTO.setCredencialNova(credencial);
		System.out.println("====>CREDENCIAL nova====>"+credencial.getNumeroCredencial()+" = codigo = "+pessoaCatraca.getCodigo());
		catracaDTO.setCredencialPessoaNova(catracaService.setarCredencialPessoaCrachaNovoQrCode(credencial, pessoaCatraca, servidorSincronizacaoRh));

		listaCredencialPessoa = catracaParserService.gerarListaCredencialPessoa(catracaDTO);
		
		return listaCredencialPessoa;		 
	 }
	
	
	public PessoaCatraca  obterPessoaCatraca(ServidorSincronizacaoRh servidorSincronizacaoRh) {
		
		Long   matriculaComUnidade = catracaService.montarMatriculaPessoaCatraca(servidorSincronizacaoRh.getCodigo(), servidorSincronizacaoRh.getUnidade_id());			
		String matriculaSemUnidade = servidorSincronizacaoRh.getCodigo();
	
		PessoaCatraca pessoaCatraca = pessoaCatracaRepository.buscarPessoaCatracaPorMatriculaRh(matriculaComUnidade, Long.valueOf(matriculaSemUnidade)); 
		
		if (pessoaCatraca != null) {
			pessoaCatraca = catracaService.setarNomeStatusPessoaCatraca(pessoaCatraca, servidorSincronizacaoRh);
			System.out.println("== EXISTENTE PessoaCatraca==>"+pessoaCatraca.getNome()+" = "+ pessoaCatraca.getMatricula());
		}		
		if (pessoaCatraca == null) {
			pessoaCatraca = catracaService.setarPessoaCatracaCompleta(matriculaComUnidade, servidorSincronizacaoRh);
			System.out.println("== NOVA PessoaCatraca==>"+pessoaCatraca.getNome()+" = "+ pessoaCatraca.getMatricula());
		}
		return pessoaCatraca;
	}
	
	public Credencial  obterCredencial(Long matricula) {
		
		Credencial credencial= new Credencial();			
		credencial = credencialRepository.buscarCredencialPorMatricula(matricula);		
		return credencial;
	}

}
