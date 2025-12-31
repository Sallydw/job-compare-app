package com.sallywang.jobcompare;

public class ComparisonSettings {

    //default weights
    private int yearlySalaryWeight = 1;
    private int yearlyBonusWeight = 1;
    private int companyMatchWeight = 1;
    private int internetStipendWeight = 1;
    private int insuranceWeight = 1;
    private int tuitionWeight = 1;


    public int getYearlySalaryWeight() { return yearlySalaryWeight;}
    public void setYearlySalaryWeight(int yearlySalaryWeight) {this.yearlySalaryWeight = yearlySalaryWeight;}


    public int getYearlyBonusWeight() { return yearlyBonusWeight;}
    public void setYearlyBonusWeight(int yearlyBonusWeight) {this.yearlyBonusWeight = yearlyBonusWeight;}


    public int getCompanyMatchWeight() { return companyMatchWeight;}
    public void setCompanyMatchWeight(int companyMatchWeight) {this.companyMatchWeight = companyMatchWeight;}


    public int getInternetStipendWeight() { return internetStipendWeight;}
    public void setInternetStipendWeight(int internetStipendWeight) {this.internetStipendWeight = internetStipendWeight;}


    public int getInsuranceWeight() { return insuranceWeight;}
    public void setInsuranceWeight(int insuranceWeight) {this.insuranceWeight = insuranceWeight;}


    public int getTuitionWeight() { return tuitionWeight;}
    public void setTuitionWeight(int tuitionWeight) {this.tuitionWeight = tuitionWeight;}


    public int totalWeight() {
        return yearlySalaryWeight + yearlyBonusWeight + companyMatchWeight + internetStipendWeight + insuranceWeight + tuitionWeight;
    }


}
