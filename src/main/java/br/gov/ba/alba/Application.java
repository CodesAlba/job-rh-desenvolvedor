package br.gov.ba.alba;


import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import br.gov.ba.alba.service.ReadRHService;


@SpringBootApplication
@EnableScheduling
public class Application {

	@Autowired
	JobLauncher jobLauncher;

	@Autowired
	Job job;
	
	@Autowired
	ReadRHService readRHService;
	


	public static void main(String[] args) throws Exception {
		SpringApplication.run(Application.class, args);
	}

//	@Scheduled(cron = "0 0/60 * * * *")
	public void perform() throws Exception {
	    int count = readRHService.zerarContadorPaginas();
		JobParameters jobParameters = new JobParametersBuilder()
				.addString("JobID", String.valueOf(System.currentTimeMillis())).toJobParameters();
		jobLauncher.run(job, jobParameters);
	}

	

}
