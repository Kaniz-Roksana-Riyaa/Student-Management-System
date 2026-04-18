package model;

import java.util.ArrayList;
import java.util.List;

public class Teacher extends User {
    private String teacherId;
    private String departmentId;
    private List<String> courseIds;

    public Teacher(String username, String password, String name, String teacherId, String departmentId) {
        super(username, password, name, "TEACHER");
        this.teacherId = teacherId;
        this.departmentId = departmentId;
        this.courseIds = new ArrayList<>();
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    public List<String> getCourseIds() {
        return courseIds;
    }

    public void setCourseIds(List<String> courseIds) {
        this.courseIds = courseIds;
    }
}
