package service;

import model.Course;
import model.Result;
import model.Student;
import model.Teacher;

import java.util.ArrayList;
import java.util.List;

public class StudentService {
    private static final int MIN_COURSES = 3;
    private static final int MAX_COURSES = 5;

    private final SystemManager manager;

    public StudentService(SystemManager manager) {
        this.manager = manager;
    }

    public String enrollInCourse(String studentUsername, String courseId) {
        Student student = manager.getStudents().get(studentUsername);
        if (student == null) {
            return "Student does not exist.";
        }

        Course course = manager.getCourses().get(courseId);
        if (course == null) {
            return "Course not found.";
        }

        if (course.getTeacherUsername() == null || course.getTeacherUsername().isEmpty()) {
            return "Course does not have an assigned teacher.";
        }

        if (student.getEnrolledCourseIds().contains(courseId)) {
            return "Duplicate enrollment is not allowed.";
        }

        if (student.getEnrolledCourseIds().size() >= MAX_COURSES) {
            return "Maximum 5 courses allowed.";
        }

        if (course.getEnrolledStudentUsernames().size() >= course.getCapacity()) {
            return "Course is full (capacity reached).";
        }

        student.getEnrolledCourseIds().add(courseId);
        course.getEnrolledStudentUsernames().add(studentUsername);

        manager.saveStudents();
        manager.saveCourses();

        return "Enrollment successful.";
    }

    public boolean hasMinimumEnrollment(String studentUsername) {
        Student student = manager.getStudents().get(studentUsername);
        return student != null && student.getEnrolledCourseIds().size() >= MIN_COURSES;
    }

    public List<String> getEnrolledCoursesReport(String studentUsername) {
        List<String> lines = new ArrayList<>();
        Student student = manager.getStudents().get(studentUsername);

        if (student == null) {
            lines.add("Student not found.");
            return lines;
        }

        if (student.getEnrolledCourseIds().isEmpty()) {
            lines.add("No enrolled courses.");
            return lines;
        }

        lines.add("Enrolled courses:");
        for (String courseId : student.getEnrolledCourseIds()) {
            Course course = manager.getCourses().get(courseId);
            if (course != null) {
                lines.add("- " + course.getCourseId() + " | " + course.getCourseName());
            }
        }

        if (student.getEnrolledCourseIds().size() < MIN_COURSES) {
            lines.add("Minimum required courses are 3. Please enroll in more courses.");
        }

        return lines;
    }

    public List<String> getAssignedTeachersReport(String studentUsername) {
        List<String> lines = new ArrayList<>();
        Student student = manager.getStudents().get(studentUsername);

        if (student == null) {
            lines.add("Student not found.");
            return lines;
        }

        if (student.getEnrolledCourseIds().isEmpty()) {
            lines.add("No assigned teachers found.");
            return lines;
        }

        lines.add("Assigned teachers:");
        for (String courseId : student.getEnrolledCourseIds()) {
            Course course = manager.getCourses().get(courseId);
            if (course == null) {
                continue;
            }

            Teacher teacher = manager.getTeachers().get(course.getTeacherUsername());
            if (teacher != null) {
                lines.add("- " + course.getCourseName() + " -> " + teacher.getName() + " (" + teacher.getUsername() + ")");
            }
        }

        if (lines.size() == 1) {
            lines.clear();
            lines.add("No assigned teachers found.");
        }

        return lines;
    }

    public List<String> getStudentResultsReport(String studentUsername) {
        List<String> lines = new ArrayList<>();
        Student student = manager.getStudents().get(studentUsername);

        if (student == null) {
            lines.add("Student not found.");
            return lines;
        }

        List<Result> resultList = new ArrayList<>();
        for (Result result : manager.getResults().values()) {
            if (result.getStudentUsername().equals(studentUsername)) {
                resultList.add(result);
            }
        }

        if (resultList.isEmpty()) {
            lines.add("No results available.");
            return lines;
        }

        lines.add("Results:");
        for (Result result : resultList) {
            lines.add("- Course: " + result.getCourseId() + " | Marks: " + result.getMarks());
        }
        return lines;
    }
}
