package service;

import model.Admin;
import model.Course;
import model.Department;
import model.Result;
import model.Student;
import model.Teacher;
import utils.FileHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory storage + file persistence manager.
 */
public class SystemManager {
    public static final String STUDENTS_FILE = "data/students.txt";
    public static final String TEACHERS_FILE = "data/teachers.txt";
    public static final String COURSES_FILE = "data/courses.txt";
    public static final String RESULTS_FILE = "data/results.txt";
    public static final String DEPARTMENTS_FILE = "data/departments.txt";

    private Map<String, Student> students;
    private Map<String, Teacher> teachers;
    private Map<String, Admin> admins;
    private Map<String, Course> courses;
    private Map<String, Department> departments;
    private Map<String, Result> results; // key: studentUsername|courseId

    public SystemManager() {
        students = new HashMap<>();
        teachers = new HashMap<>();
        admins = new HashMap<>();
        courses = new HashMap<>();
        departments = new HashMap<>();
        results = new HashMap<>();
    }

    public void initialize() {
        loadDepartments();
        loadStudents();
        loadTeachers();
        loadCourses();
        loadResults();

        if (admins.isEmpty()) {
            Admin admin = new Admin("admin", "admin123", "System Admin");
            admins.put(admin.getUsername(), admin);
        }

        rebuildDepartmentRelationships();
    }

    public boolean isUsernameTaken(String username) {
        return students.containsKey(username) || teachers.containsKey(username) || admins.containsKey(username);
    }

    public void rebuildDepartmentRelationships() {
        for (Department d : departments.values()) {
            d.getTeacherUsernames().clear();
            d.getCourseIds().clear();
        }

        for (Teacher teacher : teachers.values()) {
            Department department = departments.get(teacher.getDepartmentId());
            if (department != null && !department.getTeacherUsernames().contains(teacher.getUsername())) {
                department.getTeacherUsernames().add(teacher.getUsername());
            }
        }

        for (Course course : courses.values()) {
            Department department = departments.get(course.getDepartmentId());
            if (department != null && !department.getCourseIds().contains(course.getCourseId())) {
                department.getCourseIds().add(course.getCourseId());
            }
        }

        saveDepartments();
    }

    public void loadStudents() {
        List<String> lines = FileHandler.readLines(STUDENTS_FILE);
        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length >= 5) {
                Student student = new Student(parts[0], parts[1], parts[2], parts[3]);
                if (!parts[4].isEmpty()) {
                    student.setEnrolledCourseIds(new ArrayList<>(Arrays.asList(parts[4].split(";"))));
                }
                students.put(student.getUsername(), student);
            }
        }
    }

    public void saveStudents() {
        List<String> lines = new ArrayList<>();
        for (Student s : students.values()) {
            String coursePart = String.join(";", s.getEnrolledCourseIds());
            lines.add(s.getUsername() + "," + s.getPassword() + "," + s.getName() + "," + s.getStudentId() + "," + coursePart);
        }
        FileHandler.writeLines(STUDENTS_FILE, lines);
    }

    public void loadTeachers() {
        List<String> lines = FileHandler.readLines(TEACHERS_FILE);
        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length >= 6) {
                Teacher teacher = new Teacher(parts[0], parts[1], parts[2], parts[3], parts[4]);
                if (!parts[5].isEmpty()) {
                    teacher.setCourseIds(new ArrayList<>(Arrays.asList(parts[5].split(";"))));
                }
                teachers.put(teacher.getUsername(), teacher);
            }
        }
    }

    public void saveTeachers() {
        List<String> lines = new ArrayList<>();
        for (Teacher t : teachers.values()) {
            String coursePart = String.join(";", t.getCourseIds());
            lines.add(t.getUsername() + "," + t.getPassword() + "," + t.getName() + "," + t.getTeacherId() + "," +
                    t.getDepartmentId() + "," + coursePart);
        }
        FileHandler.writeLines(TEACHERS_FILE, lines);
    }

    public void loadCourses() {
        List<String> lines = FileHandler.readLines(COURSES_FILE);
        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length >= 6) {
                Course course = new Course(parts[0], parts[1], parts[2], parts[3], Integer.parseInt(parts[4]));
                if (!parts[5].isEmpty()) {
                    course.setEnrolledStudentUsernames(new ArrayList<>(Arrays.asList(parts[5].split(";"))));
                }
                courses.put(course.getCourseId(), course);
            }
        }
    }

    public void saveCourses() {
        List<String> lines = new ArrayList<>();
        for (Course c : courses.values()) {
            String studentsPart = String.join(";", c.getEnrolledStudentUsernames());
            lines.add(c.getCourseId() + "," + c.getCourseName() + "," + c.getDepartmentId() + "," +
                    c.getTeacherUsername() + "," + c.getCapacity() + "," + studentsPart);
        }
        FileHandler.writeLines(COURSES_FILE, lines);
    }

    public void loadResults() {
        List<String> lines = FileHandler.readLines(RESULTS_FILE);
        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length >= 3) {
                Result result = new Result(parts[0], parts[1], Double.parseDouble(parts[2]));
                results.put(getResultKey(parts[0], parts[1]), result);
            }
        }
    }

    public void saveResults() {
        List<String> lines = new ArrayList<>();
        for (Result r : results.values()) {
            lines.add(r.getStudentUsername() + "," + r.getCourseId() + "," + r.getMarks());
        }
        FileHandler.writeLines(RESULTS_FILE, lines);
    }

    public void loadDepartments() {
        List<String> lines = FileHandler.readLines(DEPARTMENTS_FILE);
        for (String line : lines) {
            String[] parts = line.split(",", -1);
            if (parts.length >= 4) {
                Department department = new Department(parts[0], parts[1]);
                if (!parts[2].isEmpty()) {
                    department.setTeacherUsernames(new ArrayList<>(Arrays.asList(parts[2].split(";"))));
                }
                if (!parts[3].isEmpty()) {
                    department.setCourseIds(new ArrayList<>(Arrays.asList(parts[3].split(";"))));
                }
                departments.put(department.getDepartmentId(), department);
            }
        }
    }

    public void saveDepartments() {
        List<String> lines = new ArrayList<>();
        for (Department d : departments.values()) {
            String teachersPart = String.join(";", d.getTeacherUsernames());
            String coursePart = String.join(";", d.getCourseIds());
            lines.add(d.getDepartmentId() + "," + d.getDepartmentName() + "," + teachersPart + "," + coursePart);
        }
        FileHandler.writeLines(DEPARTMENTS_FILE, lines);
    }

    public String getResultKey(String studentUsername, String courseId) {
        return studentUsername + "|" + courseId;
    }

    public Map<String, Student> getStudents() { return students; }
    public Map<String, Teacher> getTeachers() { return teachers; }
    public Map<String, Admin> getAdmins() { return admins; }
    public Map<String, Course> getCourses() { return courses; }
    public Map<String, Department> getDepartments() { return departments; }
    public Map<String, Result> getResults() { return results; }
}
