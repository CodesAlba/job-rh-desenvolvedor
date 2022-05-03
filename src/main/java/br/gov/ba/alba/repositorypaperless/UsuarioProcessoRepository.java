package br.gov.ba.alba.repositorypaperless;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repositorypaperless.usuario.UsuarioProcessoRepositoryQueries;


public interface UsuarioProcessoRepository extends JpaRepository<UsuarioProcesso, Long> , UsuarioProcessoRepositoryQueries  {

}
