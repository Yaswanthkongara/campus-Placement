package com.codegnan.app.cpms;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;
import java.util.HashSet;
import java.util.Locale;

public class MainProgram {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Connection dbConnection = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            dbConnection = DriverManager.getConnection("jdbc:mysql://localhost:3306/campus_placement_db","root", "Yash#2116");

            System.out.println("==========================================");
            System.out.println("   CAMPUS PLACEMENT MANAGEMENT SYSTEM");
            System.out.println("==========================================");
            System.out.println("Database connected successfully!");

            int choice;

            do {
                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Register Student");
                System.out.println("2. Admin Menu");
                System.out.println("3. Student Menu");
                System.out.println("0. Exit");

                choice = readInt(sc, "Enter your choice: ");

                try {
                    switch (choice) {
                    case 1:
                        registerStudent(sc, dbConnection);
                        break;

                    case 2:
                        adminMenu(sc, dbConnection);
                        break;

                    case 3:
                        studentMenu(sc, dbConnection);
                        break;

                    case 0:
                        System.out.println("Thank you for using CPMS!");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                    }
                } catch (SQLException exception) {
                    System.out.println("Database error: "
                            + exception.getMessage());
                }

            } while (choice != 0);

        } catch (ClassNotFoundException exception) {
            exception.printStackTrace();

        } catch (SQLException exception) {
            System.out.println("Database connection failed!");
            exception.printStackTrace();

        } finally {
            try {
                if (dbConnection != null) {
                    dbConnection.close();
                }
            } catch (SQLException exception) {
                exception.printStackTrace();
            }

            sc.close();
        }
    }

    // Read integer input

    static int readInt(Scanner sc, String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    // Student Registration

    static void registerStudent(Scanner sc, Connection dbConnection)
            throws SQLException {

        System.out.println("\n===== STUDENT REGISTRATION =====");

        System.out.print("Enter student name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter department: ");
        String department = sc.nextLine().trim();

        if (name.isEmpty() || department.isEmpty()) {
            System.out.println("Name and department cannot be empty.");
            return;
        }

        int[] marks = new int[6];
        int total = 0;

        for (int i = 0; i < 6; i++) {

            do {
                marks[i] = readInt(sc,
                        "Enter semester " + (i + 1) + " percentage: ");

                if (marks[i] < 0 || marks[i] > 100) {
                    System.out.println(
                            "Percentage must be between 0 and 100.");
                }

            } while (marks[i] < 0 || marks[i] > 100);

            total += marks[i];
        }

        System.out.printf("Average percentage: %.2f%n", total / 6.0);

        System.out.print("Enter skills separated by commas: ");

        String[] skillInput = sc.nextLine().split(",");

        HashSet<String> skills = new HashSet<String>();

        for (String skill : skillInput) {
            skill = skill.trim().toUpperCase(Locale.ROOT);

            if (!skill.isEmpty()) {
                skills.add(skill);
            }
        }

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        dbConnection.setAutoCommit(false);

        try {
            String sqlQuery = "INSERT INTO students";
            sqlQuery += "(student_name, department) VALUES (?, ?)";

            dbStatement = dbConnection.prepareStatement(
                    sqlQuery, Statement.RETURN_GENERATED_KEYS);

            dbStatement.setString(1, name);
            dbStatement.setString(2, department);

            dbStatement.executeUpdate();

            dbResultSet = dbStatement.getGeneratedKeys();

            if (!dbResultSet.next()) {
                throw new SQLException("Student ID was not generated.");
            }

            int studentId = dbResultSet.getInt(1);

            dbResultSet.close();
            dbResultSet = null;

            dbStatement.close();
            dbStatement = null;

            // Insert semester marks

            sqlQuery = "INSERT INTO student_semester_marks";
            sqlQuery += "(student_id, semester_no, percentage)";
            sqlQuery += " VALUES (?, ?, ?)";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            for (int i = 0; i < 6; i++) {

                dbStatement.setInt(1, studentId);
                dbStatement.setInt(2, i + 1);
                dbStatement.setInt(3, marks[i]);

                dbStatement.executeUpdate();
            }

            dbStatement.close();
            dbStatement = null;

            // Insert student skills

            sqlQuery = "INSERT INTO student_skills";
            sqlQuery += "(student_id, skill_name) VALUES (?, ?)";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            for (String skill : skills) {

                dbStatement.setInt(1, studentId);
                dbStatement.setString(2, skill);

                dbStatement.executeUpdate();
            }

            dbConnection.commit();

            System.out.println("Student registered successfully!");
            System.out.println("Student ID: " + studentId);
            System.out.println("Name: " + name);
            System.out.println("Department: " + department);
            System.out.println("Skills: " + skills);

        } catch (SQLException exception) {

            try {
                dbConnection.rollback();

            } catch (SQLException rollbackException) {
                dbConnection.close();
                throw rollbackException;
            }

            System.out.println(
                    "Registration failed. No student details were saved.");

            throw exception;

        } finally {

            closeResources(dbResultSet, dbStatement);

            if (!dbConnection.isClosed()) {
                dbConnection.setAutoCommit(true);
            }
        }
    }

    // Admin Menu

    static void adminMenu(Scanner sc, Connection dbConnection) {

        int choice;

        do {
            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. View All Students");
            System.out.println("2. Add a Job");
            System.out.println("3. View All Jobs");
            System.out.println("4. View All Applications");
            System.out.println("5. Update Application Status");
            System.out.println("6. View Reports");
            System.out.println("0. Back to Main Menu");

            choice = readInt(sc, "Enter your choice: ");

            try {

                switch (choice) {

                case 1:
                    viewAllStudents(dbConnection);
                    break;

                case 2:
                    addJob(sc, dbConnection);
                    break;

                case 3:
                    viewJobs(dbConnection);
                    break;

                case 4:
                    viewApplications(dbConnection, 0);
                    break;

                case 5:
                    updateStatus(sc, dbConnection);
                    break;

                case 6:
                    viewReports(dbConnection);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Invalid choice.");
                }

            } catch (SQLException exception) {
                System.out.println("Database error: "
                        + exception.getMessage());
            }

        } while (choice != 0);
    }

    // View All Students

    static void viewAllStudents(Connection dbConnection)
            throws SQLException {

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            String sqlQuery = "SELECT student_id, student_name, department";
            sqlQuery += " FROM students ORDER BY student_id";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbResultSet = dbStatement.executeQuery();

            boolean found = false;

            while (dbResultSet.next()) {

                found = true;

                int studentId = dbResultSet.getInt("student_id");

                System.out.println("\nStudent ID: " + studentId);

                System.out.println("Name: "
                        + dbResultSet.getString("student_name"));

                System.out.println("Department: "
                        + dbResultSet.getString("department"));

                viewMarksAndSkills(dbConnection, studentId);

                System.out.println("-----------------------------");
            }

            if (!found) {
                System.out.println("No students found.");
            }

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // View Semester Marks and Skills

    static void viewMarksAndSkills(Connection dbConnection, int studentId)
            throws SQLException {

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            String sqlQuery = "SELECT semester_no, percentage";
            sqlQuery += " FROM student_semester_marks";
            sqlQuery += " WHERE student_id = ? ORDER BY semester_no";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbStatement.setInt(1, studentId);

            dbResultSet = dbStatement.executeQuery();

            int total = 0;
            int count = 0;

            while (dbResultSet.next()) {

                int mark = dbResultSet.getInt("percentage");

                System.out.println("Semester "
                        + dbResultSet.getInt("semester_no")
                        + ": " + mark);

                total += mark;
                count++;
            }

            if (count > 0) {

                System.out.printf("Average percentage: %.2f%n",
                        (double) total / count);
            }

            dbResultSet.close();
            dbResultSet = null;

            dbStatement.close();
            dbStatement = null;

            // Display Skills

            sqlQuery = "SELECT skill_name FROM student_skills";
            sqlQuery += " WHERE student_id = ?";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbStatement.setInt(1, studentId);

            dbResultSet = dbStatement.executeQuery();

            System.out.print("Skills: ");

            boolean found = false;

            while (dbResultSet.next()) {

                found = true;

                System.out.print(
                        dbResultSet.getString("skill_name") + " ");
            }

            if (!found) {
                System.out.print("No skills added");
            }

            System.out.println();

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // Add a Job

    static void addJob(Scanner sc, Connection dbConnection)
            throws SQLException {

        System.out.print("Enter company name: ");
        String company = sc.nextLine().trim();

        System.out.print("Enter job title: ");
        String jobTitle = sc.nextLine().trim();

        if (company.isEmpty() || jobTitle.isEmpty()) {
            System.out.println("Company and job title cannot be empty.");
            return;
        }

        double minPercentage;

        while (true) {

            System.out.print("Enter minimum percentage: ");

            try {
                minPercentage = Double.parseDouble(sc.nextLine().trim());

                if (minPercentage >= 0 && minPercentage <= 100) {
                    break;
                }

            } catch (NumberFormatException exception) {
                // Ask for a valid percentage again
            }

            System.out.println(
                    "Enter a valid percentage between 0 and 100.");
        }

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            String sqlQuery = "INSERT INTO jobs";
            sqlQuery += "(company_name, job_title, min_percentage)";
            sqlQuery += " VALUES (?, ?, ?)";

            dbStatement = dbConnection.prepareStatement(
                    sqlQuery, Statement.RETURN_GENERATED_KEYS);

            dbStatement.setString(1, company);
            dbStatement.setString(2, jobTitle);
            dbStatement.setDouble(3, minPercentage);

            dbStatement.executeUpdate();

            System.out.println("Job added successfully!");

            dbResultSet = dbStatement.getGeneratedKeys();

            if (dbResultSet.next()) {
                System.out.println("Job ID: " + dbResultSet.getInt(1));
            }

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // View All Jobs

    static void viewJobs(Connection dbConnection)
            throws SQLException {

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            String sqlQuery = "SELECT job_id, company_name, job_title,";
            sqlQuery += " min_percentage FROM jobs ORDER BY job_id";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbResultSet = dbStatement.executeQuery();

            boolean found = false;

            while (dbResultSet.next()) {

                found = true;

                System.out.println("\nJob ID: "
                        + dbResultSet.getInt("job_id"));

                System.out.println("Company: "
                        + dbResultSet.getString("company_name"));

                System.out.println("Job Title: "
                        + dbResultSet.getString("job_title"));

                System.out.println("Minimum Percentage: "
                        + dbResultSet.getDouble("min_percentage"));

                System.out.println("-----------------------------");
            }

            if (!found) {
                System.out.println("No jobs found.");
            }

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // View Applications

    static void viewApplications(Connection dbConnection, int studentId)
            throws SQLException {

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            String sqlQuery = "SELECT a.application_id, a.student_id,";
            sqlQuery += " s.student_name, a.job_id,";
            sqlQuery += " j.company_name, j.job_title, a.application_status";
            sqlQuery += " FROM job_applications AS a";
            sqlQuery += " INNER JOIN students AS s";
            sqlQuery += " ON a.student_id = s.student_id";
            sqlQuery += " INNER JOIN jobs AS j";
            sqlQuery += " ON a.job_id = j.job_id";

            if (studentId != 0) {
                sqlQuery += " WHERE a.student_id = ?";
            }

            sqlQuery += " ORDER BY a.application_id";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            if (studentId != 0) {
                dbStatement.setInt(1, studentId);
            }

            dbResultSet = dbStatement.executeQuery();

            boolean found = false;

            while (dbResultSet.next()) {

                found = true;

                System.out.println("\nApplication ID: "
                        + dbResultSet.getInt("application_id"));

                if (studentId == 0) {

                    System.out.println("Student ID: "
                            + dbResultSet.getInt("student_id"));

                    System.out.println("Student Name: "
                            + dbResultSet.getString("student_name"));

                    System.out.println("Job ID: "
                            + dbResultSet.getInt("job_id"));
                }

                System.out.println("Company: "
                        + dbResultSet.getString("company_name"));

                System.out.println("Job Title: "
                        + dbResultSet.getString("job_title"));

                System.out.println("Status: "
                        + dbResultSet.getString("application_status"));

                System.out.println("-----------------------------");
            }

            if (!found) {
                System.out.println("No applications found.");
            }

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // Update Application Status

    static void updateStatus(Scanner sc, Connection dbConnection)
            throws SQLException {

        int applicationId = readInt(sc, "Enter application ID: ");

        System.out.println("1. SELECTED");
        System.out.println("2. REJECTED");

        int choice = readInt(sc, "Choose new status: ");

        String status;

        if (choice == 1) {
            status = "SELECTED";

        } else if (choice == 2) {
            status = "REJECTED";

        } else {
            System.out.println("Invalid status choice.");
            return;
        }

        PreparedStatement dbStatement = null;

        try {

            String sqlQuery = "UPDATE job_applications";
            sqlQuery += " SET application_status = ?";
            sqlQuery += " WHERE application_id = ?";
            sqlQuery += " AND application_status = 'PENDING'";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbStatement.setString(1, status);
            dbStatement.setInt(2, applicationId);

            int rows = dbStatement.executeUpdate();

            if (rows == 1) {
                System.out.println(
                        "Application status updated successfully!");

            } else {
                System.out.println(
                        "Application not found or already decided.");
            }

        } finally {
            closeResources(null, dbStatement);
        }
    }

    // View Placement Reports

    static void viewReports(Connection dbConnection)
            throws SQLException {

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            String sqlQuery = "SELECT";
            sqlQuery += " (SELECT COUNT(*) FROM students) AS total_students,";
            sqlQuery += " (SELECT COUNT(*) FROM jobs) AS total_jobs,";
            sqlQuery += " (SELECT COUNT(*) FROM job_applications)";
            sqlQuery += " AS total_applications";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbResultSet = dbStatement.executeQuery();

            if (dbResultSet.next()) {

                System.out.println("Total Students: "
                        + dbResultSet.getInt("total_students"));

                System.out.println("Total Jobs: "
                        + dbResultSet.getInt("total_jobs"));

                System.out.println("Total Applications: "
                        + dbResultSet.getInt("total_applications"));
            }

            dbResultSet.close();
            dbResultSet = null;

            dbStatement.close();
            dbStatement = null;

            sqlQuery = "SELECT application_status, COUNT(*) AS total";
            sqlQuery += " FROM job_applications";
            sqlQuery += " GROUP BY application_status";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbResultSet = dbStatement.executeQuery();

            int pending = 0;
            int selected = 0;
            int rejected = 0;

            while (dbResultSet.next()) {

                String status = dbResultSet.getString("application_status");

                int total = dbResultSet.getInt("total");

                if (status.equals("PENDING")) {
                    pending = total;

                } else if (status.equals("SELECTED")) {
                    selected = total;

                } else if (status.equals("REJECTED")) {
                    rejected = total;
                }
            }

            System.out.println("Pending: " + pending);
            System.out.println("Selected: " + selected);
            System.out.println("Rejected: " + rejected);

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // Student Menu

    static void studentMenu(Scanner sc, Connection dbConnection)
            throws SQLException {

        int studentId = readInt(sc, "Enter your student ID: ");

        if (studentId <= 0 ||
                !viewProfile(dbConnection, studentId, false)) {

            System.out.println("Student not found.");
            return;
        }

        int choice;

        do {

            System.out.println("\n========== STUDENT MENU ==========");
            System.out.println("1. View My Profile");
            System.out.println("2. View Available Jobs");
            System.out.println("3. Apply for a Job");
            System.out.println("4. View My Applications");
            System.out.println("0. Back to Main Menu");

            choice = readInt(sc, "Enter your choice: ");

            try {

                switch (choice) {

                case 1:
                    viewProfile(dbConnection, studentId, true);
                    break;

                case 2:
                    viewJobs(dbConnection);
                    break;

                case 3:
                    applyJob(sc, dbConnection, studentId);
                    break;

                case 4:
                    viewApplications(dbConnection, studentId);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Invalid choice.");
                }

            } catch (SQLException exception) {

                System.out.println("Database error: "
                        + exception.getMessage());
            }

        } while (choice != 0);
    }

    // View Student Profile

    static boolean viewProfile(Connection dbConnection,
            int studentId, boolean display) throws SQLException {

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            String sqlQuery = "SELECT student_name, department";
            sqlQuery += " FROM students WHERE student_id = ?";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbStatement.setInt(1, studentId);

            dbResultSet = dbStatement.executeQuery();

            if (!dbResultSet.next()) {
                return false;
            }

            if (display) {

                System.out.println("Student ID: " + studentId);

                System.out.println("Name: "
                        + dbResultSet.getString("student_name"));

                System.out.println("Department: "
                        + dbResultSet.getString("department"));

                viewMarksAndSkills(dbConnection, studentId);
            }

            return true;

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // Apply for a Job

    static void applyJob(Scanner sc, Connection dbConnection,
            int studentId) throws SQLException {

        int jobId = readInt(sc, "Enter job ID: ");

        if (jobId <= 0) {
            System.out.println("Invalid job ID.");
            return;
        }

        PreparedStatement dbStatement = null;
        ResultSet dbResultSet = null;

        try {

            // Calculate student average

            String sqlQuery = "SELECT AVG(percentage) AS average,";
            sqlQuery += " COUNT(*) AS semesters";
            sqlQuery += " FROM student_semester_marks";
            sqlQuery += " WHERE student_id = ?";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbStatement.setInt(1, studentId);

            dbResultSet = dbStatement.executeQuery();

            if (!dbResultSet.next() ||
                    dbResultSet.getInt("semesters") != 6) {

                System.out.println("All six semester marks are required.");
                return;
            }

            double average = dbResultSet.getDouble("average");

            dbResultSet.close();
            dbResultSet = null;

            dbStatement.close();
            dbStatement = null;

            // Check job eligibility

            sqlQuery = "SELECT min_percentage FROM jobs";
            sqlQuery += " WHERE job_id = ?";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbStatement.setInt(1, jobId);

            dbResultSet = dbStatement.executeQuery();

            if (!dbResultSet.next()) {
                System.out.println("Job not found.");
                return;
            }

            double minPercentage =
                    dbResultSet.getDouble("min_percentage");

            System.out.printf("Your average: %.2f%%%n", average);

            System.out.printf("Required average: %.2f%%%n",
                    minPercentage);

            if (average < minPercentage) {

                System.out.println("You are not eligible for this job.");
                return;
            }

            dbResultSet.close();
            dbResultSet = null;

            dbStatement.close();
            dbStatement = null;

            // Check duplicate application

            sqlQuery = "SELECT application_id FROM job_applications";
            sqlQuery += " WHERE student_id = ? AND job_id = ?";

            dbStatement = dbConnection.prepareStatement(sqlQuery);

            dbStatement.setInt(1, studentId);
            dbStatement.setInt(2, jobId);

            dbResultSet = dbStatement.executeQuery();

            if (dbResultSet.next()) {

                System.out.println(
                        "You have already applied for this job.");
                return;
            }

            dbResultSet.close();
            dbResultSet = null;

            dbStatement.close();
            dbStatement = null;

            // Insert application

            sqlQuery = "INSERT INTO job_applications";
            sqlQuery += "(student_id, job_id, application_status)";
            sqlQuery += " VALUES (?, ?, 'PENDING')";

            dbStatement = dbConnection.prepareStatement(
                    sqlQuery, Statement.RETURN_GENERATED_KEYS);

            dbStatement.setInt(1, studentId);
            dbStatement.setInt(2, jobId);

            dbStatement.executeUpdate();

            System.out.println("Application submitted successfully!");

            dbResultSet = dbStatement.getGeneratedKeys();

            if (dbResultSet.next()) {

                System.out.println("Application ID: "
                        + dbResultSet.getInt(1));
            }

            System.out.println("Application Status: PENDING");

        } finally {
            closeResources(dbResultSet, dbStatement);
        }
    }

    // Close Database Resources

    static void closeResources(ResultSet dbResultSet,
            PreparedStatement dbStatement) {

        try {

            if (dbResultSet != null) {
                dbResultSet.close();
            }

        } catch (SQLException exception) {
            exception.printStackTrace();
        }

        try {

            if (dbStatement != null) {
                dbStatement.close();
            }

        } catch (SQLException exception) {
            exception.printStackTrace();
        }
    }
}