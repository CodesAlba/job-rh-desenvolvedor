package br.gov.ba.alba.repository.usuario;

import java.util.Optional;

import br.gov.ba.al.albamodel.Usuario;

public interface UsuarioRepositoryQuery {
	public Optional<Usuario> buscarUsuarioPorLogin(String loginUsuario);

}
