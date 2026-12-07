package com.termshield.model;

/** JavaBean representing both an in-flight calculation and a persisted quote. */
public class Quote {
    private String id;
    private String username;
    private int age;
    private String gender;
    private String tobaccoUse;
    private double coverageAmount;
    private int termYears;
    private String rateId;
    private double monthlyPremium;
    private double annualPremium;
    private double totalTermCost;
    private String createdDate;

    public Quote() { }

    public void calculatePremiums(double baseRate) {
        monthlyPremium = (coverageAmount / 1000.0d) * baseRate;
        annualPremium = monthlyPremium * 12.0d;
        totalTermCost = annualPremium * termYears;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getTobaccoUse() { return tobaccoUse; }
    public void setTobaccoUse(String tobaccoUse) { this.tobaccoUse = tobaccoUse; }
    public double getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(double coverageAmount) { this.coverageAmount = coverageAmount; }
    public int getTermYears() { return termYears; }
    public void setTermYears(int termYears) { this.termYears = termYears; }
    public String getRateId() { return rateId; }
    public void setRateId(String rateId) { this.rateId = rateId; }
    public double getMonthlyPremium() { return monthlyPremium; }
    public void setMonthlyPremium(double monthlyPremium) { this.monthlyPremium = monthlyPremium; }
    public double getAnnualPremium() { return annualPremium; }
    public void setAnnualPremium(double annualPremium) { this.annualPremium = annualPremium; }
    public double getTotalTermCost() { return totalTermCost; }
    public void setTotalTermCost(double totalTermCost) { this.totalTermCost = totalTermCost; }
    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }
}
