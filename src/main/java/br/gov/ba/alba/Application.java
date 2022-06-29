package br.gov.ba.alba;

import java.text.SimpleDateFormat;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.SimpleJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;





@SpringBootApplication
@EnableScheduling
@EnableRetry
public class Application {
	
  private static ApplicationContext APPLICATION_CONTEXT;
	
  @Autowired
  public JobRepository jobRepository;
  


  public static void main(String[] args) throws Exception {
		APPLICATION_CONTEXT = SpringApplication.run(Application.class, args);
  }
  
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

//    @Bean
//    public TaskExecutor taskExecutor() {
//
//        SimpleAsyncTaskExecutor taskExecutor = new SimpleAsyncTaskExecutor();
//        taskExecutor.setDaemon(true);
//        taskExecutor.setThreadPriority(Thread.MIN_PRIORITY);
//       
//        return taskExecutor;
//    }


    
}
