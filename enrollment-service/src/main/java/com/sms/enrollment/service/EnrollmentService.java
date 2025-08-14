package com.sms.enrollment.service;

import com.sms.enrollment.client.CourseClient;
import com.sms.enrollment.client.StudentClient;
import com.sms.enrollment.dto.StudentEnrollmentResponse;
import com.sms.enrollment.model.Course;
import com.sms.enrollment.model.Enrollment;
import com.sms.enrollment.model.Student;
import com.sms.enrollment.repository.EnrollmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private StudentClient studentClient;

    @Autowired
    private CourseClient courseClient;

    public Enrollment enrollStudentInCourse(Long studentId, Long courseId) {
        // Check if student exists
        Student student = studentClient.getStudentById(studentId);
        if (student == null) {
            throw new RuntimeException("Student not found with ID: " + studentId);
        }

        // Check if course exists
        Course course = courseClient.getCourseById(courseId);
        if (course == null) {
            throw new RuntimeException("Course not found with ID: " + courseId);
        }

        // Check if already enrolled
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new RuntimeException("Student is already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment(studentId, courseId);
        return enrollmentRepository.save(enrollment);
    }

    public List<Course> getCoursesForStudent(Long studentId) {
        // Verify student exists
        Student student = studentClient.getStudentById(studentId);
        if (student == null) {
            throw new RuntimeException("Student not found with ID: " + studentId);
        }

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        List<Course> courses = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            Course course = courseClient.getCourseById(enrollment.getCourseId());
            if (course != null) {
                courses.add(course);
            }
        }

        return courses;
    }

    public List<StudentEnrollmentResponse> getStudentsForCourse(Long courseId) {
        // Verify course exists
        Course course = courseClient.getCourseById(courseId);
        if (course == null) {
            throw new RuntimeException("Course not found with ID: " + courseId);
        }

        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        List<StudentEnrollmentResponse> responses = new ArrayList<>();

        // Group enrollments by student
        for (Enrollment enrollment : enrollments) {
            Student student = studentClient.getStudentById(enrollment.getStudentId());
            if (student != null) {
                // Get all courses for this student
                List<Course> studentCourses = getCoursesForStudent(student.getId());
                responses.add(new StudentEnrollmentResponse(student, studentCourses));
            }
        }

        return responses;
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }
}