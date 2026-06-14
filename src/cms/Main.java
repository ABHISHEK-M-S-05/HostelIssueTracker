package cms;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ComplaintManager manager = new ComplaintManager();

        while (true) {
            System.out.println("\n===== HOSTEL ISSUE TRACKER =====");
            System.out.println("1. Student Login");
            System.out.println("2. Staff Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter Student ID: ");
                    String sid = sc.nextLine().trim();
                    studentMenu(sid, manager);
                    break;

                case 2:
                    System.out.print("Enter Staff Username: ");
                    String staffUser = sc.nextLine().trim();
                    System.out.print("Enter Staff Password: ");
                    String staffPass = sc.nextLine().trim();

                    // Staff.authenticate should return a Staff object or null
                    Staff staff = Staff.authenticate(staffUser, staffPass, manager);
                    if (staff != null) {
                        System.out.println("Staff login successful. Welcome, " + staffUser + "!");
                        staff.staffMenu();
                    } else {
                        System.out.println("Invalid staff credentials.");
                    }
                    break;

                case 3:
                    System.out.print("Enter Admin Username: ");
                    String adminUser = sc.nextLine().trim();
                    System.out.print("Enter Admin Password: ");
                    String adminPass = sc.nextLine().trim();

                    if (Admin.authenticate(adminUser, adminPass)) {
                        Admin admin = new Admin(manager);
                        System.out.println("Admin login successful. Welcome, " + adminUser + "!");
                        admin.adminMenu();
                    } else {
                        System.out.println("Invalid admin credentials.");
                    }
                    break;

                case 4:
                    System.out.println("Exiting system... Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ================= STUDENT MENU ====================
    public static void studentMenu(String studentId, ComplaintManager manager) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== STUDENT MENU =====");
            System.out.println("1. File a Complaint");
            System.out.println("2. View My Complaints");
            System.out.println("3. Logout");
            System.out.print("Enter choice: ");

            int choice = -1;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter Room No: ");
                    String room = sc.nextLine().trim();

                    System.out.print("Enter Category (Electrical / Plumbing / Cleaning / Other): ");
                    String cat = sc.nextLine().trim();

                    System.out.print("Enter Description: ");
                    String desc = sc.nextLine().trim();

                    manager.addComplaint(studentId, room, cat, desc);
                    break;

                case 2:
                    manager.viewStudentComplaints(studentId);
                    break;

                case 3:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
