package br.gov.ba.alba.processor;

import java.time.LocalDateTime;

import javax.persistence.EntityManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.paperless.DepartamentoUsuario;
import br.gov.ba.alba.repositorypaperless.DepartamentoUsuarioRepository;


public class PaperlessDepartamentoProcessor implements ItemProcessor<Lotacao, DepartamentoUsuario>{
	
	private static final Logger log = LoggerFactory.getLogger(PaperlessDepartamentoProcessor.class);
	
    @Autowired
    @Qualifier("paperlessEntityManagerFactory")
    private EntityManagerFactory paperlessEntityManagerFactory;

	@Autowired
	private DepartamentoUsuarioRepository departamentoUsuarioRepository;
	
	
	@Override
	public DepartamentoUsuario process(final Lotacao lotacao) throws Exception {
		 
		DepartamentoUsuario departamentoUsuario = new DepartamentoUsuario();
		
		long situacaoDepartamentoAtivo = 1l;
		String tipoDepartamentoIntegracao = "INTEGRACAO";
			
		DepartamentoUsuario departamento = departamentoUsuarioRepository.buscarDepartamentoPorCodigo(lotacao.getCodigo());
			
		if (departamento == null) {
			DepartamentoUsuario departamentoPaperless = departamentoUsuarioRepository.buscarDepartamentoPorNome(lotacao.getNome());
			if (departamentoPaperless == null) {
		        log.debug("-- PaperlessDepartamentoProcessor -------------------->" + lotacao.getNome() + " = " + lotacao.getLotacaoCodigoRH());
				departamentoUsuario.setCodDepartamentoCliente(lotacao.getCodigo());
				departamentoUsuario.setNomeDepartamento(lotacao.getNome());
				departamentoUsuario.setSituacaoDepartamento(situacaoDepartamentoAtivo);
				departamentoUsuario.setCodTipoDepartamento(tipoDepartamentoIntegracao);
				departamentoUsuario.setRespCriacaoDepartamento("sincronização ALBA");
				departamentoUsuario.setDataCriacaoDepartamento(LocalDateTime.now());
			}
		}
		return departamentoUsuario;
	 }

}
