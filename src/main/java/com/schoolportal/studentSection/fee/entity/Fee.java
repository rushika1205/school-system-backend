package com.schoolportal.studentSection.fee.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fees")
public class Fee {
    @Id
    private String id;
    private String studentId;
    private Integer standard;
    private String academicYear;
    private double tuitionFee;
    private double gymFee;
    private double annualFee;
    private double totalAmount;
    private double paidAmount;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public Integer getStandard() { return standard; }
    public void setStandard(Integer standard) { this.standard = standard; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public double getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(double tuitionFee) { this.tuitionFee = tuitionFee; }
    public double getGymFee() { return gymFee; }
    public void setGymFee(double gymFee) { this.gymFee = gymFee; }
    public double getAnnualFee() { return annualFee; }
    public void setAnnualFee(double annualFee) { this.annualFee = annualFee; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(double paidAmount) { this.paidAmount = paidAmount; }

    public double getBalance() {
        return totalAmount - paidAmount;
    }

    public void calculateTotal() {
        totalAmount = tuitionFee + gymFee + annualFee;
    }
}
