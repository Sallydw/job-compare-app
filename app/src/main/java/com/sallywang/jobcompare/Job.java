package com.sallywang.jobcompare;

public class Job {
    private long id = -1; // Database ID, -1 means not saved yet
    private String title;
    private String company;
    private Location location;
    private float cost;
    private float yearSalary;
    private float yearBonus;
    private int companyMatch;
    // 401k match
    private float internetStipend;
    private float insurance;
    private float tuition;

    public Job() {
    }

    public Job(String title, String company, Location location, float cost, float yearSalary, float yearBonus, float internetStipend, float insurance, float tuition) {
        this.id = -1;
        this.title = title;
        this.company = company;
        this.location = location;
        this.cost = cost;
        this.yearSalary = yearSalary;
        this.yearBonus = yearBonus;
        this.internetStipend = internetStipend;
        this.insurance = insurance;
        this.tuition = tuition;
    }

    //id
    public long getId() { return id;}
    public void setId(long id) { this.id = id;}

    //title
    public String getTitle() { return title;}
    public void setTitle(String title) { this.title = title;}

    //company
    public String getCompany() {return company;}
    public void setCompany(String company) {this.company = company;}


    //location
    public Location getLocation() { return location;}
    public void setLocation(Location location) {this.location = location;}


    //cost of living
    public float getCost() { return cost;}
    public void setCost(float cost) {this.cost = cost;}


    //yearly salary
    public float getYearSalary() { return yearSalary;}
    public void setYearSalary(float yearSalary) {this.yearSalary = yearSalary;}


    // yearly bonus
    public float getYearBonus() { return yearBonus;}
    public void setYearBonus(float yearBonus) {this.yearBonus = yearBonus;}


    //401k company match
    public int getCompanyMatch() {return companyMatch;}
    public void setCompanyMatch(int companyMatch) {this.companyMatch = companyMatch;}


    //internet stipend
    public float getInternetStipend() {return internetStipend;}
    public void setInternetStipend(float internetStipend) {this.internetStipend = internetStipend;}


    //accident insurance
    public float getInsurance() {return insurance;}
    public void setInsurance(float insurance) {this.insurance = insurance;}


    //tuition reimbursement
    public float getTuition() {return tuition;}
    public void setTuition(float tuition) {this.tuition = tuition;}


    public String validate() {
        if ( title == null || title.isEmpty())

            return "Please enter title";

        if  (company == null || company.isEmpty())

            return "Please enter company";

        if (location == null || location.getCity() == null || location.getCity().isEmpty() 
            || location.getState() == null || location.getState().isEmpty())
            return "Please enter complete location (city and state)";

        if (cost<=0)
            return "Cost of Living must be > 0";

        if (yearSalary<=0)
            return "Yearly Salary must be > 0";

        if (yearBonus<0)
            return "Yearly Bonus must be >= 0";

        if (companyMatch<0)
            return "401k Company Match must be >= 0";

        if (internetStipend < 0 || internetStipend > 360)
            return "Internet stipend must be in range ($0 - $360 inclusive annually)";

        if (insurance < 0 || insurance > 50000)
            return "Accident insurance must be in range ($0 - $50,000 inclusive annually)";

        if (tuition < 0 || tuition > 12000)
            return "Tuition reimbursement must be in range ($0 - $12,000 inclusive annually)";

        return null;
    }

}
