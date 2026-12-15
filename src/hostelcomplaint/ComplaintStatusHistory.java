package hostelcomplaint;

import java.sql.Timestamp;

/**
 * Model representing an entry in complaint status change history.
 */
public class ComplaintStatusHistory {
    private int historyId;
    private String complaintId;
    private String oldStatus;
    private String newStatus;
    private String remarks;
    private String updatedBy;
    private Timestamp updatedAt;

    public ComplaintStatusHistory() {
    }

    public ComplaintStatusHistory(int historyId, String complaintId, String oldStatus,
                                  String newStatus, String remarks, String updatedBy, Timestamp updatedAt) {
        this.historyId = historyId;
        this.complaintId = complaintId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.remarks = remarks;
        this.updatedBy = updatedBy;
        this.updatedAt = updatedAt;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(String complaintId) {
        this.complaintId = complaintId;
    }

    public String getOldStatus() {
        return oldStatus;
    }

    public void setOldStatus(String oldStatus) {
        this.oldStatus = oldStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}

