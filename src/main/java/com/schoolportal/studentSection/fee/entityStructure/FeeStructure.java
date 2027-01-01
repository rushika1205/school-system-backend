package com.schoolportal.studentSection.fee.entityStructure;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fee_structures")
public class FeeStructure {
    @Id
    private String id;
    private Integer standard;
    private double tuitionFee;
    private double gymFee;
    private double annualFee;
    private double totalFee;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Integer getStandard() { return standard; }
    public void setStandard(Integer standard) { this.standard = standard; }
    public double getTuitionFee() { return tuitionFee; }
    public void setTuitionFee(double tuitionFee) { this.tuitionFee = tuitionFee; }
    public double getGymFee() { return gymFee; }
    public void setGymFee(double gymFee) { this.gymFee = gymFee; }
    public double getAnnualFee() { return annualFee; }
    public void setAnnualFee(double annualFee) { this.annualFee = annualFee; }
    public double getTotalFee() { return totalFee; }
    public void setTotalFee(double totalFee) { this.totalFee = totalFee; }

    public void calculateTotal() {
        totalFee = tuitionFee + gymFee + annualFee;
    }
}
