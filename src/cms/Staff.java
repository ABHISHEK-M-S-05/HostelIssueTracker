package cms;

import java.util.*;

public class Staff {

    private String username;
    private ComplaintManager manager;

    // Hardcoded staff accounts (username → password)
    private static final Map<String, String> staffAccounts = new HashMap<>();
    static {
        staffAccounts.put("staff1", "s1");
        staffAccounts.put("staff2", "s2");
        staffAccounts.put("staff3", "s3");
    }

    // Constructor
    public Staff(String username, ComplaintManager manager) {
        this.username = username;
        this.manager = manager;
    }

    public String getUsername() {
        return username;
    }

    // Static authentication method
    public static Staff authenticate(String username, String password, ComplaintManager manager) {
        if (staffAccounts.containsKey(username) && staffAccounts.get(username).equals(password)) {
            return new Staff(username, manager);
        }
        return null;
    }

    // Return the hardcoded staff list
    public static List<String> getStaffList() {
        return new ArrayList<>(staffAccounts.keySet());
    }

    // Staff menu
    public void staffMenu() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== STAFF MENU (" + username + ") =====");
            System.out.println("1. View My Complaints");
            System.out.println("2. Update Complaint Status");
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
                    manager.viewComplaintsForStaff(username);
                    break;

                case 2:
                    System.out.print("Enter Complaint ID to update: ");
                    int id = -1;
                    try {
                        id = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid Complaint ID.");
                        continue;
                    }

                    System.out.print("Enter new status (Pending / In-Progress / Resolved): ");
                    String status = sc.nextLine().trim();
                    manager.updateStatusForStaff(id, username, status);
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
