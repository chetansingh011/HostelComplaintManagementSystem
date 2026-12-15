package hostelcomplaint;

import java.sql.Timestamp;

/**
 * Model representing student feedback after complaint resolution.
 */
public class Feedback {
    private int feedbackId;
    private String complaintId;
    private String studentId;
    private String studentName;
    private String complaintTitle;
    private int rating; // 1 to 5
    private String feedbackMessage;
    private Timestamp createdAt;

    public Feedback() {
    }

    public Feedback(int feedbackId, String complaintId, String studentId, int rating,
                    String feedbackMessage, Timestamp createdAt) {
        this.feedbackId = feedbackId;
        this.complaintId = complaintId;
        this.studentId = studentId;
        this.rating = rating;
        this.feedbackMessage = feedbackMessage;
        this.createdAt = createdAt;
    }

    public int getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(int feedbackId) {
        this.feedbackId = feedbackId;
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

    public String getComplaintTitle() {
        return complaintTitle;
    }

    public void setComplaintTitle(String complaintTitle) {
        this.complaintTitle = complaintTitle;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getFeedbackMessage() {
        return feedbackMessage;
    }

    public void setFeedbackMessage(String feedbackMessage) {
        this.feedbackMessage = feedbackMessage;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}

