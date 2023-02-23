package br.gov.ba.alba.service;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.GrupoNopaper;

public class ItemWriterGrupoGetNopaperService implements ItemWriter< List<GrupoNopaper>> {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void write(List<? extends  List<GrupoNopaper>> items) throws Exception {				
	
		JpaItemWriter<GrupoNopaper> writer = new JpaItemWriter<>(); 		 
		 
		 for(List<GrupoNopaper> o : items)    {
			 writer.setEntityManagerFactory(factory);
			 writer.setUsePersist(true);
			 writer.afterPropertiesSet();	
			 
			 for (GrupoNopaper list : o) {
				System.out.println("GRUPO_NOPAPER======>"+list.getCodigoGrupo()+" = "+ list.getExternalId()+ " = "+ list.getIdNopaper()+" = "+list.getNomeNopaper());
			}
			 
			 if (!o.isEmpty()) {
				writer.write(o);
			 }
		 }
	}


}
