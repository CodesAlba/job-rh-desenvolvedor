package br.gov.ba.alba.repositorypaperless.departamentousuario;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.paperless.DepartamentoUsuario;

public class DepartamentoUsuarioRepositoryImpl implements DepartamentoUsuarioRepositoryQueries {
	
	@PersistenceContext
	@Autowired	
	@Qualifier("paperlessEntityManagerFactory") 
	private EntityManager manager;
	
	
	@Override
	public DepartamentoUsuario buscarDepartamentoPorCodigo(String codigo) {		
		
		manager.getTransaction().begin(); 
	
		StringBuilder sql = new StringBuilder();
		
			sql.append(" select d from {DepartamentoUsuario} d ")
			   .append("  where d.codDepartamentoCliente = :codigo");

			String queryFinal = sql.toString().replace("{DepartamentoUsuario}", DepartamentoUsuario.class.getSimpleName());
		
		try {			
			DepartamentoUsuario departamentoUsuario = manager	
					.createQuery(queryFinal.toString(), DepartamentoUsuario.class)
					.setParameter("codigo", codigo)
					.getSingleResult();			
			return departamentoUsuario;
		}
		catch (NoResultException nre) {
			return null;
		}			
	}
	
	
	
	@Override
	public DepartamentoUsuario buscarDepartamentoPorNome(String nome) {
		
		manager.getTransaction().begin(); 
	
		StringBuilder sql = new StringBuilder();
		
		sql.append(" select d from {DepartamentoUsuario} d ")
		   .append("  where d.nomeDepartamento like :nome ");

		String queryFinal = sql.toString().replace("{DepartamentoUsuario}", DepartamentoUsuario.class.getSimpleName());
	
		try {
		   List<DepartamentoUsuario> departamentos = manager
				   .createQuery(queryFinal.toString(), DepartamentoUsuario.class)
				   .setParameter("nome",  "%"+nome+"%")
				   .getResultList();
		   
		    if (departamentos == null || departamentos.size() == 0) {
		        return null;
		    }
		
			return departamentos.get(0);
		}
			catch (NoResultException nre) {
				return null;
		}	
		
	}
	

}
