package model;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private String courseId;
    private String courseName;
    private String departmentId;
    private String teacherUsername;
    private int capacity;
    private List<String> enrolledStudentUsernames;

    public Course(String courseId, String courseName, String departmentId, String teacherUsername, int capacity) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.departmentId = departmentId;
        this.teacherUsername = teacherUsername;
        this.capacity = capacity;
        this.enrolledStudentUsernames = new ArrayList<>();
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    public String getTeacherUsername() {
        return teacherUsername;
    }

    public void setTeacherUsername(String teacherUsername) {
        this.teacherUsername = teacherUsername;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<String> getEnrolledStudentUsernames() {
        return enrolledStudentUsernames;
    }

    public void setEnrolledStudentUsernames(List<String> enrolledStudentUsernames) {
        this.enrolledStudentUsernames = enrolledStudentUsernames;
    }
}
