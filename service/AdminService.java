package service;

import model.Department;
import model.Teacher;
import model.User;

import java.util.ArrayList;
import java.util.List;

public class AdminService {
    private final SystemManager manager;

    public AdminService(SystemManager manager) {
        this.manager = manager;
    }

    public String addTeacher(String username, String password, String name, String teacherId, String departmentId) {
        if (manager.isUsernameTaken(username)) {
            return "Username already exists.";
        }

        if (!departmentId.isEmpty() && !manager.getDepartments().containsKey(departmentId)) {
            return "Department does not exist. Create department first.";
        }

        Teacher teacher = new Teacher(username, password, name, teacherId, departmentId);
        manager.getTeachers().put(username, teacher);

        if (!departmentId.isEmpty()) {
            Department department = manager.getDepartments().get(departmentId);
            if (department != null && !department.getTeacherUsernames().contains(username)) {
                department.getTeacherUsernames().add(username);
            }
        }

        manager.saveTeachers();
        manager.saveDepartments();

        return "Teacher added successfully.";
    }

    public String createDepartment(String departmentId, String departmentName) {
        if (manager.getDepartments().containsKey(departmentId)) {
            return "Department ID already exists.";
        }

        Department department = new Department(departmentId, departmentName);
        manager.getDepartments().put(departmentId, department);
        manager.saveDepartments();

        return "Department created successfully.";
    }

    public String assignTeacherToDepartment(String teacherUsername, String departmentId) {
        Teacher teacher = manager.getTeachers().get(teacherUsername);
        if (teacher == null) {
            return "Teacher must exist before assignment.";
        }

        Department newDepartment = manager.getDepartments().get(departmentId);
        if (newDepartment == null) {
            return "Department does not exist.";
        }

        String oldDepartmentId = teacher.getDepartmentId();
        if (oldDepartmentId != null && !oldDepartmentId.isEmpty()) {
            Department oldDepartment = manager.getDepartments().get(oldDepartmentId);
            if (oldDepartment != null) {
                oldDepartment.getTeacherUsernames().remove(teacherUsername);
            }
        }

        teacher.setDepartmentId(departmentId);
        if (!newDepartment.getTeacherUsernames().contains(teacherUsername)) {
            newDepartment.getTeacherUsernames().add(teacherUsername);
        }

        manager.saveTeachers();
        manager.saveDepartments();

        return "Teacher assigned to department successfully.";
    }

    public List<String> viewAllUsersReport() {
        List<String> lines = new ArrayList<>();
        List<User> users = new ArrayList<>();
        users.addAll(manager.getStudents().values());
        users.addAll(manager.getTeachers().values());
        users.addAll(manager.getAdmins().values());

        if (users.isEmpty()) {
            lines.add("No users found.");
            return lines;
        }

        lines.add("All users:");
        for (User user : users) {
            lines.add("- " + user.getRole() + " | " + user.getUsername() + " | " + user.getName());
        }

        return lines;
    }
}
