package hostelcomplaint;

import java.sql.Timestamp;

/**
 * Model representing a registered Student in the hostel system.
 */
public class Student {
    private String studentId;
    private String fullName;
    private String email;
    private String mobile;
    private String branch;
    private String year;
    private String hostelName;
    private String hostelBlock;
    private String roomNumber;
    private String status; // ACTIVE, INACTIVE
    private Timestamp createdAt;

    public Student() {
    }

    public Student(String studentId, String fullName, String email, String mobile,
                   String branch, String year, String hostelName, String hostelBlock,
                   String roomNumber, String status, Timestamp createdAt) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.mobile = mobile;
        this.branch = branch;
        this.year = year;
        this.hostelName = hostelName;
        this.hostelBlock = hostelBlock;
        this.roomNumber = roomNumber;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getHostelName() {
        return hostelName;
    }

    public void setHostelName(String hostelName) {
        this.hostelName = hostelName;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}

