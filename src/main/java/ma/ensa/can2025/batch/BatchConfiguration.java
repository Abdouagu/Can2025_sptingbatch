package ma.ensa.can2025.batch;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import ma.ensa.can2025.entity.Spectator;
import ma.ensa.can2025.model.SpectatorEntry;
import ma.ensa.can2025.repository.SpectatorRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.json.JacksonJsonObjectReader;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.batch.item.json.builder.JsonItemReaderBuilder;
import org.springframework.batch.item.xml.StaxEventItemReader;
import org.springframework.batch.item.xml.builder.StaxEventItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfiguration {

    @Autowired
    private SpectatorRepository spectatorRepository;

    // JSON Reader
    @Bean
    public JsonItemReader<SpectatorEntry> jsonItemReader() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        JacksonJsonObjectReader<SpectatorEntry> jsonObjectReader =
                new JacksonJsonObjectReader<>(SpectatorEntry.class);
        jsonObjectReader.setMapper(objectMapper);

        return new JsonItemReaderBuilder<SpectatorEntry>()
                .jsonObjectReader(jsonObjectReader)
                .resource(new ClassPathResource("data/spectators.json"))
                .name("jsonItemReader")
                .build();
    }


    @Bean
    public StaxEventItemReader<SpectatorEntry> xmlItemReader() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();

        marshaller.setClassesToBeBound(
                SpectatorEntry.class,
                SpectatorEntry.SeatLocation.class
        );
        marshaller.setClassesToBeBound(SpectatorEntry.class, SpectatorEntry.SeatLocation.class);
        marshaller.setPackagesToScan("ma.ensa.can2025.model");

        return new StaxEventItemReaderBuilder<SpectatorEntry>()
                .name("xmlItemReader")
                .resource(new ClassPathResource("data/spectators.xml"))
                .addFragmentRootElements("spectatorEntry")
                .unmarshaller(marshaller)
                .build();
    }

    // Writer
    @Bean
    public RepositoryItemWriter<Spectator> spectatorWriter() {
        RepositoryItemWriter<Spectator> writer = new RepositoryItemWriter<>();
        writer.setRepository(spectatorRepository);
        writer.setMethodName("save");
        return writer;
    }

    // Step JSON
    @Bean
    public Step importJsonStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               JsonItemReader<SpectatorEntry> jsonItemReader,
                               ItemProcessor<SpectatorEntry, Spectator> processor,
                               ItemWriter<Spectator> spectatorWriter) {
        return new StepBuilder("importJsonStep", jobRepository)
                .<SpectatorEntry, Spectator>chunk(10, transactionManager)
                .reader(jsonItemReader)
                .processor(processor)
                .writer(spectatorWriter)
                .build();
    }

    // Step XML
    @Bean
    public Step importXmlStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager,
                              StaxEventItemReader<SpectatorEntry> xmlItemReader,
                              ItemProcessor<SpectatorEntry, Spectator> processor,
                              ItemWriter<Spectator> spectatorWriter) {
        return new StepBuilder("importXmlStep", jobRepository)
                .<SpectatorEntry, Spectator>chunk(10, transactionManager)
                .reader(xmlItemReader)
                .processor(processor)
                .writer(spectatorWriter)
                .build();
    }

    // Statistics Step
    @Bean
    public Step statisticsStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               StatisticsTasklet statisticsTasklet) {
        return new StepBuilder("statisticsStep", jobRepository)
                .tasklet(statisticsTasklet, transactionManager)
                .build();
    }

    // Job
    @Bean
    public Job importSpectatorJob(JobRepository jobRepository,
                                  Step importJsonStep,
                                  Step importXmlStep,
                                  Step statisticsStep) {
        return new JobBuilder("importSpectatorJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(importJsonStep)
                .next(importXmlStep)
                .next(statisticsStep)
                .build();
    }
}