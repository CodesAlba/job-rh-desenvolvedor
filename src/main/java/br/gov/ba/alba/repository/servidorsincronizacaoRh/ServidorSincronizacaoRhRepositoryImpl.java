package br.gov.ba.alba.repository.servidorsincronizacaoRh;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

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
			sql.append("select servidor from ServidorSincronizacaoRh servidor where servidor.indicadorAtualizacao = 1");
			List<ServidorSincronizacaoRh> listaServidores = manager
					.createQuery(sql.toString(), ServidorSincronizacaoRh.class)
					.getResultList();
			return listaServidores;
		} catch (NoResultException e) {
			return null;
		}
	}

	@Override
	public List<ServidorSincronizacaoRh> buscarServidoresMarcadosParaAtualizacaoPaginado(int limit) {
		try {
			StringBuilder sql = new StringBuilder();
			sql.append("select servidor from ServidorSincronizacaoRh servidor where servidor.indicadorAtualizacao = 1");
			List<ServidorSincronizacaoRh> listaServidores = manager
					.createQuery(sql.toString(), ServidorSincronizacaoRh.class)
					.setMaxResults(limit)
					.getResultList();
			return listaServidores;
		} catch (NoResultException e) {
			return null;
		}
	}

	@Override
	public String buscarJobIdExecution() {
		StringBuilder select = new StringBuilder();
		select.append(" SELECT MAX(JOB_EXECUTION_ID) FROM [producao].[dbo].[BATCH_JOB_EXECUTION]   ");
		Query query = manager.createNativeQuery(select.toString());
		Object jobId = query.unwrap(org.hibernate.query.NativeQuery.class).getSingleResult();
		return jobId.toString();
	}

	@Override
	public String buscarStatusUltimoJobIdExecution(Long jobId) {
		try {
			StringBuilder select = new StringBuilder();
			select.append(" SELECT  JOB_EXECUTION_ID FROM [producao].[dbo].[BATCH_JOB_EXECUTION]  \t\r\n");
			select.append("  where END_TIME is null                \r\n");
			select.append("    and EXIT_CODE = 'UNKNOWN'           \r\n");
			select.append("    and STATUS = 'STARTED'              \r\n");
			select.append("    and JOB_EXECUTION_ID = ' " + jobId + "'");
			Query query = manager.createNativeQuery(select.toString());
			Object jobIdExecutado = query.unwrap(org.hibernate.query.NativeQuery.class).getSingleResult();
			return jobIdExecutado.toString();
		} catch (NoResultException e) {
			return null;
		}
	}

	@Override
	public boolean existeJobEmExecucao(Long jobExecutionIdAtual) {
		try {
			StringBuilder select = new StringBuilder();
			select.append(" SELECT COUNT(*) FROM [producao].[dbo].[BATCH_JOB_EXECUTION] \n");
			select.append(" WHERE END_TIME IS NULL \n");
			select.append(" AND EXIT_CODE = 'UNKNOWN' \n");
			select.append(" AND STATUS = 'STARTED' \n");
			select.append(" AND JOB_EXECUTION_ID != " + jobExecutionIdAtual + " \n");
			select.append(" AND START_TIME >= DATEADD(HOUR, -24, GETDATE()) \n");
			Query query = manager.createNativeQuery(select.toString());
			Object count = query.unwrap(org.hibernate.query.NativeQuery.class).getSingleResult();
			return Integer.parseInt(count.toString()) > 0;
		} catch (NoResultException e) {
			return false;
		}
	}
}
