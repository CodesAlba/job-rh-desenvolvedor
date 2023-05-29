package br.gov.ba.alba.repository.emailtemporaria;

import java.time.Duration;
import java.time.LocalDate;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;



public class EmailTemporariaRepositoryImpl implements EmailTemporariaRepositoryQueries {
	
	@PersistenceContext
	@Autowired
	private EntityManager manager;

	
	
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void criarTabelaTemporariaEmail() {

		StringBuilder select = new StringBuilder();
		
		select.append(" CREATE TABLE [producao].[dbo].[TMP_EMAIL_EXCLUIDO] " );
		select.append(" (tmp_codigo INT PRIMARY KEY , tmp_nome VARCHAR(255), tmp_email VARCHAR(150) ) " );		
		int query = manager.createNativeQuery(select.toString()).executeUpdate();
	}
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public void deletarLinhasTabelaEmail() {
		
		LocalDate dataNow = LocalDate.now();
		
		StringBuilder select = new StringBuilder();		
		select.append(" select max(tmp_data_atualizacao) from [producao].[dbo].[TMP_EMAIL_EXCLUIDO] " );		
		java.sql.Timestamp ultimaDataAtualizacao = (java.sql.Timestamp) manager.createNativeQuery(select.toString()).getSingleResult();
		
		if (ultimaDataAtualizacao != null) {
			LocalDate ultimaDataAtualizacaoLocalDate = ultimaDataAtualizacao.toLocalDateTime().toLocalDate();
		
			Duration duracao = Duration.between(ultimaDataAtualizacaoLocalDate.atStartOfDay(), dataNow.atStartOfDay() );
			Long dias = duracao.toDays(); 
			
			if (dias > 0) {
				String delete = " delete from [producao].[dbo].[TMP_EMAIL_EXCLUIDO] ";		
				int deleteOk = manager.createNativeQuery(delete).executeUpdate();			
			}
		}
	}
	
	
	@Override
	@Transactional(transactionManager = "transactionManager")
	public Boolean verificarSeJaEnviouEmail(UsuarioAlbanet usuarioAlbanet) {
		
		Boolean enviouEmail = false;
		
		StringBuilder select = new StringBuilder();		
		select.append(" select count(*) from  [producao].[dbo].[TMP_EMAIL_EXCLUIDO]  where tmp_codigo = " + usuarioAlbanet.getCodigo() );		
		Object total =  manager.createNativeQuery(select.toString()).getSingleResult();
		
		Long totalLong = Long.valueOf((Integer) total);		
		if (totalLong > 0L) {
			enviouEmail = true;		
		}			
		return enviouEmail;
	}
	
	

}



