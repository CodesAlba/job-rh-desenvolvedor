package br.gov.ba.alba.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.albanetusuario.AlbanetUsuarioRepositoryQueries;

public interface AlbanetUsuarioRepository extends JpaRepository<UsuarioAlbanet, Long>, AlbanetUsuarioRepositoryQueries  {

	public Optional<UsuarioAlbanet> findByEmail(String email);

	public List<Usuario> findByCodigoIn(Long[] codigos);
	
	public UsuarioAlbanet findByCodigo(Long codigo);
	
	public List<UsuarioAlbanet> findByLotacaoCodigo(String codigoLotacao);
}
