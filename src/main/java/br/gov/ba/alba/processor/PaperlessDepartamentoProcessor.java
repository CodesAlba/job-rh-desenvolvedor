package br.gov.ba.alba.processor;



import java.time.LocalDateTime;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.paperless.DepartamentoUsuario;
import br.gov.ba.alba.repositorypaperless.DepartamentoUsuarioRepository;


public class PaperlessDepartamentoProcessor implements ItemProcessor<Lotacao, DepartamentoUsuario>{

	@Autowired
	private DepartamentoUsuarioRepository departamentoUsuarioRepository;
	
	
	@Override
	public DepartamentoUsuario process(final Lotacao lotacao) throws Exception {
		 
		DepartamentoUsuario departamentoUsuario = new DepartamentoUsuario();
		
		long situacaoDepartamentoAtivo = 1l;
		String tipoDepartamentoIntegracao = "INTEGRACAO";
			
		DepartamentoUsuario departamento = departamentoUsuarioRepository.buscarDepartamentoPorCodigo(lotacao.getCodigo());
			
		if (departamento == null) {
			System.out.println("====>DETARTAMENTO 1 ====> "+ lotacao.getCodigo()+" = "+lotacao.getNome());
			DepartamentoUsuario departamentoPaperless = departamentoUsuarioRepository.buscarDepartamentoPorNome(lotacao.getCodigo());	
			if ( departamentoPaperless == null) {
				System.out.println("====>DETARTAMENTO 2 ====> "+ lotacao.getNome()+ " = "+ lotacao.getLotacaoCodigoRH());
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
