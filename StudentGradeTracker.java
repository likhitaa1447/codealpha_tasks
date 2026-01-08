import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

// Console Colors for better UI
class ConsoleColors {
    // Reset
    public static final String RESET = "\033[0m";
    
    // Regular Colors
    public static final String BLACK = "\033[0;30m";
    public static final String RED = "\033[0;31m";
    public static final String GREEN = "\033[0;32m";
    public static final String YELLOW = "\033[0;33m";
    public static final String BLUE = "\033[0;34m";
    public static final String PURPLE = "\033[0;35m";
    public static final String CYAN = "\033[0;36m";
    public static final String WHITE = "\033[0;37m";
    public static final String ORANGE = "\033[38;5;214m";
    
    // Bold
    public static final String BLACK_BOLD = "\033[1;30m";
    public static final String RED_BOLD = "\033[1;31m";
    public static final String GREEN_BOLD = "\033[1;32m";
    public static final String YELLOW_BOLD = "\033[1;33m";
    public static final String BLUE_BOLD = "\033[1;34m";
    public static final String PURPLE_BOLD = "\033[1;35m";
    public static final String CYAN_BOLD = "\033[1;36m";
    public static final String WHITE_BOLD = "\033[1;37m";
}

// Achievement System
class Achievement implements Serializable {
    private static final long serialVersionUID = 3L;
    private String name;
    private String description;
    private boolean unlocked;
    private LocalDate unlockDate;
    
    public Achievement(String name, String description) {
        this.name = name;
        this.description = description;
        this.unlocked = false;
        this.unlockDate = null;
    }
    
    public void unlock() {
        this.unlocked = true;
        this.unlockDate = LocalDate.now();
        System.out.println(ConsoleColors.YELLOW + "\n>>> Achievement Unlocked: " + name + " - " + description + ConsoleColors.RESET);
    }
    
    public boolean isUnlocked() { return unlocked; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDate getUnlockDate() { return unlockDate; }
    
    @Override
    public String toString() {
        if (unlocked) {
            return String.format("[UNLOCKED] %s: %s (Unlocked: %s)", 
                name, description, 
                unlockDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        }
        return String.format("[LOCKED] %s: %s", name, description);
    }
}

// Course Management
class Course implements Serializable {
    private static final long serialVersionUID = 4L;
    private String courseCode;
    private String courseName;
    private String instructor;
    private int credits;
    
    public Course(String courseCode, String courseName, String instructor, int credits) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.instructor = instructor;
        this.credits = credits;
    }
    
    // Getters
    public String getCourseCode() { return courseCode; }
    public String getCourseName() { return courseName; }
    public String getInstructor() { return instructor; }
    public int getCredits() { return credits; }
    
    @Override
    public String toString() {
        return String.format("%s - %s (%d credits, Instructor: %s)", 
            courseCode, courseName, credits, instructor);
    }
}

// Student Class
class Student implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private int id;
    private String email;
    private String contactNumber;
    private LocalDate enrollmentDate;
    private ArrayList<Double> grades;
    private HashMap<String, Boolean> attendance;
    private HashMap<Course, ArrayList<Double>> courseGrades;
    private ArrayList<Achievement> achievements;
    private HashMap<String, Double> previousAverages;
    
    public Student(String name, int id) {
        this.name = name;
        this.id = id;
        this.email = "";
        this.contactNumber = "";
        this.enrollmentDate = LocalDate.now();
        this.grades = new ArrayList<>();
        this.attendance = new HashMap<>();
        this.courseGrades = new HashMap<>();
        this.achievements = new ArrayList<>();
        this.previousAverages = new HashMap<>();
        initializeAchievements();
    }
    
    private void initializeAchievements() {
        achievements.add(new Achievement("First Assignment", "Completed first assignment"));
        achievements.add(new Achievement("Straight A Student", "Achieved an average of 90% or higher"));
        achievements.add(new Achievement("Excellent Student", "Achieved an average of 85% or higher"));
        achievements.add(new Achievement("Good Performer", "Achieved an average of 75% or higher"));
        achievements.add(new Achievement("Consistent Performer", "Completed 10 or more assignments"));
        achievements.add(new Achievement("Perfect Attendance", "100% attendance for a month"));
        achievements.add(new Achievement("Most Improved", "Improved average by 20% or more"));
        achievements.add(new Achievement("Course Master", "Scored 90+ in any course"));
        achievements.add(new Achievement("Perfect Score", "Got 100% on any assignment"));
    }
    
