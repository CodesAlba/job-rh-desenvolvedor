package br.gov.ba.alba.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.acessoalba.Grupo;
import br.gov.ba.alba.repository.grupo.GrupoRepositoryQueries;

public interface GrupoRepository extends JpaRepository<Grupo, Long> , GrupoRepositoryQueries {

}
