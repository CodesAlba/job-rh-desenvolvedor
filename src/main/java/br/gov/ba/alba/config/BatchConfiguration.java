package br.gov.ba.alba.config;


import javax.persistence.EntityManagerFactory;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.gov.ba.alba.listener.InicializacaoFinalizacaoListener;
import br.gov.ba.alba.processor.AlbanetProcessor;
import br.gov.ba.alba.processor.AtualizarServidorRhProcessor;
import br.gov.ba.alba.processor.CatracaProcessor;
import br.gov.ba.alba.processor.FotoProcessor;
import br.gov.ba.alba.processor.GrupoAcessoUsuarioProcessor;
import br.gov.ba.alba.processor.LotacaoProcessor;
import br.gov.ba.alba.processor.PaperlessDepartamentoProcessor;
import br.gov.ba.alba.processor.PaperlessProcessor;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;
import br.gov.ba.alba.service.ReadRHService;


@Configuration 
@EnableBatchProcessing 
@EnableAutoConfiguration 
public class BatchConfiguration {
 
    @Autowired
    JobBuilderFactory jobBuilderFactory;
 
    @Autowired
    StepBuilderFactory stepBuilderFactory;
	

	
	
	@Qualifier("atualizarServidorRhProcessor")
	@Bean
	public AtualizarServidorRhProcessor atualizarServidorRhProcessor(@Qualifier("servidorSincronizacaoRhRepository") ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository) {
		return new AtualizarServidorRhProcessor(); 
	}
	
	@Qualifier("lotacaoProcessor")
	@Bean
	public LotacaoProcessor lotacaoProcessor() {
	    return new LotacaoProcessor(); 
	}
	
	@Qualifier("albanetProcessor")
	@Bean
	public AlbanetProcessor albanetProcessor() {
	    return new AlbanetProcessor(); 
	}
	
	@Qualifier("fotoProcessor")
	@Bean
	public FotoProcessor fotoProcessor() {		
	    return new FotoProcessor(); 
	}
	
	@Qualifier("grupoAcessoUsuarioProcessor")
	@Bean
	public GrupoAcessoUsuarioProcessor grupoAcessoUsuarioProcessor() {		
	    return new GrupoAcessoUsuarioProcessor(); 
	}
	
	@Qualifier("catracaProcessor")
	@Bean
	public CatracaProcessor catracaProcessor() {		
	    return new CatracaProcessor(); 
	}
	
	@Qualifier("paperlessProcessor")
	@Bean
	public PaperlessProcessor paperlessProcessor() {		
	    return new PaperlessProcessor(); 
	}	
	
	
	@Qualifier("paperlessDepartamentoProcessor")
	@Bean
	public PaperlessDepartamentoProcessor paperlessDepartamentoProcessor() {		
	    return new PaperlessDepartamentoProcessor(); 
	}	
	
    
    // tag::jobstep[]
	@Qualifier("sincronizacaoRhJob")
    @Bean
	public Job job1(InicializacaoFinalizacaoListener listener, 
			@Qualifier("servicoRhStep") Step servicoRhStep,
			@Qualifier("lotacaoStep") Step lotacaoStep, 
			@Qualifier("usuarioAlbanetStep") Step usuarioAlbanetStep,
			@Qualifier("fotoUsuarioStep") Step fotoUsuarioStep, 
			@Qualifier("acessoUsuarioStep") Step acessoUsuarioStep,
			@Qualifier("catracaStep") Step catracaStep,
			@Qualifier("paperlessDepartamentoStep") Step paperlessDepartamentoStep,
			@Qualifier("readRHService") ReadRHService readRHService) {	
        return jobBuilderFactory.get("job1")
        	.incrementer(new RunIdIncrementer())
            .listener(listener)
            .start(paperlessDepartamentoStep)
            
//            .start(servicoRhStep)
//            .next(decider(readRHService))
//                  .on("COMPLETED").end()
//                  .on("CONTINUE").to(servicoRhStep)
//            .next(lotacaoStep)
//            .next(usuarioAlbanetStep)
//            .next(fotoUsuarioStep)
//            .next(acessoUsuarioStep)
//            .next(catracaStep)
//            .next(paperlessDepartamentoStep)
//            .next(paperlessStep)
//            .end()
            
            .build();
    }
 
    
    @Bean
    public JobExecutionDecider decider( @Qualifier("readRHService") ReadRHService readRHService) {
      return new JobExecutionDecider() {
        int count = 0;
        
        @Override
        public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {
        	
          readRHService.obterProximaPagina();
        	
          if (++count >= readRHService.getTotalPaginas()) {
            return new FlowExecutionStatus("COMPLETED");
          } else {
            return new FlowExecutionStatus("CONTINUE");
          }
        }
      };
    }

        

    // end::jobstep[]

    
}