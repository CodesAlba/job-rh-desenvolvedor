package br.gov.ba.alba.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.GrupoNopaper;

public interface GrupoNopaperRepository extends JpaRepository<GrupoNopaper, String>{
	
	public GrupoNopaper findByExternalId(String externalId);
	public GrupoNopaper findByCodigoGrupo(String codigo);

}
