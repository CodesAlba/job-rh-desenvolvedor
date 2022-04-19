package br.gov.ba.alba.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;


public interface ServidorSincronizacaoRhRepository extends JpaRepository<ServidorSincronizacaoRh, Long> {
	
	public Optional<ServidorSincronizacaoRh>   findByCodigo(String codigo);
	
}
