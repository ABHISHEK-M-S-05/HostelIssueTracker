
package cms;

public class Complaint {

    private int complaintId;
    private String studentId;
    private String roomNo;
    private String category;
    private String description;
    private String status;
    private String severity;
    private String assignedStaff;

    // Constructor
    public Complaint(int complaintId, String studentId, String roomNo, String category,
                     String description, String status, String severity, String assignedStaff) {
        this.complaintId = complaintId;
        this.studentId = studentId;
        this.roomNo = roomNo;
        this.category = category;
        this.description = description;
        this.status = status;
        this.severity = severity;
        this.assignedStaff = assignedStaff;
    }

    // Getters
    public int getComplaintId() { return complaintId; }
    public String getStudentId() { return studentId; }
    public String getRoomNo() { return roomNo; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getSeverity() { return severity; }
    public String getAssignedStaff() { return assignedStaff; }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setAssignedStaff(String assignedStaff) { this.assignedStaff = assignedStaff; }

    // Convert complaint to CSV line
    @Override
    public String toString() {
        return complaintId + "," + studentId + "," + roomNo + "," + category + ","
                + description + "," + status + "," + severity + "," + assignedStaff;
    }

    // Create Complaint object from CSV line
    public static Complaint fromString(String line) {
        String[] parts = line.split(",", 8);
        if (parts.length < 8) return null;

        return new Complaint(
                Integer.parseInt(parts[0]),
                parts[1],
                parts[2],
                parts[3],
                parts[4],
                parts[5],
                parts[6],
                parts[7]
        );
    }

    // Predict severity based on keywords in description
    public static String predictSeverity(String description) {
        description = description.toLowerCase();

        // High severity keywords
        if (description.contains("fire") || description.contains("electric shock") || description.contains("leak") || description.contains("flood") || description.contains("collapse")) {
            return "High";
        }

        // Medium severity keywords
        if (description.contains("water") || description.contains("broken") || description.contains("cleaning") || description.contains("plumbing") || description.contains("heater") || description.contains("ac")) {
            return "Medium";
        }

        // Low severity keywords
        if (description.contains("smell") || description.contains("noise") || description.contains("light") || description.contains("pest") || description.contains("curtain") || description.contains("window")) {
            return "Low";
        }

        // Default to Low
        return "Low";
    }
}
