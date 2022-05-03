package br.gov.ba.alba.repositorypaperless.usuario;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.paperless.UsuarioProcesso;

public class UsuarioProcessoRepositoryImpl implements UsuarioProcessoRepositoryQueries {
	
	@Autowired
	@Qualifier("paperlessEntityManagerFactory") 
	private EntityManager manager;
	
	
	@Override
	@Transactional(readOnly=true)
	public UsuarioProcesso buscarUsuarioPaperlessPorCadastro(String matricula) {
		
		StringBuilder sql = new StringBuilder();
		
		sql.append(" select usuario from {UsuarioProcesso} usuario ")
		   .append("  where usuario.loginUsuario = :matricula");

		String queryFinal = sql.toString().replace("{UsuarioProcesso}", UsuarioProcesso.class.getSimpleName());
		
		try {			
			UsuarioProcesso usuario = manager.createQuery(queryFinal.toString(), UsuarioProcesso.class)
					.setParameter("matricula", matricula)
					.getSingleResult();			
			return usuario;
		}
		catch (NoResultException nre) {
			return null;
		}			
	}
	
	
}