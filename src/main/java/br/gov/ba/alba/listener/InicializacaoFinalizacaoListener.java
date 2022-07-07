package br.gov.ba.alba.listener;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import br.gov.ba.alba.form.AutenticacaoForm;
import br.gov.ba.alba.service.FinalizacaoSincronizacaoRhService;
import br.gov.ba.alba.service.ReadRHService;

@Component
public class InicializacaoFinalizacaoListener extends JobExecutionListenerSupport {

	private static final Logger log = LoggerFactory.getLogger(InicializacaoFinalizacaoListener.class);
	
    @Autowired
    private ReadRHService readRHService;  
    
    @Autowired
    private FinalizacaoSincronizacaoRhService finalizacaoSincronizacaoRhService;
	
	
    @Override
    public void beforeJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() == BatchStatus.STARTED) {      
            readRHService.configurarLeitura(AutenticacaoForm.USUARIO,AutenticacaoForm.SENHA,"/lista-servidores?page=","/lista-lotacoes","POST","");     
            int count = readRHService.zerarContadorPaginas();
            log.info("##### BeforeJob ##### ------- JOB SpringBatch Iniciado --------!!!");
        } else {
            log.error("##### JOB NOT Started... .!!!");
        }
    }
    

	@Override
	public void afterJob(JobExecution jobExecution) {
		if(jobExecution.getStatus() == BatchStatus.COMPLETED) {			
			finalizacaoSincronizacaoRhService.desmarcarIndicadorDeAtualizacao();
		    int count = readRHService.zerarContadorPaginas();
            log.info("##### AfterJob ##### ------- JOB SpringBatch Finalizado --------!!!");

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