    public String getName() { return name; }
    public int getId() { return id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public ArrayList<Double> getGrades() { return grades; }
    
    public void addGrade(double grade) {
        if (grade >= 0 && grade <= 100) {
            double previousAvg = calculateAverage();
            grades.add(grade);
            checkAchievements(grade);
            
            if (grades.size() >= 5) {
                double newAvg = calculateAverage();
                if (newAvg >= previousAvg + 20) {
                    unlockAchievement("Most Improved");
                }
            }
        } else {
            System.out.println(ConsoleColors.RED + "Invalid grade! Please enter a grade between 0 and 100." + ConsoleColors.RESET);
        }
    }
    
    public void addCourseGrade(Course course, double grade) {
        if (!courseGrades.containsKey(course)) {
            courseGrades.put(course, new ArrayList<>());
        }
        courseGrades.get(course).add(grade);
        addGrade(grade);
        
        if (grade == 100) {
            unlockAchievement("Perfect Score");
        }
        if (grade >= 90) {
            unlockAchievement("Course Master");
        }
    }
    
    public HashMap<Course, ArrayList<Double>> getCourseGrades() {
        return courseGrades;
    }
    
    public void markAttendance(String date, boolean isPresent) {
        attendance.put(date, isPresent);
        checkAchievements(0);
    }
    
    public double getAttendancePercentage() {
        if (attendance.isEmpty()) return 0.0;
        long presentCount = attendance.values().stream().filter(p -> p).count();
        return (presentCount * 100.0) / attendance.size();
    }
    
    public HashMap<String, Boolean> getAttendance() {
        return attendance;
    }
    
    public double calculateAverage() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.size();
    }
    
    public double getCourseAverage(Course course) {
        if (!courseGrades.containsKey(course) || courseGrades.get(course).isEmpty()) {
            return 0.0;
        }
        
        ArrayList<Double> grades = courseGrades.get(course);
        double sum = 0;
        for (double grade : grades) {
            sum += grade;
        }
        return sum / grades.size();
    }
    
    public double getHighestGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        
        double highest = grades.get(0);
        for (double grade : grades) {
            if (grade > highest) {
                highest = grade;
            }
        }
        return highest;
    }
    
    public double getLowestGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        
        double lowest = grades.get(0);
        for (double grade : grades) {
            if (grade < lowest) {
                lowest = grade;
            }
        }
        return lowest;
    }
    
    public String getLetterGrade() {
        double average = calculateAverage();
        if (average >= 90) return "A";
        else if (average >= 80) return "B";
        else if (average >= 70) return "C";
        else if (average >= 60) return "D";
        else return "F";
    }
    
    public void checkAchievements(double newGrade) {
        double average = calculateAverage();
        
        if (average >= 90) {
            unlockAchievement("Straight A Student");
        } else if (average >= 85) {
            unlockAchievement("Excellent Student");
        } else if (average >= 75) {
            unlockAchievement("Good Performer");
        }
        
        if (grades.size() >= 10) {
            unlockAchievement("Consistent Performer");
        }
        
        if (attendance.size() >= 20 && getAttendancePercentage() == 100) {
            unlockAchievement("Perfect Attendance");
        }
        
        if (grades.size() == 1) {
            unlockAchievement("First Assignment");
        }
        
        if (newGrade == 100) {
            unlockAchievement("Perfect Score");
        }
        if (newGrade >= 90) {
            unlockAchievement("Course Master");
        }
    }
    
    private void unlockAchievement(String achievementName) {
        for (Achievement achievement : achievements) {
            if (achievement.getName().equals(achievementName) && !achievement.isUnlocked()) {
                achievement.unlock();
                return;
            }
        }
    }
    
    public ArrayList<Achievement> getAchievements() {
        return achievements;
    }
    
    public void displayStudentInfo() {
        System.out.println(ConsoleColors.CYAN + "\n==================================================================" + ConsoleColors.RESET);
        System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.YELLOW_BOLD + " STUDENT ID: %-52d " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, id);
        System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.WHITE_BOLD + " Name: %-57s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, name);
        System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.WHITE + " Email: %-56s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, email.isEmpty() ? "Not set" : email);
        System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.WHITE + " Contact: %-54s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, contactNumber.isEmpty() ? "Not set" : contactNumber);
        System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.WHITE + " Enrollment Date: %-45s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, enrollmentDate);
        System.out.println(ConsoleColors.CYAN + "|----------------------------------------------------------------|" + ConsoleColors.RESET);
        
        if (!grades.isEmpty()) {
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Grades: %-54s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, grades.toString());
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Average Score: %-46.2f " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, calculateAverage());
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Highest Score: %-46.2f " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, getHighestGrade());
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Lowest Score: %-47.2f " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, getLowestGrade());
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Letter Grade: %-47s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, getLetterGrade());
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Attendance: %-49.1f%% " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, getAttendancePercentage());
        } else {
            System.out.println(ConsoleColors.CYAN + "|" + ConsoleColors.YELLOW + " No grades available for this student.                     " + ConsoleColors.CYAN + "|" + ConsoleColors.RESET);
        }
        
        System.out.println(ConsoleColors.CYAN + "|----------------------------------------------------------------|" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "|" + ConsoleColors.YELLOW_BOLD + " ACHIEVEMENTS:                                              " + ConsoleColors.CYAN + "|" + ConsoleColors.RESET);
        int unlockedCount = 0;
        for (Achievement achievement : achievements) {
            if (achievement.isUnlocked()) {
                System.out.printf(ConsoleColors.CYAN + "|  " + ConsoleColors.GREEN + "✓ %-62s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, 
                    achievement.getName() + " (" + achievement.getDescription() + ")");
                unlockedCount++;
            }
        }
        if (unlockedCount == 0) {
            System.out.println(ConsoleColors.CYAN + "|  " + ConsoleColors.YELLOW + "No achievements unlocked yet.                           " + ConsoleColors.CYAN + "|" + ConsoleColors.RESET);
        }
        
        if (!courseGrades.isEmpty()) {
            System.out.println(ConsoleColors.CYAN + "|----------------------------------------------------------------|" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN + "|" + ConsoleColors.YELLOW_BOLD + " COURSE GRADES:                                            " + ConsoleColors.CYAN + "|" + ConsoleColors.RESET);
            for (Map.Entry<Course, ArrayList<Double>> entry : courseGrades.entrySet()) {
                Course course = entry.getKey();
                ArrayList<Double> courseGradesList = entry.getValue();
                double courseAvg = courseGradesList.stream().mapToDouble(Double::doubleValue).average().orElse(0);
                System.out.printf(ConsoleColors.CYAN + "|  " + ConsoleColors.WHITE + "%-40s: %-18.2f " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, 
                    course.getCourseCode() + " (" + courseGradesList.size() + " assignments)", courseAvg);
            }
        }
        
        System.out.println(ConsoleColors.CYAN + "==================================================================" + ConsoleColors.RESET);
    }
}

