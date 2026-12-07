package com.termshield.model;

/** Immutable row from the actuarial rate table. */
public final class Rate {
    private final String id;
    private final String ageBracket;
    private final String gender;
    private final String tobaccoUse;
    private final int termYears;
    private final double baseRate;

    public Rate(String id, String ageBracket, String gender, String tobaccoUse, int termYears, double baseRate) {
        this.id = id;
        this.ageBracket = ageBracket;
        this.gender = gender;
        this.tobaccoUse = tobaccoUse;
        this.termYears = termYears;
        this.baseRate = baseRate;
    }

    public String getId() { return id; }
    public String getAgeBracket() { return ageBracket; }
    public String getGender() { return gender; }
    public String getTobaccoUse() { return tobaccoUse; }
    public int getTermYears() { return termYears; }
    public double getBaseRate() { return baseRate; }
}
