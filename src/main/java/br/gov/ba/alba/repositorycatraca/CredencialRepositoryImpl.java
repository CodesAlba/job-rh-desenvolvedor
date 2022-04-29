package br.gov.ba.alba.repositorycatraca;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.catraca.Credencial;

public class CredencialRepositoryImpl implements CredencialRepositoryQuery {

	@Autowired
	@Qualifier("catracaEntityManagerFactory") 
	private EntityManager manager;
	
	
	
	@Override
	public Credencial buscarCredencialPorMatricula(Long matricula) {	
		
		try {		
		      StringBuilder sB = new StringBuilder();
		      
		      sB.append(" select credencial from {Credencial}  credencial ")      
                .append("  where credencial.numeroCredencial = :matricula ");
                       
		      String queryFinal = sB.toString().replace("{Credencial}", Credencial.class.getSimpleName());

		      Credencial credencial = manager
			 		.createQuery(queryFinal.toString(), Credencial.class)
			 		.setParameter("matricula", matricula)
			 		.getSingleResult();

			return credencial;
			
		} catch (NoResultException e) {
			return null;
		}	
	
	}

	
	
	
}
