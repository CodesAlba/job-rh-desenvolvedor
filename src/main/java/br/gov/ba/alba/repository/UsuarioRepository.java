package br.gov.ba.alba.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.alba.repository.usuario.UsuarioRepositoryQuery;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> , UsuarioRepositoryQuery {

	public Optional<Usuario> findByLogin(String login);
	
	public Usuario findByCodigo(Long codigo);

	public List<Usuario> findByCodigoIn(Long[] codigos);
	
	public List<Usuario> findByAtivo(String status);
	
	@Query("  select u from Usuario u "
			+ "where lower(u.login) = lower(:login) "
			+ "  and u.ativo = 'A' "
			+ "  and u.unidade = 10")
	Usuario buscarUsuarioMilitar(@Param("login") String login);

}
