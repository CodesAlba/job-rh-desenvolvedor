package br.gov.ba.alba.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.repository.servidorsincronizacaoRh.ServidorSincronizacaoRhRepositoryQuery;


public interface ServidorSincronizacaoRhRepository extends JpaRepository<ServidorSincronizacaoRh, Long> , ServidorSincronizacaoRhRepositoryQuery {
	
	public Optional<ServidorSincronizacaoRh>   findByCodigo(String codigo);
	
}
