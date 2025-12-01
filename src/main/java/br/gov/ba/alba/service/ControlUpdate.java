package br.gov.ba.alba.service;

import org.springframework.batch.core.launch.JobExecutionNotRunningException;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;

public interface ControlUpdate {

	public void desmarcarIndicadorDeAtualizacao();

	public boolean verificarJobExecution(Long jobExecutionId);

	public void stopJobExecution(final Long jobExecutionId)
			throws NoSuchJobExecutionException, JobExecutionNotRunningException;

	public boolean verificarSeExistemIndicadoresMarcadosParaAtualizacao();

}
