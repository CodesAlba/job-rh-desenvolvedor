package br.gov.ba.alba.repository.grupo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.hibernate.sql.JoinType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.acessoalba.Grupo;
import br.gov.ba.al.albamodel.acessoalba.Sistema;


public class GrupoRepositoryImpl implements GrupoRepositoryQueries {	
	
	@PersistenceContext
	@Autowired
	private EntityManager manager;

	public static final String  GRUPO_SERVIDOR_ALBA_ASSINADOR      = "GRUPO SERVIDOR ALBA ASSINADOR";
	public static final String  GRUPO_EMISSAO_CERTIFICADO_DIGITAL = "Assinar Documento";
	public static final String  GRUPO_SERVIDOR_ALBA_AVA = "GRUPO SERVIDOR ALBA AVA";

	
	
	@Transactional(readOnly = true)
	@Override
	public Grupo buscarPermissoesPorGrupo(Long codigo) {
		Criteria criteria = manager.unwrap(Session.class).createCriteria(Grupo.class);
		criteria.createAlias("permissoes", "p", JoinType.LEFT_OUTER_JOIN);
		criteria.add(Restrictions.eq("codigo", codigo));
		criteria.setResultTransformer(Criteria.DISTINCT_ROOT_ENTITY);
		return (Grupo) criteria.uniqueResult();		
	}
		
	@Override
	public Grupo buscarGrupo(Long codigo) {
		return manager.createQuery(
				"select grupo from Grupo grupo where grupo.codigo = :codigo", Grupo.class)
				.setParameter("codigo", codigo)
				.getSingleResult();		
	}
	
	
	@Override
	public Grupo buscarGrupoPermissoesPorCodigoGrupo(Long codigo) {
		try {			
		     StringBuilder sB = new StringBuilder();
		      
		      sB.append(" select grupo from {Grupo} grupo ")
                .append("  inner join grupo.{permissoes} permissoes ")
                .append("  where grupo.{codigo} = :codigo"   );
                           
             String queryFinal = sB.toString()
         		   .replace("{Grupo}", Grupo.class.getSimpleName())
         		   .replace("{permissoes}", Grupo.PROPRIEDADE_PERMISSOES)
         		   .replace("{codigo}", Grupo.PROPRIEDADE_CODIGO);
             
             Grupo grupo = manager
			 		.createQuery(queryFinal.toString(), Grupo.class)
			 		.setParameter("codigo", codigo)
			 		.getSingleResult();
             
			return grupo;
		} catch (NoResultException e) {
			return null;
		}
	}


	@Override
	public Optional<Grupo> buscarGrupoNome(String nome) {

		return  manager.createQuery(
				"select grupo from Grupo grupo where grupo.nome = :nome", Grupo.class)
				.setParameter("nome", nome)
				.getResultList().stream().findFirst();	
	}


	@Override
	public List<Grupo> buscarGruposPorCodigoDoSistema(Long codigo) {
		try {			
		      StringBuilder sB = new StringBuilder();
		      
		      sB.append(" select grupo from {Grupo} grupo ")
		        .append("   join fetch grupo.{sistema} sistema ")
		        .append("  where sistema.{codigo} = :codigo ");
                
             String queryFinal = sB.toString()
         		   .replace("{Grupo}", Grupo.class.getSimpleName())
         		   .replace("{sistema}", Grupo.PROPRIEDADE_SISTEMA)
         		   .replace("{codigo}", Sistema.PROPRIEDADE_CODIGO);
         		   	
             return manager.createQuery(queryFinal.toString(), Grupo.class)
			 		.setParameter("codigo", codigo)
			 		.getResultList();
             
		} catch (NoResultException e) {
			return null;
		}
	}
	
	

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


	@Override
	public List<Object> buscarGruposPorUsuario(Long codigoUsuario) {
		try {			
		      StringBuilder sB = new StringBuilder();

		      sB.append(" select gra_codigo, gra_nome, usu_codigo, sis_codigo from (")
		      	.append(" select ga.gra_codigo, ga.gra_nome, usu_codigo, sis_codigo from acessoalba.GRUPO_ACESSO ga")
		      	.append(" inner join acessoalba.USUARIO_GRUPO_ACESSO uga on ga.gra_codigo = uga.gra_codigo")
				.append(" where uga.usu_codigo = " + Long.toString(codigoUsuario))
				.append(" UNION ALL")
				.append(" select ga2.gra_codigo, ga2.gra_nome, null, ga2.sis_codigo from acessoalba.GRUPO_ACESSO ga2")
				.append(" where ga2.gra_codigo not in")
				.append(" (select uga3.gra_codigo from acessoalba.USUARIO_GRUPO_ACESSO uga3")
				.append(" where uga3.usu_codigo = " + Long.toString(codigoUsuario) + ") ) grupo")
				.append(" order by grupo.sis_codigo, grupo.gra_nome");

		        Query query = manager.createNativeQuery(sB.toString());

		        return query.getResultList();
		      
		} catch (NoResultException e) {
			return null;
		}
	}
	
	

}


