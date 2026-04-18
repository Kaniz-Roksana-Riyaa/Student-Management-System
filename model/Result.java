package model;

public class Result {
    private String studentUsername;
    private String courseId;
    private double marks;

    public Result(String studentUsername, String courseId, double marks) {
        this.studentUsername = studentUsername;
        this.courseId = courseId;
        this.marks = marks;
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public void setStudentUsername(String studentUsername) {
        this.studentUsername = studentUsername;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}
