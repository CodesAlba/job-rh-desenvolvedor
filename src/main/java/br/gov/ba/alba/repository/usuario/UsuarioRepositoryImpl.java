package br.gov.ba.alba.repository.usuario;

import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.Usuario;

public class UsuarioRepositoryImpl implements UsuarioRepositoryQuery {
	
	@PersistenceContext
	@Autowired
	private EntityManager manager;
	
	
	@Override
	public Optional<Usuario> buscarUsuarioPorLogin(String loginUsuario) {

	    StringBuilder sB = new StringBuilder();
	      
	      sB.append(" select usuario from {Usuario} usuario ")
	      	.append(" join fetch usuario.{pessoaFisica} pessoaFisica ")
	      	.append(" where lower(usuario.{login}) = lower(:loginUsuario)");
	      
        String queryFinal = sB.toString()
            .replace("{Usuario}", Usuario.class.getSimpleName())
            .replace("{pessoaFisica}", Usuario.PROPRIEDADE_PESSOA_FISICA)
            .replace("{login}", Usuario.PROPRIEDADE_LOGIN);
		
		return manager
				.createQuery(queryFinal, Usuario.class)
				.setParameter("loginUsuario", loginUsuario).
				getResultList().stream().findFirst();		
	}


}
