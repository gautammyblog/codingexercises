package com.gauts.batch.config;

import com.gauts.batch.listener.CustomerJobExecutionListener;
import com.gauts.batch.listener.CustomerSkipListener;
import com.gauts.batch.model.Customer;
import com.gauts.batch.processor.NormalizingItemProcessor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileParseException;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.batch.item.support.SynchronizedItemStreamReader;
import org.springframework.batch.item.validator.BeanValidatingItemProcessor;
import org.springframework.batch.item.validator.ValidationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.task.TaskExecutor;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.List;

@Configuration
public class CustomerImportJobConfig {

    private static final String[] FIELD_NAMES = {
            "customer_id", "first_name", "last_name", "email", "gender", "date_of_birth",
            "phone_number", "address_line", "city", "state", "zip_code", "country",
            "company", "job_title", "salary"
    };

    private final ResourceLoader resourceLoader;

    public CustomerImportJobConfig(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Bean
    @org.springframework.batch.core.configuration.annotation.StepScope
    public FlatFileItemReader<Customer> customerFlatFileItemReader(
            @Value("#{jobParameters['input.file'] ?: '${batch.input-file}'}") String inputFile) {
        return new FlatFileItemReaderBuilder<Customer>()
                .name("customerFlatFileItemReader")
                .resource(resourceLoader.getResource(inputFile))
                .linesToSkip(1)
                .delimited()
                .delimiter(",")
                .names(FIELD_NAMES)
                .fieldSetMapper(new CustomerFieldSetMapper())
                .strict(true)
                .build();
    }

    @Bean
    public SynchronizedItemStreamReader<Customer> customerItemReader(
            FlatFileItemReader<Customer> customerFlatFileItemReader) {
        SynchronizedItemStreamReader<Customer> reader = new SynchronizedItemStreamReader<>();
        reader.setDelegate(customerFlatFileItemReader);
        return reader;
    }

    @Bean
    public ItemProcessor<Customer, Customer> customerItemProcessor() throws Exception {
        BeanValidatingItemProcessor<Customer> validatingItemProcessor = new BeanValidatingItemProcessor<>();
        // Not container-managed (constructed inline), so its InitializingBean
        // callback must be invoked by hand to set up the jakarta validator.
        validatingItemProcessor.afterPropertiesSet();

        CompositeItemProcessor<Customer, Customer> composite = new CompositeItemProcessor<>();
        composite.setDelegates(List.of(new NormalizingItemProcessor(), validatingItemProcessor));
        return composite;
    }

    @Bean
    public JdbcBatchItemWriter<Customer> customerItemWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Customer>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO customers (customer_id, first_name, last_name, email, gender,
                            date_of_birth, phone_number, address_line, city, state, zip_code,
                            country, company, job_title, salary)
                        VALUES (:customerId, :firstName, :lastName, :email, :gender,
                            :dateOfBirth, :phoneNumber, :addressLine, :city, :state, :zipCode,
                            :country, :company, :jobTitle, :salary)
                        """)
                .beanMapped()
                .assertUpdates(true)
                .build();
    }

    @Bean
    public Step customerImportStep(JobRepository jobRepository,
                                    PlatformTransactionManager transactionManager,
                                    SynchronizedItemStreamReader<Customer> customerItemReader,
                                    ItemProcessor<Customer, Customer> customerItemProcessor,
                                    JdbcBatchItemWriter<Customer> customerItemWriter,
                                    TaskExecutor batchTaskExecutor,
                                    CustomerSkipListener customerSkipListener,
                                    @Value("${batch.chunk-size:1000}") int chunkSize,
                                    @Value("${batch.skip-limit:100}") int skipLimit) {
        return new StepBuilder("customerImportStep", jobRepository)
                .<Customer, Customer>chunk(chunkSize, transactionManager)
                .reader(customerItemReader)
                .processor(customerItemProcessor)
                .writer(customerItemWriter)
                .faultTolerant()
                .skip(FlatFileParseException.class)
                .skip(ValidationException.class)
                .skipLimit(skipLimit)
                .retry(TransientDataAccessException.class)
                .retryLimit(3)
                .listener(customerSkipListener)
                .taskExecutor(batchTaskExecutor)
                .build();
    }

    @Bean
    public Job customerImportJob(JobRepository jobRepository,
                                  Step customerImportStep,
                                  CustomerJobExecutionListener customerJobExecutionListener) {
        return new JobBuilder("customerImportJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(customerJobExecutionListener)
                .start(customerImportStep)
                .build();
    }

    @Bean
    public CustomerSkipListener customerSkipListener() {
        return new CustomerSkipListener();
    }

    @Bean
    public CustomerJobExecutionListener customerJobExecutionListener() {
        return new CustomerJobExecutionListener();
    }
}
