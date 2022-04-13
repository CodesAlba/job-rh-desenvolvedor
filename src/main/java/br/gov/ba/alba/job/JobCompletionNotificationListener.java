package br.gov.ba.alba.job;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.gov.ba.alba.form.AutenticacaoForm;
import br.gov.ba.alba.service.ReadRHService;

@Component
public class JobCompletionNotificationListener extends JobExecutionListenerSupport {

	private static final Logger log = LoggerFactory.getLogger(JobCompletionNotificationListener.class);
	
    @Autowired
    private ReadRHService readRHService;  
	
	
    @Override
    public void beforeJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.STARTED) {      
            readRHService.configurarLeitura(AutenticacaoForm.USUARIO,AutenticacaoForm.SENHA,"/lista-servidores?page=","POST","");       	
            log.info("##### JOB SpringBatch Iniciado ... .!!!");
          // my logic
        } else {
            log.error("Job NOT Started... .!!!");
          // my logic
        }
    }
    

	@Override
	public void afterJob(JobExecution jobExecution) {
		if(jobExecution.getStatus() == BatchStatus.COMPLETED) {
			log.info("##### JOB Finalizado!"); 

		}else if(jobExecution.getStatus() == BatchStatus.FAILED) {
			log.info("##### JOB Falhou!");
			 List<Throwable> listaExceptions = jobExecution.getAllFailureExceptions();
			 for (Throwable throwable : listaExceptions) {
				 if(throwable != null) {
					 log.error(throwable.getMessage());
				 }
			}
			log.error(jobExecution.getExitStatus().getExitCode());			

		}
	}
}