// File Handler with Desktop Saving
class FileHandler {
    
    public static void saveToFile(ArrayList<Student> students, String filename) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(students);
        }
    }
    
    @SuppressWarnings("unchecked")
    public static ArrayList<Student> loadFromFile(String filename) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (ArrayList<Student>) ois.readObject();
        }
    }
    
    public static void exportToCSV(ArrayList<Student> students, String filename) throws IOException {
        System.out.println("Creating CSV file: " + filename);
        
        File file = new File(filename);
        String absolutePath = file.getAbsolutePath();
        
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            System.out.println("Creating directory: " + parentDir.getAbsolutePath());
            boolean created = parentDir.mkdirs();
            System.out.println("Directory created: " + created);
        }
        
        System.out.println("Full path: " + absolutePath);
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("StudentID,Name,Email,Grades,Average,LetterGrade,Attendance%");
            
            for (Student student : students) {
                String gradesStr = student.getGrades().isEmpty() ? "" : 
                    String.join("|", student.getGrades().stream()
                        .map(g -> String.format("%.2f", g))
                        .toArray(String[]::new));
                
                writer.printf("%d,\"%s\",\"%s\",\"%s\",%.2f,%s,%.1f\n",
                    student.getId(),
                    student.getName(),
                    student.getEmail(),
                    gradesStr,
                    student.calculateAverage(),
                    student.getLetterGrade(),
                    student.getAttendancePercentage());
            }
            
            writer.flush();
            System.out.println("CSV created successfully!");
            
            if (file.exists() && file.length() > 0) {
                System.out.println("File size: " + file.length() + " bytes");
            }
            
        } catch (Exception e) {
            System.out.println("Error creating CSV: " + e.getMessage());
            throw e;
        }
    }
    
    public static void showWhereFilesAreSaved() {
        System.out.println("\n=== FILE LOCATIONS ===");
        
        String[] filesToCheck = {
            "students.csv", "grades.csv", "students.dat", "grades.dat"
        };
        
        for (String filename : filesToCheck) {
            File file = new File(filename);
            if (file.exists()) {
                System.out.println("FOUND: " + filename);
                System.out.println("   Location: " + file.getAbsolutePath());
                System.out.println("   Size: " + file.length() + " bytes");
            }
        }
        
        System.out.println("\nCommon save locations:");
        System.out.println("1. Desktop: " + System.getProperty("user.home") + "\\Desktop\\");
        System.out.println("2. Documents: " + System.getProperty("user.home") + "\\Documents\\");
        System.out.println("3. Current folder: " + System.getProperty("user.dir"));
    }
}

// Main Student Grade Tracker
public class StudentGradeTracker {
    private ArrayList<Student> students;
    private ArrayList<Course> courses;
    private Scanner scanner;
    private int nextId;
    
    public StudentGradeTracker() {
        students = new ArrayList<>();
        courses = new ArrayList<>();
        scanner = new Scanner(System.in);
        nextId = 1001;
        
        initializeSampleCourses();
    }
    
    private void initializeSampleCourses() {
        courses.add(new Course("CS101", "Introduction to Programming", "Dr. Smith", 3));
        courses.add(new Course("MATH201", "Calculus I", "Dr. Johnson", 4));
        courses.add(new Course("ENG101", "English Composition", "Prof. Williams", 3));
        courses.add(new Course("SCI301", "Physics I", "Dr. Brown", 4));
    }
    
