package com.sms.enrollment.dto;

import com.sms.enrollment.model.Course;
import com.sms.enrollment.model.Student;

import java.util.List;

public class StudentEnrollmentResponse {
    private Student student;
    private List<Course> enrolledCourses;

    public StudentEnrollmentResponse() {
    }

    public StudentEnrollmentResponse(Student student, List<Course> enrolledCourses) {
        this.student = student;
        this.enrolledCourses = enrolledCourses;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public List<Course> getEnrolledCourses() {
        return enrolledCourses;
    }

    public void setEnrolledCourses(List<Course> enrolledCourses) {
        this.enrolledCourses = enrolledCourses;
    }
}
