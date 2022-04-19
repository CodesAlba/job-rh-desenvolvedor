package br.gov.ba.alba.config;

import java.util.List;

import javax.persistence.EntityManagerFactory;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DeadlockLoserDataAccessException;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.listener.InicializacaoFinalizacaoListener;
import br.gov.ba.alba.processor.AtualizarServidorRhProcessor;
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
    
	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;
	
	@Autowired
	EntityManagerFactory entityManagerFactory;

	
	
	
	@Bean(destroyMethod = "")
	@StepScope
	public ListItemReader<ServidorDTO> simpleReader(@Qualifier("readRHService") ReadRHService readRHService) {

		List<ServidorDTO> listaServidorDTO = readRHService.readCollection(readRHService.obterPaginaCorrente());
		System.out.println("==PAGINA Itemread ==>"+readRHService.getPagina());	
		return new ListItemReader<>(listaServidorDTO);
	}	
	
	
	@Bean
	public AtualizarServidorRhProcessor atualizarServidorRhProcessor(@Qualifier("servidorSincronizacaoRhRepository") ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository) {
	    return new AtualizarServidorRhProcessor(); 
	}
	
	
	@Bean
	public ItemWriter<ServidorSincronizacaoRh> writerJpa() {
	      return new JpaItemWriterBuilder<ServidorSincronizacaoRh>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}	  

    
    // tag::jobstep[]
    @Bean
    public Job job1(InicializacaoFinalizacaoListener listener,
    		        @Qualifier("s1") Step s1,
    		        @Qualifier("readRHService") ReadRHService readRHService  ) {
        return jobBuilderFactory.get("job1")
        	.incrementer(new RunIdIncrementer())
            .listener(listener)
            .start(s1)
            .next(decider(readRHService))
                     .on("COMPLETED").end()
                     .on("CONTINUE").to(s1)
            .end()
            .build();
    }
    
    
    @Bean(name = "s1")
    public Step stepTeste(ItemReader<? extends ServidorDTO> reader , ItemWriter<ServidorSincronizacaoRh> writer ) throws Exception {
            return stepBuilderFactory
            	.get("stepTeste")
                .<ServidorDTO, ServidorSincronizacaoRh>chunk(10)
                .reader(reader)
                .processor(atualizarServidorRhProcessor(servidorSincronizacaoRhRepository))
                .writer(writer)
				.faultTolerant()
				.retryLimit(3)
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(100)
				.skip(Exception.class)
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