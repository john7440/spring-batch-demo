package com.dom.spring_batch_demo.batch;

import com.dom.spring_batch_demo.model.Student;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;

@Slf4j
public class StudentProcessor implements ItemProcessor<Student,Student> {
    @Override
    public Student process(Student student) throws Exception {

        double note =  student.getNote();

        //validation: si la note est invalide on return null donc enregistrement ignoré
        if (note < 0 || note > 20) {
            log.warn(">>> Étudiant filtré (note invalide) : {}", student);
            return null;
        }

        log.info(">>> Étudiant valide: {}", student);
        return student;
    }
}
