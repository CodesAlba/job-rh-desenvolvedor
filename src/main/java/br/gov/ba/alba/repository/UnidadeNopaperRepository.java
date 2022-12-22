package br.gov.ba.alba.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.UnidadeNopaper;

public interface UnidadeNopaperRepository extends JpaRepository<UnidadeNopaper, Long>  {
	
	public UnidadeNopaper findByExternalId(String externalId);

}



