package com.dom.spring_batch_demo.batch;

import com.dom.spring_batch_demo.model.Student;
import org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    @Bean
    public FlatFileItemReader<Student> reader(){
        FlatFileItemReader<Student> reader = new FlatFileItemReader<>();

        //cherche notre fichier csv dans ressources
        reader.setResource(new ClassPathResource("students.csv"));

        //ignore l'en tete
        reader.setLinesToSkip(1);

        //configure comment mapper chaque ligne Csv vers un objet Student
        DefaultLineMapper<Student> lineMapper = new DefaultLineMapper<>();

        //1.decoupe la ligne par virgule et nomme les colonnes
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        tokenizer.setNames("name", "email", "note");

        //2.mappe les colonnes vers les champs de students
        BeanWrapperFieldSetMapper<Student> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(Student.class);

        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        reader.setLineMapper(lineMapper);
        return reader;
    }

    @Bean
    public StudentProcessor processor(){
        return new StudentProcessor();
    }

    @Bean
    public JdbcBatchItemWriter<Student> writer(DataSource dataSource){
        JdbcBatchItemWriter<Student> writer = new JdbcBatchItemWriter<>();

        writer.setDataSource(dataSource);

        //requete d'insertion
        writer.setSql("INSERT INTO students (name, email, note) VALUES (:name, :email, :note)");

        //mapping auto des propriétés de student vers les params Sql
        writer.setItemSqlParameterSourceProvider(
                new BeanPropertyItemSqlParameterSourceProvider<>()
        );
        return writer;
    }
}
