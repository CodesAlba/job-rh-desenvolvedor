package br.gov.ba.alba.processor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.LotacaoRepository;


public class AlbanetProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> {
	
	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;	
	
	@Autowired
	private LotacaoRepository lotacaoRepository;

	public static String  LOTACAO_NAO_IDENTIFICADA   = "CP";
	
	
	public UsuarioAlbanet process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
		
		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));  
		
		if (userAlbanet == null){
			UsuarioAlbanet userAlbanetNovo = new UsuarioAlbanet();
			userAlbanet = userAlbanetNovo;
		}
		
		System.out.println("-- USUARIO ALBANET -->" + servidorSincronizacaoRh.getCodigo());

		List<Lotacao> listaDTOLotacao = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
		if (!listaDTOLotacao.isEmpty()) {
			userAlbanet.setLotacao(listaDTOLotacao.get(0));
		}else {			
			Optional<Lotacao> semLotacao = lotacaoRepository.findById(LOTACAO_NAO_IDENTIFICADA);			
			userAlbanet.setLotacao(semLotacao.get());
		}
		
		userAlbanet.setCodigo(Long.valueOf(servidorSincronizacaoRh.getCodigo()));
		userAlbanet.setCpf(servidorSincronizacaoRh.getCpf());
		userAlbanet.setNome(servidorSincronizacaoRh.getNome());
		userAlbanet.setStatus(servidorSincronizacaoRh.getStatus());
		userAlbanet.setCodigoUnidade(servidorSincronizacaoRh.getUnidade_id());
		userAlbanet.setRefeitorio("N");
		userAlbanet.setDataAdmissao(LocalDate.now());
		userAlbanet.setEmail(servidorSincronizacaoRh.getEmail());
		userAlbanet.setSincronizacao(true);

		return userAlbanet;
	}	
	


}
