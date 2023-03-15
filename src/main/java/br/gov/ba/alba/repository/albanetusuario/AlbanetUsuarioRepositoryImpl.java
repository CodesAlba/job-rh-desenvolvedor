package br.gov.ba.alba.repository.albanetusuario;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;

public class AlbanetUsuarioRepositoryImpl implements AlbanetUsuarioRepositoryQueries{
	
	@PersistenceContext
	@Qualifier("entityManagerFactory") 
	private EntityManager manager;


	@Override
	public UsuarioAlbanet buscarUsuarioComLotacao(Long codigo) {
		try {
			
		      StringBuilder sB = new StringBuilder();
		      
		      sB.append("select albanet from {UsuarioAlbanet} albanet ")
		        .append(" left join albanet.lotacao lot ")		      
                .append("where albanet.codigo = :codigo ");
                         
           String queryFinal = sB.toString()
       		   .replace("{UsuarioAlbanet}", UsuarioAlbanet.class.getSimpleName());

           UsuarioAlbanet usuarioAlbanet = manager
			 		.createQuery(queryFinal.toString(), UsuarioAlbanet.class)
			 		.setParameter("codigo", codigo)
			 		.getSingleResult();

			return usuarioAlbanet;
			
		} catch (NoResultException e) {
			return null;
		}
	}
	
	
	

}
