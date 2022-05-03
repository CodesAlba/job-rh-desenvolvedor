package br.gov.ba.alba.repositorypaperless;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import br.gov.ba.al.paperless.DepartamentoUsuario;
import br.gov.ba.alba.repositorypaperless.departamentousuario.DepartamentoUsuarioRepositoryQueries;



public interface DepartamentoUsuarioRepository extends JpaRepository<DepartamentoUsuario, Long> , DepartamentoUsuarioRepositoryQueries  {
	
	public Optional<DepartamentoUsuario> findByCodDepartamento(String codDepartamento);
	
}
