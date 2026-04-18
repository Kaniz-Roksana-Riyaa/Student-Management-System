package model;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {
    private String studentId;
    private List<String> enrolledCourseIds;

    public Student(String username, String password, String name, String studentId) {
        super(username, password, name, "STUDENT");
        this.studentId = studentId;
        this.enrolledCourseIds = new ArrayList<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public List<String> getEnrolledCourseIds() {
        return enrolledCourseIds;
    }

    public void setEnrolledCourseIds(List<String> enrolledCourseIds) {
        this.enrolledCourseIds = enrolledCourseIds;
    }
}
