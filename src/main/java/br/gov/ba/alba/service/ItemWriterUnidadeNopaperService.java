package br.gov.ba.alba.service;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.UnidadeNopaper;

public class ItemWriterUnidadeNopaperService implements ItemWriter< List<UnidadeNopaper>> {
	
	@Autowired
	@Qualifier("entityManagerFactory") 
	private EntityManagerFactory factory;	
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void write(List<? extends  List<UnidadeNopaper>> items) throws Exception {		
		
		UnidadeNopaper unidadeNopaper = new UnidadeNopaper();
		
		JpaItemWriter<UnidadeNopaper> writer = new JpaItemWriter<>(); 		 
		 
		 for(List<UnidadeNopaper> o : items)    {
			 writer.setEntityManagerFactory(factory);
			 writer.setUsePersist(true);
			 writer.afterPropertiesSet();	
			 
			 for (UnidadeNopaper list : o) {
				System.out.println("Unidades ======>"+list.getCodigoUnidade()+" = "+ list.getExternalId()+ " = "+ list.getIdNopaper()+" = "+list.getNomeNopaper());
			}
			 
			 if (!o.isEmpty()) {
				writer.write(o);
			 }
		 }
	}


}
