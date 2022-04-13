package br.gov.ba.alba.config;

import java.util.List;

import javax.persistence.EntityManager;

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
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DeadlockLoserDataAccessException;

import br.gov.ba.alba.dto.ServidorDTO;
import br.gov.ba.alba.job.JobCompletionNotificationListener;
import br.gov.ba.alba.model.ServidorSincronizacaoRh;
import br.gov.ba.alba.processor.AtualizarServidorRhProcessor;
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
	EntityManager entityManagerFactory;  	
	

	@Bean(destroyMethod = "")
	@StepScope
	public ListItemReader<ServidorDTO> simpleReader(@Qualifier("readRHService") ReadRHService readRHService) {

		List<ServidorDTO> listaServidorDTO = readRHService.readCollection(readRHService.obterPaginaCorrente());
		
		System.out.println("==PAGINA Itemread ==>"+readRHService.getPagina());	

		return new ListItemReader<>(listaServidorDTO);
	}
   
//    
//	@Bean
//    public IncluirServidorRhProcessor incluirServidorRhProcessor() {
//        	return new IncluirServidorRhProcessor(); 
//    }
	
//    @Bean
//    public JdbcBatchItemWriter<ServidorSincronizacaoRh>  writerInsert(DataSource dataSource) {
//    	
//    	System.out.println("====writerInsert====");
//    	
//        return new JdbcBatchItemWriterBuilder<ServidorSincronizacaoRh>()
//            .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
//    		.sql( " INSERT INTO SERVICO_SINCRONIZACAO_RH                          					 \r\n "
//	            	+ "    (srh_matricula,srh_nome,                                              \r\n "
//	           		+ "     srh_foto,srh_unidade_id,                                             \r\n "
//	           		+ "     srh_unidade,srh_lotacao,srh_lotacao_id,                              \r\n "
//	           		+ "     srh_refeitorio,srh_status,srh_cpf,                                   \r\n " 
//	           		+ "     srh_email,srh_vacinado,                                              \r\n " 
//	           		+ "     srh_data_ultima_atualizacao)                                         \r\n " 
//	           		+ "  VALUES (:codigo, :nome, :foto, :unidade_id, :unidade, :lotacao,         \r\n " 
//	           		+ "          :lotacao_id, :refeitorio, :status, :cpf, :email, :vacinado,     \r\n " 
//	           		+ "          :dataUltimaAtualizacao)               " )
//            .dataSource(dataSource)
//            .build();
//    } 
//    
//	
//    @Bean
//    public JdbcBatchItemWriter<ServidorSincronizacaoRh>  writerUpdate(DataSource dataSource) {
//    	
//    	System.out.println("====writerUpdate====");
//    	
//        return new JdbcBatchItemWriterBuilder<ServidorSincronizacaoRh>()
//            .itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
//            .sql(  "  UPDATE [dbo].[SERVICO_SINCRONIZACAO_RH]		\r\n"
//         		+ "   SET srh_nome = :nome,							\r\n"
//         		+ "       srh_foto = :foto,							\r\n"
//         		+ "       srh_unidade_id = :unidade_id, 			\r\n"
//         		+ "       srh_unidade = :unidade, 					\r\n"
//         		+ "       srh_lotacao = :lotacao,					\r\n"
//         		+ "       srh_lotacao_id = :lotacao_id,				\r\n"
//         		+ "       srh_refeitorio = :refeitorio,				\r\n"
//         		+ "       srh_status = :status,						\r\n"
//         		+ "       srh_cpf = :cpf,							\r\n"
//         		+ "       srh_email = :email,						\r\n"
//         		+ "       srh_vacinado = :vacinado,					\r\n"
//         		+ "       srh_data_ultima_atualizacao = :dataUltimaAtualizacao		\r\n"
//         		+ " WHERE srh_matricula = :codigo" )
//            .dataSource(dataSource)
//            .build();
//    } 
	
    
//  @Bean
//  public ClassifierCompositeItemWriter classifierCompositeItemWriter() throws Exception {
//  	
//      ClassifierCompositeItemWriter compositeItemWriter = new ClassifierCompositeItemWriter();        
//      compositeItemWriter.setClassifier(new UpdateOrInsertClassifier(writerInsert(null), writerUpdate(null)));  
//      
//      return compositeItemWriter;
//  }
  
	
	
    
	
  @Bean
  public AtualizarServidorRhProcessor atualizarServidorRhProcessor() {
        	return new AtualizarServidorRhProcessor(); 
  }

  
  @Bean 
  public ItemWriter<ServidorSincronizacaoRh> writerJpa() { 
      JpaItemWriter<ServidorSincronizacaoRh> writer = new JpaItemWriter<ServidorSincronizacaoRh>(); 
      writer.setEntityManagerFactory(entityManagerFactory.getEntityManagerFactory());

      return writer;  
  }

  

  
//  @Bean
//  public HibernateItemWriter<ServidorSincronizacaoRh>  itemWriter(DataSource dataSource) {
//	  
//	  ServidorSincronizacaoRh servidorRh = new ServidorSincronizacaoRh();
//	  
//	   Assert.state(hibernateTemplate.getSessionFactory() != null,
//	            "SessionFactory must be provided");
//	   
//	   HibernateItemWriter<ServidorSincronizacaoRh> itemWriter = new HibernateItemWriterBuilder<ServidorSincronizacaoRh>()
//			      .sessionFactory(hibernateTemplate.getSessionFactory())
//			      .build();
//	   
//	   itemWriter.afterPropertiesSet();
//	   
//	   itemWriter.write(Collections.singletonList(servidorRh));
//	   
//	   return itemWriter;
//
//  } 
    
    
    
    // tag::jobstep[]
    @Bean
    public Job job1(JobCompletionNotificationListener listener, @Qualifier("s1") Step s1, @Qualifier("readRHService") ReadRHService readRHService) {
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
                .<ServidorDTO, ServidorSincronizacaoRh>chunk(100)
                .reader(reader)
                .processor(atualizarServidorRhProcessor())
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