package com.gauts.batch;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = BatchApplication.class)
@SpringBatchTest
class CustomerImportJobIntegrationTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void importsAllRowsFromAWellFormedFile() throws Exception {
        JobExecution execution = jobLauncherTestUtils.launchJob();

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customers WHERE customer_id LIKE 'TESTOK-%'", Integer.class);
        assertThat(count).isEqualTo(5);

        for (StepExecution step : execution.getStepExecutions()) {
            assertThat(step.getSkipCount()).isZero();
        }
    }

    @Test
    void skipsBadRowsButCompletesTheJob() throws Exception {
        JobParameters jobParameters = new JobParametersBuilder(jobLauncherTestUtils.getUniqueJobParameters())
                .addString("input.file", "classpath:customers-with-errors.csv")
                .toJobParameters();

        JobExecution execution = jobLauncherTestUtils.launchJob(jobParameters);

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM customers WHERE customer_id LIKE 'TESTERR-%'", Integer.class);
        assertThat(count).isEqualTo(2);

        List<StepExecution> steps = execution.getStepExecutions().stream().toList();
        long totalSkips = steps.stream().mapToLong(StepExecution::getSkipCount).sum();
        assertThat(totalSkips).isEqualTo(4);
    }
}
