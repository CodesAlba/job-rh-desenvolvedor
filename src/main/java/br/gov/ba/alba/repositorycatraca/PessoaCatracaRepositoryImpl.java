package br.gov.ba.alba.repositorycatraca;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.catraca.PessoaCatraca;


public class PessoaCatracaRepositoryImpl implements PessoaCatracaRepositoryQuery {

	@Autowired
	@Qualifier("catracaEntityManagerFactory") 
	private EntityManager manager;
	
	@Override
	public List<PessoaCatraca> selectPessoa() {

		 StringBuilder sB = new StringBuilder();
	      
	      sB.append(" select p from {PessoaCatraca} p ");
	      
          String queryFinal = sB.toString()
	              .replace("{PessoaCatraca}", PessoaCatraca.class.getSimpleName());
	      
          return manager.createQuery(queryFinal, PessoaCatraca.class)
     			 .getResultList();
		
	}
	
	
	@Override
	public PessoaCatraca buscarPessoaCatracaPorMatriculaRh(Long matriculaComUnidade, Long matriculaSemUnidade ) {	
		try {		
		      StringBuilder sB = new StringBuilder();
		      
		      sB.append(" select pessoa from {PessoaCatraca}  pessoa    where pessoa.matricula = :matriculaComUnidade ");
                       
		      String queryFinal = sB.toString().replace("{PessoaCatraca}", PessoaCatraca.class.getSimpleName());

		      PessoaCatraca pessoaCatraca = manager
			 		.createQuery(queryFinal.toString(), PessoaCatraca.class)
			 		.setParameter("matriculaComUnidade", matriculaComUnidade)
			 		.getSingleResult();
		      
		      if (pessoaCatraca == null) {
		    	  pessoaCatraca = buscarPessoaCatracaPorMatriculaSemUnidadeRh(matriculaSemUnidade);
		      }
		      
			return pessoaCatraca;
			
		} catch (NoResultException e) {
			return null;
		}	
	
	}
	
	
	public PessoaCatraca buscarPessoaCatracaPorMatriculaSemUnidadeRh(Long matriculaSemUnidade ) {	
		try {		
		      StringBuilder sB = new StringBuilder();
		      
		      sB.append(" select pessoa from {PessoaCatraca}  pessoa ")      
		        .append("  where pessoa.matricula = :matriculaSemUnidade ");
                       
		      String queryFinal = sB.toString().replace("{PessoaCatraca}", PessoaCatraca.class.getSimpleName());

		      PessoaCatraca pessoaCatraca = manager
			 		.createQuery(queryFinal.toString(), PessoaCatraca.class)
			 		.setParameter("matriculaSemUnidade", matriculaSemUnidade)
			 		.getSingleResult();

			return pessoaCatraca;
			
		} catch (NoResultException e) {
			return null;
		}	
	
	}

	
	
}