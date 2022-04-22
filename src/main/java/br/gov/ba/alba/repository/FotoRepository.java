package br.gov.ba.alba.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.producao.Foto;

public interface FotoRepository extends JpaRepository<Foto, Long>{	
	public Optional<Foto> findByCodigo(Long codigo);
	
}

