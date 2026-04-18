package service;

import model.Admin;
import model.Student;
import model.Teacher;
import model.User;

public class AuthService {
    private final SystemManager manager;
    private User currentUser;

    public AuthService(SystemManager manager) {
        this.manager = manager;
    }

    public boolean registerStudent(String username, String password, String name, String studentId) {
        if (manager.isUsernameTaken(username)) {
            return false;
        }

        Student student = new Student(username, password, name, studentId);
        manager.getStudents().put(username, student);
        manager.saveStudents();
        return true;
    }

    public boolean registerTeacher(String username, String password, String name, String teacherId, String departmentId) {
        if (manager.isUsernameTaken(username)) {
            return false;
        }

        Teacher teacher = new Teacher(username, password, name, teacherId, departmentId == null ? "" : departmentId);
        manager.getTeachers().put(username, teacher);
        manager.saveTeachers();
        manager.rebuildDepartmentRelationships();
        return true;
    }

    public boolean registerAdmin(String username, String password, String name) {
        if (manager.isUsernameTaken(username)) {
            return false;
        }

        Admin admin = new Admin(username, password, name);
        manager.getAdmins().put(username, admin);
        return true;
    }

    public User login(String username, String password, String role) {
        if ("STUDENT".equals(role)) {
            Student student = manager.getStudents().get(username);
            if (student != null && student.getPassword().equals(password)) {
                currentUser = student;
                return currentUser;
            }
            return null;
        }

        if ("TEACHER".equals(role)) {
            Teacher teacher = manager.getTeachers().get(username);
            if (teacher != null && teacher.getPassword().equals(password)) {
                currentUser = teacher;
                return currentUser;
            }
            return null;
        }

        if ("ADMIN".equals(role)) {
            Admin admin = manager.getAdmins().get(username);
            if (admin != null && admin.getPassword().equals(password)) {
                currentUser = admin;
                return currentUser;
            }
            return null;
        }

        return null;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
