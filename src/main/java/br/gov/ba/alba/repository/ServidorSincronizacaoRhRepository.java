package br.gov.ba.alba.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.alba.model.ServidorSincronizacaoRh;

public interface ServidorSincronizacaoRhRepository extends JpaRepository<ServidorSincronizacaoRh, Long> {
	
	public Optional<ServidorSincronizacaoRh> findById(Long codigo);

}
