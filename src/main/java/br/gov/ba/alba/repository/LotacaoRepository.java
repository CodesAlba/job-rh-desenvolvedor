package br.gov.ba.alba.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.producao.Lotacao;

public interface LotacaoRepository extends JpaRepository<Lotacao, String>{
	
	public List<Lotacao> findLotacaoByNomeIgnoreCase(String nome);
	
	public List<Lotacao> findBylotacaoCodigoRH(Long lotacaoCodigoRH);
	
	public List<Lotacao> findByCodigo(String codigo);
		
	
	
}
