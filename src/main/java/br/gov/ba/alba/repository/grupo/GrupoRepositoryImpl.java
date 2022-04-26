package br.gov.ba.alba.repository.grupo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.acessoalba.Grupo;


public class GrupoRepositoryImpl implements GrupoRepositoryQueries {	
	
	@PersistenceContext
	@Autowired
	private EntityManager manager;

	public static final String  GRUPO_SERVIDOR_ALBA_ASSINADOR      = "GRUPO SERVIDOR ALBA ASSINADOR";
	public static final String  GRUPO_EMISSAO_CERTIFICADO_DIGITAL = "Assinar Documento";
	public static final String  GRUPO_SERVIDOR_ALBA_AVA = "GRUPO SERVIDOR ALBA AVA";

	

	@Override
	public List<Grupo> buscarGrupoPorNome() {
		try {			
			
			Collection<String> nomeGrupos = new ArrayList<String>();
			nomeGrupos.add(GRUPO_SERVIDOR_ALBA_ASSINADOR);
			nomeGrupos.add(GRUPO_EMISSAO_CERTIFICADO_DIGITAL);
			nomeGrupos.add(GRUPO_SERVIDOR_ALBA_AVA);
			
		      StringBuilder sB = new StringBuilder();
		      
		      sB.append(" select grupo from {Grupo} grupo ")
		        .append("   join fetch grupo.{sistema} sistema ")
		        .append("  where grupo.{nome} IN (:nomeGrupos) ");
                
             String queryFinal = sB.toString()
         		   .replace("{Grupo}", Grupo.class.getSimpleName())
         		   .replace("{sistema}", Grupo.PROPRIEDADE_SISTEMA)
         		   .replace("{nome}", Grupo.PROPRIEDADE_NOME);
         		   	
             return manager.createQuery(queryFinal.toString(), Grupo.class)
			 		.setParameter("nomeGrupos", nomeGrupos)
			 		.getResultList();
             
		} catch (NoResultException e) {
			return null;
		}
	}


}


