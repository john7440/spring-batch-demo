package com.dom.spring_batch_demo;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class SpringBatchDemoApplication {

	public static void main(String[] args) throws Exception {
		ApplicationContext context = SpringApplication.run(SpringBatchDemoApplication.class, args);

		JobLauncher jobLauncher = context.getBean(JobLauncher.class);
		Job job = context.getBean("importStudentJob",Job.class);

		jobLauncher.run(job,new JobParameters());
		System.out.println("Job Completed");
	}

}
