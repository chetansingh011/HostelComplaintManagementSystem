package hostelcomplaint;

import java.sql.Timestamp;

/**
 * Model representing a complaint lodged by a student.
 */
public class Complaint {
    private String complaintId;
    private String studentId;
    private String studentName; // Joined from students table for convenience
    private String title;
    private String category;
    private String description;
    private String hostelBlock;
    private String roomNumber;
    private String priority; // Low, Medium, High, Urgent
    private String status;   // PENDING, UNDER REVIEW, IN PROGRESS, RESOLVED, REJECTED
    private String evidenceImage;
    private String adminRemarks;
    private String resolutionDetails;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Complaint() {
    }

    public Complaint(String complaintId, String studentId, String title, String category,
                     String description, String hostelBlock, String roomNumber,
                     String priority, String status, String evidenceImage,
                     String adminRemarks, String resolutionDetails,
                     Timestamp createdAt, Timestamp updatedAt) {
        this.complaintId = complaintId;
        this.studentId = studentId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.hostelBlock = hostelBlock;
        this.roomNumber = roomNumber;
        this.priority = priority;
        this.status = status;
        this.evidenceImage = evidenceImage;
        this.adminRemarks = adminRemarks;
        this.resolutionDetails = resolutionDetails;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHostelBlock() {
        return hostelBlock;
    }

    public void setHostelBlock(String hostelBlock) {
        this.hostelBlock = hostelBlock;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getEvidenceImage() {
        return evidenceImage;
    }

    public void setEvidenceImage(String evidenceImage) {
        this.evidenceImage = evidenceImage;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }

    public String getResolutionDetails() {
        return resolutionDetails;
    }

    public void setResolutionDetails(String resolutionDetails) {
        this.resolutionDetails = resolutionDetails;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}

