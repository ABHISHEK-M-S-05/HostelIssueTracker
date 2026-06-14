package cms;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class ComplaintManager {

    private static final String FILE_NAME = "complaints.txt";

    public ComplaintManager() {
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) file.createNewFile();
        } catch (IOException e) {
            System.out.println("Error initializing complaint file: " + e.getMessage());
        }
    }

    // ------------------- Add Complaint -------------------
    public void addComplaint(String studentId, String roomNo, String category, String description) {
        int id = getNextComplaintId();
        String severity = Complaint.predictSeverity(description);
        String assignedStaff = assignStaff();

        Complaint complaint = new Complaint(id, studentId, roomNo, category, description, "Pending", severity, assignedStaff);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
            bw.write(complaint.toString());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error writing complaint: " + e.getMessage());
        }

        System.out.println("\nComplaint filed successfully!");
        System.out.println("Complaint ID: " + id + " | Severity: " + severity + " | Assigned Staff: " + assignedStaff);
    }

    // ------------------- Generate Next Complaint ID -------------------
    private int getNextComplaintId() {
        int maxId = 0;
        List<Complaint> complaints = getAllComplaints();
        for (Complaint c : complaints) {
            if (c.getComplaintId() > maxId) maxId = c.getComplaintId();
        }
        return maxId + 1;
    }

    // ------------------- Get All Complaints -------------------
    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                Complaint c = Complaint.fromString(line);
                if (c != null) list.add(c);
            }
        } catch (IOException e) {
            System.out.println("Error reading complaints: " + e.getMessage());
        }
        return list;
    }

    // ------------------- Assign Staff (least pending) -------------------
    private String assignStaff() {
        List<String> staffList = Staff.getStaffList();
        Map<String, Integer> pendingCount = new HashMap<>();
        for (String staff : staffList) pendingCount.put(staff, 0);

        for (Complaint c : getAllComplaints()) {
            if (c.getStatus().equals("Pending") || c.getStatus().equals("In-Progress")) {
                String staff = c.getAssignedStaff();
                pendingCount.put(staff, pendingCount.getOrDefault(staff, 0) + 1);
            }
        }

        return pendingCount.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .get()
                .getKey();
    }

    // ------------------- View Student Complaints -------------------
    public void viewStudentComplaints(String studentId) {
        List<Complaint> list = getAllComplaints().stream()
                .filter(c -> c.getStudentId().equals(studentId))
                .collect(Collectors.toList());

        if (list.isEmpty()) {
            System.out.println("No complaints found.");
            return;
        }

        System.out.println("\n--- Your Complaints ---");
        for (Complaint c : list) {
            displayComplaint(c);
        }
    }

    // ------------------- View All Complaints (Admin) -------------------
    public void viewAllComplaints() {
        List<Complaint> list = getAllComplaints();

        if (list.isEmpty()) {
            System.out.println("No complaints found.");
            return;
        }

        System.out.println("\n--- All Complaints ---");
        for (Complaint c : list) displayComplaint(c);
    }

    // ------------------- View Complaints For Specific Staff -------------------
    public void viewComplaintsForStaff(String staffUsername) {
        List<Complaint> list = getAllComplaints().stream()
                .filter(c -> c.getAssignedStaff().equals(staffUsername))
                .collect(Collectors.toList());

        if (list.isEmpty()) {
            System.out.println("No complaints assigned to you.");
            return;
        }

        System.out.println("\n--- Complaints Assigned to You ---");
        for (Complaint c : list) displayComplaint(c);
    }

    // ------------------- Update Status For Staff -------------------
    public void updateStatusForStaff(int complaintId, String staffUsername, String newStatus) {
        List<Complaint> list = getAllComplaints();
        boolean updated = false;

        for (Complaint c : list) {
            if (c.getComplaintId() == complaintId && c.getAssignedStaff().equals(staffUsername)) {
                c.setStatus(newStatus);
                updated = true;
                break;
            }
        }

        if (!updated) {
            System.out.println("Complaint not found or not assigned to you.");
            return;
        }

        saveAllComplaints(list);
        System.out.println("Status updated successfully.");
    }

    // ------------------- Count Pending Complaints for Staff -------------------
    public int countPendingComplaintsForStaff(String staffUsername) {
        return (int) getAllComplaints().stream()
                .filter(c -> c.getAssignedStaff().equals(staffUsername)
                        && (c.getStatus().equals("Pending") || c.getStatus().equals("In-Progress")))
                .count();
    }

    // ------------------- View Grouped Complaints -------------------
    public void viewGroupedComplaints() {
        List<Complaint> list = getAllComplaints();

        Map<String, List<Complaint>> grouped = new HashMap<>();

        for (Complaint c : list) {
            String key = c.getCategory().toLowerCase() + "-" + extractKeyword(c.getDescription());
            grouped.putIfAbsent(key, new ArrayList<>());
            grouped.get(key).add(c);
        }

        System.out.println("\n--- Grouped Complaints ---");
        for (Map.Entry<String, List<Complaint>> entry : grouped.entrySet()) {
            System.out.println("\nGroup: " + entry.getKey());
            for (Complaint c : entry.getValue()) displayComplaint(c);
        }
    }

    // ------------------- Extract Keyword for Grouping -------------------
    private String extractKeyword(String description) {
        String desc = description.toLowerCase();
        if (desc.contains("leak")) return "leak";
        if (desc.contains("fire")) return "fire";
        if (desc.contains("noise")) return "noise";
        if (desc.contains("smell")) return "smell";
        if (desc.contains("broken")) return "broken";
        return "other";
    }

    // ------------------- Helper: Display Complaint -------------------
    private void displayComplaint(Complaint c) {
        System.out.println("ID: " + c.getComplaintId());
        System.out.println("Student: " + c.getStudentId());
        System.out.println("Room: " + c.getRoomNo());
        System.out.println("Category: " + c.getCategory());
        System.out.println("Description: " + c.getDescription());
        System.out.println("Status: " + c.getStatus());
        System.out.println("Severity: " + c.getSeverity());
        System.out.println("Assigned Staff: " + c.getAssignedStaff());
        System.out.println("-------------------------------");
    }

    // ------------------- Save All Complaints -------------------
    private void saveAllComplaints(List<Complaint> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Complaint c : list) {
                bw.write(c.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving complaints: " + e.getMessage());
        }
    }
}
