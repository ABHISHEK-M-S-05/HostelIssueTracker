package cms;

import java.util.List;
import java.util.Scanner;

public class Admin {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private ComplaintManager manager;

    // Constructor
    public Admin(ComplaintManager manager) {
        this.manager = manager;
    }

    // Static authentication method
    public static boolean authenticate(String username, String password) {
        return username.equals(ADMIN_USERNAME) && password.equals(ADMIN_PASSWORD);
    }

    // Admin menu
    public void adminMenu() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. View All Complaints");
            System.out.println("2. View Grouped Complaints");
            System.out.println("3. View Staff Workload");
            System.out.println("4. Logout");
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
                    manager.viewAllComplaints();
                    break;

                case 2:
                    manager.viewGroupedComplaints();
                    break;

                case 3:
                    viewStaffWorkload();
                    break;

                case 4:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // View staff workload (number of pending/in-progress complaints per staff)
    private void viewStaffWorkload() {
        List<String> staffList = Staff.getStaffList();
        System.out.println("\n--- STAFF WORKLOAD ---");

        for (String staff : staffList) {
            int count = manager.countPendingComplaintsForStaff(staff);
            System.out.println("Staff: " + staff + " | Pending/In-Progress Complaints: " + count);
        }
    }
}
