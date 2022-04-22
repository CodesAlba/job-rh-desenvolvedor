package br.gov.ba.alba.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	public Optional<Usuario> findByLogin(String login);
	
	public Usuario findByCodigo(Long codigo);

	public List<Usuario> findByCodigoIn(Long[] codigos);
	
	public List<Usuario> findByAtivo(String status);

}
