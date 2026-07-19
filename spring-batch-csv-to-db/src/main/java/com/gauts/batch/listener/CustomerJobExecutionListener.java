package com.gauts.batch.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.StepExecution;

import java.time.Duration;

public class CustomerJobExecutionListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(CustomerJobExecutionListener.class);

    @Override
    public void beforeJob(JobExecution jobExecution) {
        log.info("Starting job [{}] with parameters {}",
                jobExecution.getJobInstance().getJobName(), jobExecution.getJobParameters());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Duration duration = Duration.between(jobExecution.getStartTime(), jobExecution.getEndTime());
        long read = 0;
        long written = 0;
        long skipped = 0;
        for (StepExecution step : jobExecution.getStepExecutions()) {
            read += step.getReadCount();
            written += step.getWriteCount();
            skipped += step.getSkipCount();
        }
        log.info("Job [{}] finished with status {} in {} ms - read={}, written={}, skipped={}",
                jobExecution.getJobInstance().getJobName(), jobExecution.getStatus(),
                duration.toMillis(), read, written, skipped);
    }
}