    public void run() {
        displayWelcome();
        
        while (true) {
            displayMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    addGradeToStudent();
                    break;
                case 3:
                    viewStudentDetails();
                    break;
                case 4:
                    viewClassSummary();
                    break;
                case 5:
                    displayAllStudents();
                    break;
                case 6:
                    removeStudent();
                    break;
                case 7:
                    searchStudent();
                    break;
                case 8:
                    saveDataToFile();
                    break;
                case 9:
                    loadDataFromFile();
                    break;
                case 10:
                    showAdvancedAnalytics();
                    break;
                case 11:
                    addBulkGrades();
                    break;
                case 12:
                    markAttendance();
                    break;
                case 13:
                    showGradeDistributionChart();
                    break;
                case 14:
                    manageCourses();
                    break;
                case 15:
                    showFileLocations();
                    break;
                case 16:
                    System.out.println(ConsoleColors.GREEN + "\nThank you for using Student Grade Tracker!" + ConsoleColors.RESET);
                    System.out.println(ConsoleColors.YELLOW + "Goodbye!" + ConsoleColors.RESET);
                    return;
                default:
                    System.out.println(ConsoleColors.RED + "Invalid choice! Please try again." + ConsoleColors.RESET);
            }
        }
    }
    
    private void displayWelcome() {
        System.out.println(ConsoleColors.CYAN_BOLD + "==================================================================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN_BOLD + "|" + ConsoleColors.YELLOW_BOLD + "              STUDENT GRADE TRACKER v2.0               " + ConsoleColors.CYAN_BOLD + "|" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN_BOLD + "|" + ConsoleColors.WHITE + "            Complete Grade Management System                 " + ConsoleColors.CYAN_BOLD + "|" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN_BOLD + "==================================================================" + ConsoleColors.RESET);
    }
    
    private void displayMenu() {
        System.out.println(ConsoleColors.PURPLE + "\n======================== MAIN MENU ========================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN + "1. " + ConsoleColors.RESET + "Add New Student");
        System.out.println(ConsoleColors.GREEN + "2. " + ConsoleColors.RESET + "Add Grade to Student");
        System.out.println(ConsoleColors.GREEN + "3. " + ConsoleColors.RESET + "View Student Details");
        System.out.println(ConsoleColors.GREEN + "4. " + ConsoleColors.RESET + "View Class Summary");
        System.out.println(ConsoleColors.GREEN + "5. " + ConsoleColors.RESET + "View All Students");
        System.out.println(ConsoleColors.GREEN + "6. " + ConsoleColors.RESET + "Remove Student");
        System.out.println(ConsoleColors.GREEN + "7. " + ConsoleColors.RESET + "Search Student");
        System.out.println(ConsoleColors.GREEN + "8. " + ConsoleColors.RESET + "Save Data to File");
        System.out.println(ConsoleColors.GREEN + "9. " + ConsoleColors.RESET + "Load Data from File");
        System.out.println(ConsoleColors.GREEN + "10. " + ConsoleColors.RESET + "Show Advanced Analytics");
        System.out.println(ConsoleColors.GREEN + "11. " + ConsoleColors.RESET + "Add Bulk Grades to Course");
        System.out.println(ConsoleColors.GREEN + "12. " + ConsoleColors.RESET + "Mark Attendance");
        System.out.println(ConsoleColors.GREEN + "13. " + ConsoleColors.RESET + "Show Grade Distribution Chart");
        System.out.println(ConsoleColors.GREEN + "14. " + ConsoleColors.RESET + "Manage Courses");
        System.out.println(ConsoleColors.GREEN + "15. " + ConsoleColors.RESET + "Show File Locations");
        System.out.println(ConsoleColors.GREEN + "16. " + ConsoleColors.RESET + "Exit");
        System.out.println(ConsoleColors.PURPLE + "==========================================================" + ConsoleColors.RESET);
    }
    
    private void addStudent() {
        System.out.print("\n" + ConsoleColors.CYAN + "Enter student name: " + ConsoleColors.RESET);
        String name = scanner.nextLine();
        
        Student student = new Student(name, nextId++);
        
        System.out.print(ConsoleColors.CYAN + "Enter email (optional): " + ConsoleColors.RESET);
        String email = scanner.nextLine();
        if (!email.isEmpty()) student.setEmail(email);
        
        System.out.print(ConsoleColors.CYAN + "Enter contact number (optional): " + ConsoleColors.RESET);
        String contact = scanner.nextLine();
        if (!contact.isEmpty()) student.setContactNumber(contact);
        
        students.add(student);
        
        System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Student added successfully!" + ConsoleColors.RESET);
        System.out.printf(ConsoleColors.YELLOW + "Student ID: %d\n" + ConsoleColors.RESET, student.getId());
    }
    
    private void addGradeToStudent() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available. Please add a student first." + ConsoleColors.RESET);
            return;
        }
        
        displayAllStudents();
        int studentId = getIntInput("\n" + ConsoleColors.CYAN + "Enter student ID to add grade: " + ConsoleColors.RESET);
        
        Student student = findStudentById(studentId);
        if (student != null) {
            System.out.println(ConsoleColors.CYAN + "\nAvailable Courses:" + ConsoleColors.RESET);
            for (int i = 0; i < courses.size(); i++) {
                System.out.printf("%d. %s\n", i + 1, courses.get(i));
            }
            
            int courseChoice = getIntInput("Select course (0 for general grade): ", 0, courses.size());
            double grade = getDoubleInput("Enter grade (0-100): ", 0, 100);
            
            if (courseChoice > 0) {
                Course selectedCourse = courses.get(courseChoice - 1);
                student.addCourseGrade(selectedCourse, grade);
                System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Grade added to course successfully!" + ConsoleColors.RESET);
            } else {
                student.addGrade(grade);
                System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Grade added successfully!" + ConsoleColors.RESET);
            }
        } else {
            System.out.println(ConsoleColors.RED + "\n[ERROR] Student not found!" + ConsoleColors.RESET);
        }
    }
    
    private void addBulkGrades() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        System.out.println("\n=== ADD BULK GRADES TO COURSE ===");
        System.out.println("-".repeat(40));
        
        System.out.println(ConsoleColors.CYAN + "Available Courses:" + ConsoleColors.RESET);
        for (int i = 0; i < courses.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, courses.get(i));
        }
        
        int courseChoice = getIntInput("\nSelect course to add grades to (1-" + courses.size() + "): ", 1, courses.size());
        Course selectedCourse = courses.get(courseChoice - 1);
        
        System.out.printf("\nSelected course: %s\n", selectedCourse.getCourseCode());
        
        System.out.print("Enter student IDs separated by commas (e.g., 1001,1002,1003): ");
        String[] ids = scanner.nextLine().split(",");
        
        double grade = getDoubleInput("Enter grade to add to all selected students (0-100): ", 0, 100);
        
        int added = 0;
        int failed = 0;
        System.out.println("\n" + ConsoleColors.CYAN + "Processing grades..." + ConsoleColors.RESET);
        
        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr.trim());
                Student student = findStudentById(id);
                if (student != null) {
                    student.addCourseGrade(selectedCourse, grade);
                    added++;
                    
                    System.out.printf(ConsoleColors.GREEN + "✓ Added grade %.1f to %s (ID: %d) for course %s\n" + ConsoleColors.RESET,
                        grade, student.getName(), student.getId(), selectedCourse.getCourseCode());
                } else {
                    System.out.printf(ConsoleColors.YELLOW + "✗ Student ID %d not found\n" + ConsoleColors.RESET, id);
                    failed++;
                }
            } catch (NumberFormatException e) {
                System.out.println(ConsoleColors.RED + "✗ Invalid ID: " + idStr + ConsoleColors.RESET);
                failed++;
            }
        }
        
        System.out.println("\n" + ConsoleColors.CYAN + "=".repeat(40) + ConsoleColors.RESET);
        System.out.printf(ConsoleColors.GREEN + "\n[SUCCESS] Grades added to %d students in course %s.\n" + ConsoleColors.RESET, 
            added, selectedCourse.getCourseCode());
        
        if (failed > 0) {
            System.out.printf(ConsoleColors.YELLOW + "[WARNING] Failed to add grades to %d students.\n" + ConsoleColors.RESET, failed);
        }
        
        if (added > 0) {
            showCourseStatistics(selectedCourse);
        }
    }
    
    private void showCourseStatistics(Course course) {
        System.out.println("\n" + ConsoleColors.CYAN + "=== COURSE STATISTICS: " + course.getCourseCode() + " ===" + ConsoleColors.RESET);
        
        int studentsInCourse = 0;
        double totalAverage = 0;
        int studentsWithGrades = 0;
        
        for (Student student : students) {
            if (student.getCourseGrades().containsKey(course)) {
                studentsInCourse++;
                ArrayList<Double> grades = student.getCourseGrades().get(course);
                if (!grades.isEmpty()) {
                    double sum = 0;
                    for (double grade : grades) {
                        sum += grade;
                    }
                    double courseAvg = sum / grades.size();
                    totalAverage += courseAvg;
                    studentsWithGrades++;
                    
                    System.out.printf("  %s (ID: %d): %.2f average from %d assignments\n",
                        student.getName(), student.getId(), courseAvg, grades.size());
                }
            }
        }
        
        if (studentsWithGrades > 0) {
            double overallAvg = totalAverage / studentsWithGrades;
            System.out.printf("\nOverall course average: %.2f\n", overallAvg);
            System.out.printf("Students enrolled: %d\n", studentsInCourse);
            System.out.printf("Students with grades: %d\n", studentsWithGrades);
        }
    }
    
    private void saveDataToFile() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students to save!" + ConsoleColors.RESET);
            return;
        }
        
        String desktopPath = System.getProperty("user.home") + "\\Desktop\\";
        String csvFilename = desktopPath + "students.csv";
        String datFilename = desktopPath + "students.dat";
        
        System.out.println("Saving files to Desktop...");
        System.out.println("CSV: " + csvFilename);
        System.out.println("DAT: " + datFilename);
        
        try {
            FileHandler.exportToCSV(students, csvFilename);
            System.out.println(ConsoleColors.GREEN + "CSV saved to Desktop!" + ConsoleColors.RESET);
            
            FileHandler.saveToFile(students, datFilename);
            System.out.println(ConsoleColors.GREEN + "Data file saved to Desktop!" + ConsoleColors.RESET);
            
            File csvFile = new File(csvFilename);
            File datFile = new File(datFilename);
            System.out.println("\nFiles saved at:");
            System.out.println("CSV: " + csvFile.getAbsolutePath());
            System.out.println("DAT: " + datFile.getAbsolutePath());
            
            if (csvFile.exists() && datFile.exists()) {
                System.out.println("\nBoth files created successfully!");
                System.out.println("CSV size: " + csvFile.length() + " bytes");
                System.out.println("DAT size: " + datFile.length() + " bytes");
            }
            
        } catch (IOException e) {
            System.out.println(ConsoleColors.RED + "Error saving files: " + e.getMessage() + ConsoleColors.RESET);
            
            System.out.println("\nTrying to save to current folder instead...");
            try {
                FileHandler.exportToCSV(students, "students.csv");
                FileHandler.saveToFile(students, "students.dat");
                System.out.println(ConsoleColors.GREEN + "Files saved to current folder!" + ConsoleColors.RESET);
                System.out.println("Check the folder where your Java program is running.");
            } catch (IOException e2) {
                System.out.println(ConsoleColors.RED + "Failed to save anywhere!" + ConsoleColors.RESET);
            }
        }
    }
    
    private void showFileLocations() {
        FileHandler.showWhereFilesAreSaved();
    }
    
    private void viewStudentDetails() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        displayAllStudents();
        int studentId = getIntInput("\n" + ConsoleColors.CYAN + "Enter student ID to view details: " + ConsoleColors.RESET);
        
        Student student = findStudentById(studentId);
        if (student != null) {
            student.displayStudentInfo();
        } else {
            System.out.println(ConsoleColors.RED + "\n[ERROR] Student not found!" + ConsoleColors.RESET);
        }
    }
    
    private void displayAllStudents() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        System.out.println(ConsoleColors.CYAN + "\n==========================================================================================================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "|" + ConsoleColors.YELLOW_BOLD + "                                      ALL STUDENTS                                  " + ConsoleColors.CYAN + "|" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "|--------------------------------------------------------------------------------------------------------|" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "| ID       Name                                      Email                         Avg Grade   Letter   |" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "|--------------------------------------------------------------------------------------------------------|" + ConsoleColors.RESET);
        
        for (Student student : students) {
            double average = student.calculateAverage();
            String letterGrade = student.getLetterGrade();
            String avgDisplay = student.getGrades().isEmpty() ? "No grades" : String.format("%.2f", average);
            
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.RESET + " %-8d %-40s %-30s %-11s %-8s " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET,
                student.getId(),
                student.getName(),
                student.getEmail().isEmpty() ? "No email" : student.getEmail(),
                avgDisplay,
                student.getGrades().isEmpty() ? "-" : letterGrade);
        }
        System.out.println(ConsoleColors.CYAN + "==========================================================================================================" + ConsoleColors.RESET);
    }
    
    private void loadDataFromFile() {
        System.out.print(ConsoleColors.CYAN + "Enter filename to load (default: students.dat): " + ConsoleColors.RESET);
        String filename = scanner.nextLine();
        if (filename.isEmpty()) filename = "students.dat";
        
        try {
            ArrayList<Student> loadedStudents = FileHandler.loadFromFile(filename);
            this.students = loadedStudents;
            
            int maxId = loadedStudents.stream()
                .mapToInt(Student::getId)
                .max()
                .orElse(1000);
            nextId = maxId + 1;
            
            System.out.println(ConsoleColors.GREEN + "Data loaded successfully from " + filename + ConsoleColors.RESET);
            System.out.printf(ConsoleColors.YELLOW + "Loaded %d student(s)\n" + ConsoleColors.RESET, loadedStudents.size());
            
        } catch (FileNotFoundException e) {
            System.out.println(ConsoleColors.YELLOW + "File not found. Starting with empty database." + ConsoleColors.RESET);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println(ConsoleColors.RED + "Error loading data: " + e.getMessage() + ConsoleColors.RESET);
        }
    }
    
    private void viewClassSummary() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        System.out.println(ConsoleColors.CYAN + "\n==================================================================" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "|" + ConsoleColors.YELLOW_BOLD + "                    CLASS SUMMARY REPORT                    " + ConsoleColors.CYAN + "|" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN + "|----------------------------------------------------------------|" + ConsoleColors.RESET);
        System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.WHITE + " Total Students: %-47d " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, students.size());
        System.out.println(ConsoleColors.CYAN + "|----------------------------------------------------------------|" + ConsoleColors.RESET);
        
        double classTotal = 0;
        double highestClassGrade = 0;
        double lowestClassGrade = 100;
        int studentsWithGrades = 0;
        
        for (Student student : students) {
            if (!student.getGrades().isEmpty()) {
                double avg = student.calculateAverage();
                classTotal += avg;
                studentsWithGrades++;
                
                if (avg > highestClassGrade) highestClassGrade = avg;
                if (avg < lowestClassGrade) lowestClassGrade = avg;
            }
        }
        
        if (studentsWithGrades > 0) {
            double classAverage = classTotal / studentsWithGrades;
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Class Average: %-49.2f " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, classAverage);
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Highest Student Average: %-40.2f " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, highestClassGrade);
            System.out.printf(ConsoleColors.CYAN + "|" + ConsoleColors.GREEN + " Lowest Student Average: %-41.2f " + ConsoleColors.CYAN + "|\n" + ConsoleColors.RESET, lowestClassGrade);
        } else {
            System.out.println(ConsoleColors.CYAN + "|" + ConsoleColors.YELLOW + " No grades available for any student.                     " + ConsoleColors.CYAN + "|" + ConsoleColors.RESET);
        }
        
        System.out.println(ConsoleColors.CYAN + "==================================================================" + ConsoleColors.RESET);
    }
    
    private void removeStudent() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        displayAllStudents();
        int studentId = getIntInput("\n" + ConsoleColors.CYAN + "Enter student ID to remove: " + ConsoleColors.RESET);
        
        Student student = findStudentById(studentId);
        if (student != null) {
            students.remove(student);
            System.out.println(ConsoleColors.GREEN + "\n[SUCCESS] Student removed successfully!" + ConsoleColors.RESET);
        } else {
            System.out.println(ConsoleColors.RED + "\n[ERROR] Student not found!" + ConsoleColors.RESET);
        }
    }
    
    private void searchStudent() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        System.out.print("\n" + ConsoleColors.CYAN + "Search student by name, ID, or email: " + ConsoleColors.RESET);
        String query = scanner.nextLine();
        
        System.out.println(ConsoleColors.PURPLE + "\n" + "=".repeat(90) + ConsoleColors.RESET);
        System.out.println(ConsoleColors.YELLOW_BOLD + "                           SEARCH RESULTS" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE + "=".repeat(90) + ConsoleColors.RESET);
        
        boolean found = false;
        for (Student student : students) {
            if (String.valueOf(student.getId()).contains(query) || 
                student.getName().toLowerCase().contains(query.toLowerCase()) ||
                student.getEmail().toLowerCase().contains(query.toLowerCase())) {
                
                System.out.printf(ConsoleColors.GREEN + "ID: %-6d " + ConsoleColors.RESET + "| " +
                    ConsoleColors.CYAN + "Name: %-20s " + ConsoleColors.RESET + "| " +
                    ConsoleColors.YELLOW + "Email: %-25s " + ConsoleColors.RESET + "| " +
                    ConsoleColors.PURPLE + "Average: %6.2f " + ConsoleColors.RESET + "| " +
                    ConsoleColors.WHITE_BOLD + "Grade: %s\n" + ConsoleColors.RESET,
                    student.getId(),
                    student.getName(),
                    student.getEmail().isEmpty() ? "No email" : student.getEmail(),
                    student.calculateAverage(),
                    student.getLetterGrade());
                found = true;
            }
        }
        
        if (!found) {
            System.out.println(ConsoleColors.RED + "No students found matching: " + query + ConsoleColors.RESET);
        }
        System.out.println(ConsoleColors.PURPLE + "=".repeat(90) + ConsoleColors.RESET);
    }
    
    private void showAdvancedAnalytics() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        System.out.println("\n=== ADVANCED ANALYTICS ===");
        System.out.println("=".repeat(40));
        
        ArrayList<Double> allAverages = new ArrayList<>();
        for (Student s : students) {
            if (!s.getGrades().isEmpty()) {
                allAverages.add(s.calculateAverage());
            }
        }
        
        if (allAverages.isEmpty()) {
            System.out.println("No grade data available for analysis.");
            return;
        }
        
        Collections.sort(allAverages);
        
        double mean = allAverages.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double median = allAverages.size() % 2 == 0 ?
            (allAverages.get(allAverages.size()/2) + allAverages.get(allAverages.size()/2 - 1)) / 2 :
            allAverages.get(allAverages.size()/2);
        
        double variance = allAverages.stream()
            .mapToDouble(x -> Math.pow(x - mean, 2))
            .average().orElse(0);
        double stdDev = Math.sqrt(variance);
        
        System.out.printf("Mean Score: %.2f\n", mean);
        System.out.printf("Median Score: %.2f\n", median);
        System.out.printf("Standard Deviation: %.2f\n", stdDev);
        System.out.printf("Score Range: %.1f\n", 
            Collections.max(allAverages) - Collections.min(allAverages));
    }
    
    private void markAttendance() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        System.out.println("\n=== MARK ATTENDANCE ===");
        System.out.println("-".repeat(40));
        
        displayAllStudents();
        
        String date = LocalDate.now().toString();
        System.out.printf("Marking attendance for date: %s\n", date);
        System.out.println("Enter 'P' for Present, 'A' for Absent, or leave blank to skip");
        
        int marked = 0;
        for (Student student : students) {
            System.out.printf("Attendance for %s (ID: %d) [P/A/Enter to skip]: ", 
                student.getName(), student.getId());
            String input = scanner.nextLine().trim().toUpperCase();
            
            if (!input.isEmpty()) {
                if (input.equals("P") || input.equals("A")) {
                    student.markAttendance(date, input.equals("P"));
                    marked++;
                } else {
                    System.out.println(ConsoleColors.RED + "Invalid input. Skipping..." + ConsoleColors.RESET);
                }
            }
        }
        
        System.out.printf(ConsoleColors.GREEN + "\nAttendance marked for %d students.\n" + ConsoleColors.RESET, marked);
    }
    
    // FIXED: Grade Distribution Chart method
    private void showGradeDistributionChart() {
        if (students.isEmpty()) {
            System.out.println(ConsoleColors.YELLOW + "\n[WARNING] No students available." + ConsoleColors.RESET);
            return;
        }
        
        int[] gradeRanges = new int[5];
        
        for (Student student : students) {
            if (!student.getGrades().isEmpty()) {
                double avg = student.calculateAverage();
                if (avg >= 90) gradeRanges[0]++;
                else if (avg >= 80) gradeRanges[1]++;
                else if (avg >= 70) gradeRanges[2]++;
                else if (avg >= 60) gradeRanges[3]++;
                else gradeRanges[4]++;
            }
        }
        
        System.out.println("\n=== GRADE DISTRIBUTION CHART ===");
        System.out.println("=".repeat(40));
        
        String[] labels = {"A (90-100)", "B (80-89)", "C (70-79)", "D (60-69)", "F (0-59)"};
        String[] colors = {ConsoleColors.GREEN, ConsoleColors.BLUE, ConsoleColors.YELLOW, 
                       ConsoleColors.ORANGE, ConsoleColors.RED};
        
        int maxCount = Arrays.stream(gradeRanges).max().orElse(1);
        
        for (int i = 0; i < gradeRanges.length; i++) {
            int barLength = maxCount > 0 ? (gradeRanges[i] * 40 / maxCount) : 0;
            // FIXED: Corrected printf format - removed extra %s
            String bar = "█".repeat(Math.max(0, barLength));
            System.out.printf("%-12s %s[%s] %d students%s\n", 
                labels[i], 
                colors[i], 
                bar,
                gradeRanges[i],
                ConsoleColors.RESET);
        }
        
        int totalWithGrades = Arrays.stream(gradeRanges).sum();
        System.out.println("\n" + "=".repeat(40));
        System.out.printf("Total students with grades: %d/%d\n", totalWithGrades, students.size());
    }
    
    private void manageCourses() {
        System.out.println("\n=== COURSE MANAGEMENT ===");
        System.out.println("=".repeat(40));
        System.out.println("1. View All Courses");
        System.out.println("2. Add New Course");
        System.out.println("3. Remove Course");
        System.out.println("4. Back to Main Menu");
        
        int choice = getIntInput("Enter your choice: ", 1, 4);
        
        switch (choice) {
            case 1:
                viewAllCourses();
                break;
            case 2:
                addNewCourse();
                break;
            case 3:
                removeCourse();
                break;
            case 4:
                return;
        }
    }
    
    private void viewAllCourses() {
        System.out.println("\n=== AVAILABLE COURSES ===");
        System.out.println("=".repeat(40));
        
        if (courses.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }
        
        for (int i = 0; i < courses.size(); i++) {
            System.out.printf("%d. %s\n", i + 1, courses.get(i));
        }
    }
    
    private void addNewCourse() {
        System.out.print(ConsoleColors.CYAN + "Enter course code: " + ConsoleColors.RESET);
        String code = scanner.nextLine();
        
        System.out.print(ConsoleColors.CYAN + "Enter course name: " + ConsoleColors.RESET);
        String name = scanner.nextLine();
        
        System.out.print(ConsoleColors.CYAN + "Enter instructor name: " + ConsoleColors.RESET);
        String instructor = scanner.nextLine();
        
        int credits = getIntInput("Enter number of credits: ", 1, 6);
        
        Course newCourse = new Course(code, name, instructor, credits);
        courses.add(newCourse);
        
        System.out.println(ConsoleColors.GREEN + "Course added successfully!" + ConsoleColors.RESET);
    }
    
    private void removeCourse() {
        viewAllCourses();
        if (courses.isEmpty()) return;
        
        int courseIndex = getIntInput("Enter course number to remove: ", 1, courses.size()) - 1;
        Course removedCourse = courses.remove(courseIndex);
        
        System.out.printf(ConsoleColors.GREEN + "Course '%s' removed successfully!\n" + ConsoleColors.RESET, 
            removedCourse.getCourseName());
    }
    
    private Student findStudentById(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }
    
    private int getIntInput(String message) {
        while (true) {
            try {
                System.out.print(ConsoleColors.CYAN + message + ConsoleColors.RESET);
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println(ConsoleColors.RED + "Invalid input! Please enter a valid number." + ConsoleColors.RESET);
            }
        }
    }
    
    private int getIntInput(String message, int min, int max) {
        while (true) {
            int value = getIntInput(message);
            if (value >= min && value <= max) {
                return value;
            } else {
                System.out.printf(ConsoleColors.RED + "Please enter a value between %d and %d.\n" + ConsoleColors.RESET, min, max);
            }
        }
    }
    
    private double getDoubleInput(String message, double min, double max) {
        while (true) {
            try {
                System.out.print(ConsoleColors.CYAN + message + ConsoleColors.RESET);
                double value = Double.parseDouble(scanner.nextLine());
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.printf(ConsoleColors.RED + "Please enter a value between %.1f and %.1f.\n" + ConsoleColors.RESET, min, max);
                }
            } catch (NumberFormatException e) {
                System.out.println(ConsoleColors.RED + "Invalid input! Please enter a valid number." + ConsoleColors.RESET);
            }
        }
    }
    
    public static void main(String[] args) {
        StudentGradeTracker tracker = new StudentGradeTracker();
        tracker.run();
    }
}