import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

// ================= INTERFACE =================
interface AttendanceActions {
    void markAttendance() throws InvalidNameException;
    void displayDetails();
}

// ================= CUSTOM EXCEPTION =================
class InvalidNameException extends Exception {
    public InvalidNameException(String message) {
        super(message);
    }
}

// ================= BASE CLASS (INHERITANCE) =================
class Person {
    private String name;

    public Person(String name) throws InvalidNameException {
        setName(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidNameException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidNameException("Name cannot be empty!");
        }
        this.name = name;
    }
}

// ================= CHILD CLASS =================
class Student extends Person implements AttendanceActions {

    private static AtomicInteger counter = new AtomicInteger(loadLastID());
    private int id;
    private String date;

    public Student(String name) throws InvalidNameException {
        super(name);
        this.id = generateID();
        this.date = LocalDate.now().toString();
    }

    // MULTITHREAD SAFE ID GENERATOR
    private synchronized int generateID() {
        return counter.incrementAndGet();
    }

    public int getId() {
        return id;
    }

    public String getDate() {
        return date;
    }

    // POLYMORPHISM (METHOD OVERRIDING)
    @Override
    public void markAttendance() {
        saveToFile();
        System.out.println("Attendance Marked Successfully!");
    }

    // METHOD OVERLOADING
    public void markAttendance(String status) {
        saveToFile(status);
        System.out.println("Attendance Marked as: " + status);
    }

    @Override
    public void displayDetails() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + getName());
        System.out.println("Date: " + date);
    }

    // FILE HANDLING
    private void saveToFile() {
        saveToFile("Present");
    }

    private void saveToFile(String status) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("attendance.txt", true))) {
            bw.write(id + "," + getName() + "," + date + "," + status);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving data!");
        }
    }

    // LOAD LAST ID FROM FILE
    private static int loadLastID() {
        int lastId = 1000;
        try (BufferedReader br = new BufferedReader(new FileReader("attendance.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                lastId = Integer.parseInt(data[0]);
            }
        } catch (Exception e) {
            // File may not exist first time
        }
        return lastId;
    }
}

// ================= THREAD CLASS =================
class AttendanceThread extends Thread {
    private Student student;

    public AttendanceThread(Student student) {
        this.student = student;
    }

    @Override
    public void run() {
        student.markAttendance();
    }
}

// ================= MAIN CLASS =================
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Attendance Management System =====");
            System.out.println("1. Mark Attendance");
            System.out.println("2. Exit");
            System.out.print("Choose Option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    try {
                        System.out.print("Enter Student Name: ");
                        String name = sc.nextLine();

                        Student student = new Student(name);

                        System.out.print("Enter Status (Present/Absent): ");
                        String status = sc.nextLine();

                        // MULTITHREADING USED
                        AttendanceThread thread = new AttendanceThread(student);
                        thread.start();
                        thread.join();

                        // Method overloading
                        student.markAttendance(status);

                        student.displayDetails();

                    } catch (InvalidNameException e) {
                        System.out.println("Error: " + e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Unexpected Error Occurred!");
                    }
                    break;

                case 2:
                    System.out.println("Exiting System...");
                    sc.close();
                    System.exit(0);

                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }
}
