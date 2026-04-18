package service;

import model.Course;
import model.Department;
import model.Result;
import model.Student;
import model.Teacher;

import java.util.ArrayList;
import java.util.List;

public class TeacherService {
    private final SystemManager manager;

    public TeacherService(SystemManager manager) {
        this.manager = manager;
    }

    public String createCourse(String teacherUsername, String courseId, String courseName, String departmentId) {
        Teacher teacher = manager.getTeachers().get(teacherUsername);
        if (teacher == null) {
            return "Teacher not found.";
        }

        if (teacher.getDepartmentId() == null || teacher.getDepartmentId().isEmpty()) {
            return "Teacher is not assigned to any department.";
        }

        if (!teacher.getDepartmentId().equals(departmentId)) {
            return "Teacher can create courses only in their own department.";
        }

        Department department = manager.getDepartments().get(departmentId);
        if (department == null) {
            return "Department does not exist.";
        }

        if (manager.getCourses().containsKey(courseId)) {
            return "Course ID already exists.";
        }

        Course course = new Course(courseId, courseName, departmentId, teacherUsername, 30);
        manager.getCourses().put(courseId, course);
        teacher.getCourseIds().add(courseId);

        if (!department.getCourseIds().contains(courseId)) {
            department.getCourseIds().add(courseId);
        }

        manager.saveCourses();
        manager.saveTeachers();
        manager.saveDepartments();

        return "Course created successfully with max capacity 30.";
    }

    public List<String> getStudentsInTeacherCoursesReport(String teacherUsername) {
        List<String> lines = new ArrayList<>();
        Teacher teacher = manager.getTeachers().get(teacherUsername);

        if (teacher == null) {
            lines.add("Teacher not found.");
            return lines;
        }

        List<Student> students = new ArrayList<>();
        for (String courseId : teacher.getCourseIds()) {
            Course course = manager.getCourses().get(courseId);
            if (course == null) continue;

            for (String studentUsername : course.getEnrolledStudentUsernames()) {
                Student student = manager.getStudents().get(studentUsername);
                if (student != null && !students.contains(student)) {
                    students.add(student);
                }
            }
        }

        if (students.isEmpty()) {
            lines.add("No students enrolled yet.");
            return lines;
        }

        lines.add("Students in your courses:");
        for (Student student : students) {
            lines.add("- " + student.getStudentId() + " | " + student.getName() + " (" + student.getUsername() + ")");
        }
        return lines;
    }

    public String addOrUpdateMarks(String teacherUsername, String studentUsername, String courseId, double marks) {
        Teacher teacher = manager.getTeachers().get(teacherUsername);
        if (teacher == null) {
            return "Teacher not found.";
        }

        Course course = manager.getCourses().get(courseId);
        if (course == null) {
            return "Course not found.";
        }

        if (!course.getTeacherUsername().equals(teacherUsername)) {
            return "You can only manage marks for your own courses.";
        }

        Student student = manager.getStudents().get(studentUsername);
        if (student == null) {
            return "Student not found.";
        }

        if (!course.getEnrolledStudentUsernames().contains(studentUsername)) {
            return "Marks can only be added if student is enrolled in this course.";
        }

        if (marks < 0 || marks > 100) {
            return "Marks must be between 0 and 100.";
        }

        String key = manager.getResultKey(studentUsername, courseId);
        Result result = new Result(studentUsername, courseId, marks);
        manager.getResults().put(key, result);
        manager.saveResults();

        return "Marks saved successfully.";
    }

    public List<String> getCourseResultsReport(String teacherUsername, String courseId) {
        List<String> lines = new ArrayList<>();
        Course course = manager.getCourses().get(courseId);

        if (course == null) {
            lines.add("Course not found.");
            return lines;
        }

        if (!course.getTeacherUsername().equals(teacherUsername)) {
            lines.add("You can only view your own course results.");
            return lines;
        }

        List<Result> resultList = new ArrayList<>();
        for (Result result : manager.getResults().values()) {
            if (result.getCourseId().equals(courseId)) {
                resultList.add(result);
            }
        }

        if (resultList.isEmpty()) {
            lines.add("No results found for this course.");
            return lines;
        }

        lines.add("Course Results:");
        for (Result result : resultList) {
            lines.add("- " + result.getStudentUsername() + " => " + result.getMarks());
        }

        return lines;
    }
}
