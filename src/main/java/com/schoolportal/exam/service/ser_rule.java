
package com.schoolportal.exam.service;


import com.schoolportal.exam.Exam.Exam;
import com.schoolportal.exam.dto.ExamRequest;
import com.schoolportal.exam.repository.ExamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ser_rule {

    private final ExamRepository examRepository;

    public ser_rule(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    public Exam createExam(ExamRequest request) {

        Exam exam = new Exam();

        exam.setStudentId(request.getStudentId());
        exam.setStudentName(request.getStudentName());
        exam.setStandard(request.getStandard());
        exam.setExamName(request.getExamName());
        exam.setYear(request.getYear());
        exam.setSubjects(request.getSubjects());
        exam.setExamFee(request.getExamFee());



        return examRepository.save(exam);
    }

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Exam getExamById(String id) {
        return examRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Exam not found with ID: " + id));
    }

    public void deleteExam(String id) {
        examRepository.deleteById(id);
    }
}
