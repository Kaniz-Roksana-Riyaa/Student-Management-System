import model.Student;
import model.Teacher;
import model.User;
import service.AdminService;
import service.AuthService;
import service.StudentService;
import service.SystemManager;
import service.TeacherService;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        SystemManager manager = new SystemManager();
        manager.initialize();

        AuthService authService = new AuthService(manager);
        StudentService studentService = new StudentService(manager);
        TeacherService teacherService = new TeacherService(manager);
        AdminService adminService = new AdminService(manager);

        boolean running = true;
        while (running) {
            String selectedRole = selectRole();
            if (selectedRole == null) {
                running = false;
                System.out.println("Exiting system. Goodbye!");
                continue;
            }

            boolean inRoleMenu = true;
            while (inRoleMenu && running) {
                System.out.println("\n--- " + selectedRole + " Access ---");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");

                int choice = readInt("Enter choice: ");
                switch (choice) {
                    case 1:
                        handleRegistration(authService, selectedRole);
                        break;
                    case 2:
                        handleRoleBasedLogin(authService, studentService, teacherService, adminService, selectedRole);
                        break;
                    case 3:
                        running = false;
                        inRoleMenu = false;
                        System.out.println("Exiting system. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            }
        }
    }

    private static String selectRole() {
        while (true) {
            System.out.println("\n===== University Management System =====");
            System.out.println("Select your role:");
            System.out.println("1. Student");
            System.out.println("2. Teacher");
            System.out.println("3. Admin");
            System.out.println("4. Exit");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    return "STUDENT";
                case 2:
                    return "TEACHER";
                case 3:
                    return "ADMIN";
                case 4:
                    return null;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void handleRegistration(AuthService authService, String role) {
        System.out.println("\n--- Register " + role + " ---");
        String username = readNonEmpty("Username: ");
        String password = readNonEmpty("Password: ");
        String name = readNonEmpty("Full name: ");

        boolean success;
        switch (role) {
            case "STUDENT":
                String studentId = readNonEmpty("Student ID: ");
                success = authService.registerStudent(username, password, name, studentId);
                break;
            case "TEACHER":
                String teacherId = readNonEmpty("Teacher ID: ");
                String departmentId = readText("Department ID (optional, press enter to skip): ");
                success = authService.registerTeacher(username, password, name, teacherId, departmentId);
                break;
            case "ADMIN":
                success = authService.registerAdmin(username, password, name);
                break;
            default:
                System.out.println("Unknown role.");
                return;
        }

        System.out.println(success ? role + " registered successfully." : "Registration failed. Username already exists.");
    }

    private static void handleRoleBasedLogin(AuthService authService,
                                             StudentService studentService,
                                             TeacherService teacherService,
                                             AdminService adminService,
                                             String role) {
        System.out.println("\n--- " + role + " Login ---");
        String username = readNonEmpty("Username: ");
        String password = readNonEmpty("Password: ");

        User user = authService.login(username, password, role);
        if (user == null) {
            System.out.println("Invalid credentials for " + role + ".");
            return;
        }

        System.out.println("Welcome, " + user.getName() + " (" + user.getRole() + ")");

        switch (user.getRole()) {
            case "STUDENT":
                studentMenu((Student) user, authService, studentService);
                break;
            case "TEACHER":
                teacherMenu((Teacher) user, authService, teacherService);
                break;
            case "ADMIN":
                adminMenu(authService, adminService);
                break;
            default:
                System.out.println("Unknown role.");
        }
    }

    private static void studentMenu(Student student, AuthService authService, StudentService studentService) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Student Menu ---");
            System.out.println("1. Enroll in course");
            System.out.println("2. View enrolled courses");
            System.out.println("3. View assigned teachers");
            System.out.println("4. View results/marks");
            System.out.println("5. Logout");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    String courseId = readNonEmpty("Enter course ID: ");
                    System.out.println(studentService.enrollInCourse(student.getUsername(), courseId));
                    break;
                case 2:
                    printLines(studentService.getEnrolledCoursesReport(student.getUsername()));
                    break;
                case 3:
                    printLines(studentService.getAssignedTeachersReport(student.getUsername()));
                    break;
                case 4:
                    printLines(studentService.getStudentResultsReport(student.getUsername()));
                    break;
                case 5:
                    if (!studentService.hasMinimumEnrollment(student.getUsername())) {
                        System.out.println("Warning: minimum required courses are 3.");
                    }
                    authService.logout();
                    loggedIn = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void teacherMenu(Teacher teacher, AuthService authService, TeacherService teacherService) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Teacher Menu ---");
            System.out.println("1. Create course");
            System.out.println("2. View students in my courses");
            System.out.println("3. Add/Update student marks");
            System.out.println("4. View course results");
            System.out.println("5. Logout");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    String courseId = readNonEmpty("Course ID: ");
                    String courseName = readNonEmpty("Course name: ");
                    String deptId = readNonEmpty("Department ID: ");
                    System.out.println(teacherService.createCourse(teacher.getUsername(), courseId, courseName, deptId));
                    break;
                case 2:
                    printLines(teacherService.getStudentsInTeacherCoursesReport(teacher.getUsername()));
                    break;
                case 3:
                    String studentUsername = readNonEmpty("Student username: ");
                    String marksCourseId = readNonEmpty("Course ID: ");
                    double marks = readDouble("Marks (0-100): ");
                    System.out.println(teacherService.addOrUpdateMarks(teacher.getUsername(), studentUsername, marksCourseId, marks));
                    break;
                case 4:
                    String resultCourseId = readNonEmpty("Course ID: ");
                    printLines(teacherService.getCourseResultsReport(teacher.getUsername(), resultCourseId));
                    break;
                case 5:
                    authService.logout();
                    loggedIn = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void adminMenu(AuthService authService, AdminService adminService) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. Add teacher");
            System.out.println("2. Create department");
            System.out.println("3. Assign teacher to department");
            System.out.println("4. View all users");
            System.out.println("5. Logout");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    String username = readNonEmpty("Teacher username: ");
                    String password = readNonEmpty("Teacher password: ");
                    String name = readNonEmpty("Teacher name: ");
                    String teacherId = readNonEmpty("Teacher ID: ");
                    String departmentId = readText("Department ID (optional, press enter to skip): ");
                    System.out.println(adminService.addTeacher(username, password, name, teacherId, departmentId));
                    break;
                case 2:
                    String deptId = readNonEmpty("Department ID: ");
                    String deptName = readNonEmpty("Department name: ");
                    System.out.println(adminService.createDepartment(deptId, deptName));
                    break;
                case 3:
                    String teacherUsername = readNonEmpty("Teacher username: ");
                    String assignDeptId = readNonEmpty("Department ID: ");
                    System.out.println(adminService.assignTeacherToDepartment(teacherUsername, assignDeptId));
                    break;
                case 4:
                    printLines(adminService.viewAllUsersReport());
                    break;
                case 5:
                    authService.logout();
                    loggedIn = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void printLines(List<String> lines) {
        for (String line : lines) {
            System.out.println(line);
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid decimal number.");
            }
        }
    }

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
