package br.gov.ba.alba.processor;

import java.time.LocalDate;
import java.util.List;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.LotacaoRepository;


public class AlbanetProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> {
	
	@Autowired
	private LotacaoRepository lotacaoRepository;

	
	public UsuarioAlbanet process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {   
	
		UsuarioAlbanet userAlbanet = new UsuarioAlbanet();
		
		System.out.println("====USUARIO ALBANET====>"+servidorSincronizacaoRh.getCodigo());
		
  		List<Lotacao> listaDTOLotacao  = lotacaoRepository.findBylotacaoCodigoRH(servidorSincronizacaoRh.getLotacao_id());
  		userAlbanet.setLotacao(listaDTOLotacao.get(0));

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
