package br.gov.ba.alba;

import java.text.SimpleDateFormat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import br.gov.ba.alba.config.BatchConfiguration;





@SpringBootApplication
//@ComponentScan(basePackageClasses = {ReadRHService.class, BatchConfiguration.class, JobCompletionNotificationListener.class})
@EnableScheduling
//@EnableBatchProcessing
public class Application {
	
	private static ApplicationContext APPLICATION_CONTEXT;

//	@Autowired
//	 JobLauncher jobLauncher;
	      
//	 @Autowired
//	 Job job;	
	 
    public static void main(String args[]) { 
        SpringApplication.run(BatchConfiguration.class, args); 
    }

//    public static void main(String[] args) throws Exception {
//		APPLICATION_CONTEXT = SpringApplication.run(Application.class, args);
//    }
    
//    @Scheduled(cron = "0 0/30 * * * *")
//    public void perform() throws Exception
//    {
//        JobParameters params = new JobParametersBuilder()
//                .addString("JobID", String.valueOf(System.currentTimeMillis()))
//                .toJobParameters();
//        jobLauncher.run(job, params);
//    }    
    
//    @Bean
//    public JobLauncher jobLauncher(final JobRepository jobRepository, final TaskExecutor taskExecutor) {
//
//        final SimpleJobLauncher jobLauncher = new SimpleJobLauncher();
//        jobLauncher.setJobRepository(jobRepository);
//        jobLauncher.setTaskExecutor(taskExecutor);
//        
//        return jobLauncher;
//    }
    
    
    
	public static <T> T getBean(Class<T> requiredType) {
		return APPLICATION_CONTEXT.getBean(requiredType);
	}
	
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }    
    
    @Bean
    public SimpleDateFormat getDateFormat() {
    	return new SimpleDateFormat();
    } 
	


    @Bean
    public TaskExecutor taskExecutor() {

        SimpleAsyncTaskExecutor taskExecutor = new SimpleAsyncTaskExecutor();
        taskExecutor.setDaemon(true);
        taskExecutor.setThreadPriority(Thread.MIN_PRIORITY);
       
        return taskExecutor;
    }


    
}
