package br.gov.ba.alba.listener;

import java.util.List;

import javax.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.listener.JobExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import br.gov.ba.alba.form.AutenticacaoForm;
import br.gov.ba.alba.repository.EmailTemporariaRepository;
import br.gov.ba.alba.service.ControleSincronizacaoRhService;
import br.gov.ba.alba.service.NopaperRestService;
import br.gov.ba.alba.service.ReadRHService;

@Component
public class InicializacaoFinalizacaoListener extends JobExecutionListenerSupport {

	private static final Logger log = LoggerFactory.getLogger(InicializacaoFinalizacaoListener.class);
	
    @Autowired	
	@Qualifier("entityManagerFactory")
	private EntityManager manager;
    
	@Autowired
	JobOperator jobOperator;
    
    @Autowired
    private ReadRHService readRHService;  
    
    @Autowired
    private ControleSincronizacaoRhService controleSincronizacaoRhService;
    
    @Autowired
    private NopaperRestService writeUsuarioNopaperService;  
    
    @Autowired
    private EmailTemporariaRepository emailTemporariaRepository;
    

	
	
    @Override
    public void beforeJob(JobExecution jobExecution) {    	
        if (jobExecution.getStatus() == BatchStatus.STARTED) {         	
			emailTemporariaRepository.deletarLinhasTabelaEmail();			
            readRHService.configurarLeitura(AutenticacaoForm.USUARIO, AutenticacaoForm.SENHA, "/lista-servidores?page=", "/lista-lotacoes","POST",""); 
            log.info("##### BeforeJob ##### ------- JOB SpringBatch Iniciado --------!!!");
        } else {
            log.info("##### BeforeJob ##### ------- JOB SpringBatch NÂO Iniciado --------!!!");
        }
    }
    

	@Override
	public void afterJob(JobExecution jobExecution) {
		if(jobExecution.getStatus() == BatchStatus.COMPLETED ) {			
			if (!readRHService.isRetornoParadaDoJob()) {
				controleSincronizacaoRhService.desmarcarIndicadorDeAtualizacao();
				readRHService.zerarContadorPaginas();
			}
            log.info("##### AfterJob ##### ------- JOB SpringBatch Finalizado --------!!!");            
		} else if (jobExecution.getStatus() == BatchStatus.FAILED) {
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
