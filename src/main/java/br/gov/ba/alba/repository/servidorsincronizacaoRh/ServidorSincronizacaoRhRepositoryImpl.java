package br.gov.ba.alba.repository.servidorsincronizacaoRh;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;

public class ServidorSincronizacaoRhRepositoryImpl implements ServidorSincronizacaoRhRepositoryQuery {

	@PersistenceContext
	@Qualifier("entityManagerFactory")
	private EntityManager manager;



	@Override
	public List<ServidorSincronizacaoRh> buscarServidoresMarcadosParaAtualizacao() {
		try {			
		      StringBuilder sql = new StringBuilder();	
		      
		      sql.append("select servidor from ServidorSincronizacaoRh servidor where servidor.indicadorAtualizacao = 1      ");
		      
		      List<ServidorSincronizacaoRh> listaServidores = manager
		    		  .createQuery(sql.toString(), ServidorSincronizacaoRh.class)
		    		  .getResultList();

			  return listaServidores;
		      
		} catch (NoResultException e) {
			return null;
		}
	}

}
