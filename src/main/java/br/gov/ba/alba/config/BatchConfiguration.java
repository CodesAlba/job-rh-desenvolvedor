package br.gov.ba.alba.config;

import java.util.List;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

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
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JpaItemWriterBuilder;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DeadlockLoserDataAccessException;

import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.Foto;
import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.Mapper.ServidorSincronizacaoRhMapper;
import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.listener.InicializacaoFinalizacaoListener;
import br.gov.ba.alba.processor.AlbanetProcessor;
import br.gov.ba.alba.processor.AtualizarServidorRhProcessor;
import br.gov.ba.alba.processor.LotacaoProcessor;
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

	
	//==========================STEP 1================================> ServidorSincronizacaoRh
	@Qualifier("servidorItemReader")
	@Bean(destroyMethod = "")
	@StepScope
	public ListItemReader<ServidorDTO> simpleReader(@Qualifier("readRHService") ReadRHService readRHService) {
		List<ServidorDTO> listaServidorDTO = readRHService.readCollection(readRHService.obterPaginaCorrente());
		System.out.println("==PAGINA Itemread ==>"+readRHService.getPagina());	
		return new ListItemReader<>(listaServidorDTO);
	}	
		
	@Qualifier("atualizarServidorRhProcessor")
	@Bean
	public AtualizarServidorRhProcessor atualizarServidorRhProcessor(@Qualifier("servidorSincronizacaoRhRepository") ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository) {
	    return new AtualizarServidorRhProcessor(); 
	}
	
	@Qualifier("servidorSincronizacaoRhItemWriter")
	@Bean
	public ItemWriter<ServidorSincronizacaoRh> writerJpa() {
	      return new JpaItemWriterBuilder<ServidorSincronizacaoRh>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}	
	
	
	
	//========================STEP 2===============================> LOTAÇÃO
	@Qualifier("servidorSincronizacaoRhItemReader")
    @Bean(destroyMethod="")
    @StepScope
    public JdbcCursorItemReader<ServidorSincronizacaoRh> readerCursor( DataSource dataSource) {
		
    	JdbcCursorItemReader<ServidorSincronizacaoRh> cursorItemReader = new JdbcCursorItemReader<ServidorSincronizacaoRh>();
    
    	cursorItemReader.setDataSource(dataSource);
    	cursorItemReader.setRowMapper(new ServidorSincronizacaoRhMapper());
    	cursorItemReader.setSql("SELECT srh_matricula,srh_nome,srh_foto,srh_unidade_id,srh_unidade,srh_lotacao,   \r\n"
	    		+ "  srh_lotacao_id,srh_refeitorio,srh_status												\r\n"
	    		+ "  ,srh_cpf,srh_email,srh_vacinado,srh_indicador_atualizacao,srh_pagina					\r\n"
	    		+ "  FROM [producao].[dbo].[SERVICO_SINCRONIZACAO_RH]										\r\n"
	    		+ "  WHERE srh_indicador_atualizacao in (1,2)     "  );	 
        return cursorItemReader;
    } 
	
	@Qualifier("lotacaoProcessor")
	@Bean
	public LotacaoProcessor lotacaoProcessor() {
	    return new LotacaoProcessor(); 
	}
	
	@Qualifier("lotacaoItemWriter")
	@Bean
	public ItemWriter<Lotacao> writerJpaLotacao() {
	      return new JpaItemWriterBuilder<Lotacao>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}
	
	
	//===========================STEP 3=============================> ALBANET	
	@Qualifier("albanetProcessor")
	@Bean
	public AlbanetProcessor albanetProcessor() {
	    return new AlbanetProcessor(); 
	}
	
	@Qualifier("usuarioItemWriter")
	@Bean
	public ItemWriter<UsuarioAlbanet> writerJpaUsuario() {
	      return new JpaItemWriterBuilder<UsuarioAlbanet>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}
	
	@Qualifier("fotoItemWriter")
	@Bean
	public ItemWriter<Foto> writerJpaFoto() {
	      return new JpaItemWriterBuilder<Foto>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}
	
	@Qualifier("acessoGrupoUsuarioItemWriter")
	@Bean
	public ItemWriter<Usuario> writerJpaAcessoGrupoUsuario() {
	      return new JpaItemWriterBuilder<Usuario>()
	              .entityManagerFactory(entityManagerFactory)
	              .build();
	}
	

    
    // tag::jobstep[]
	@Qualifier("sincronizacaoRhJob")
    @Bean
    public Job job1(InicializacaoFinalizacaoListener listener,
    		        @Qualifier("servidorRhStep") Step servidorRhStep,
    		        @Qualifier("lotacaoStep")    Step lotacaoStep,
    		        @Qualifier("readRHService")  ReadRHService readRHService  ) {
		
        return jobBuilderFactory.get("job1")
        	.incrementer(new RunIdIncrementer())
            .listener(listener)
            .start(servidorRhStep)
            .next(decider(readRHService))
                  .on("COMPLETED").end()
                  .on("CONTINUE").to(servidorRhStep)
            .next(lotacaoStep)
            .end()
            .build();
    }
    
    
    @Qualifier("servidorRhStep")
    @Bean
    public Step step1(@Qualifier("servidorItemReader")                 ItemReader<? extends ServidorDTO>   reader,
    		          @Qualifier("atualizarServidorRhProcessor")       ItemProcessor<ServidorDTO, ServidorSincronizacaoRh> atualizarServidorRhProcessor,
    		          @Qualifier("servidorSincronizacaoRhItemWriter")  ItemWriter<ServidorSincronizacaoRh> writer ) {
    	
            return stepBuilderFactory
            	.get("step1")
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

    
    @Qualifier("lotacaoStep")
    @Bean
    public Step step2(@Qualifier("servidorSincronizacaoRhItemReader")  ItemReader<? extends ServidorSincronizacaoRh>   servidorSincronizacaoRhItemReader,
    		          @Qualifier("lotacaoProcessor")                   ItemProcessor<ServidorSincronizacaoRh, Lotacao> lotacaoProcessor,
    		          @Qualifier("lotacaoItemWriter")                  ItemWriter<Lotacao> writer ) {
    	
            return stepBuilderFactory
            	.get("step2")
                .<ServidorSincronizacaoRh, Lotacao>chunk(1)
                .reader(servidorSincronizacaoRhItemReader)
                .processor(lotacaoProcessor())
                .writer(writer)
				.faultTolerant()
				.retryLimit(3)
				.retry(DeadlockLoserDataAccessException.class)
				.skipLimit(1000)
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