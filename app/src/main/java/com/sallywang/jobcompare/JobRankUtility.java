package com.sallywang.jobcompare;

public class JobRankUtility {

//    public static float calculateJobScore(Job job, float weight) {
//        System.out.println("Calculate score here");
//        return 0;
//    }

    //calculate adjusted COL
    public static float adjustedCOL( float amount, float indexCOL) {
        if (indexCOL <= 0)
            return amount;
        return amount / (indexCOL/100.0f);
    }

    //calculate job score
    //AYS + AYB + (AYS * 401K / 100) + IS + AI + TR

    public static float calculateJobScore(Job job, ComparisonSettings settings) {
        if (job == null || settings == null)
            return 0;

        float colIndex = job.getCost();

    //where:
    // AYS = Yearly Salary Adjusted for cost of living

        float AYS = adjustedCOL(job.getYearSalary(), colIndex);

    // AYB = Yearly Bonus Adjusted for cost of living

        float AYB = adjustedCOL(job.getYearBonus(), colIndex);

    // 401K = 401K Match (0-6 inclusive, expressed as a whole percent)

        float match401k = (AYS * (float) job.getCompanyMatch()) / 100;

    //IS = Internet Stipend ($0-$360 Inclusive annually)

        float IS = job.getInternetStipend();

    //AI = Accident Insurance ($0 to $50,000 inclusive annually)

        float AI = job.getInsurance();

    //TR = Tuition Reimbursement ($0 to $12000 inclusive annually)

        float TR = job.getTuition();


    //For example, if the weights are 2 for the yearly salary, 2 for the yearly bonus, 2 for 401K Match, and 1 for all other factors, the score would be computed as:
    //
    //JS = 2/9 * AYS + 2/9 * AYB + 2/9 * (AYS * 401K / 100) + 1/9 * IS + 1/9 * AI + 1/9 * TR


    // obtain weighted values from ComparisonSettings so we can get the total weight


        int salaryWeight = (int) settings.getYearlySalaryWeight();

        int bonusWeight = (int) settings.getYearlyBonusWeight();

        int companyMatchWeight = (int) settings.getCompanyMatchWeight();

        int internetStipendWeight = (int) settings.getInternetStipendWeight();

        int insuranceWeight = (int) settings.getInsuranceWeight();

        int tuitionWeight = (int) settings.getTuitionWeight();



        // total weight calculation


        int totalWeight = salaryWeight + bonusWeight + companyMatchWeight + internetStipendWeight + insuranceWeight + tuitionWeight;

        if (totalWeight <= 0) {
            float weight = 1.0f / 6.0f;
            return weight * AYS + weight * AYB + weight * match401k + weight * IS + weight * AI + weight * TR;
        }


        //weighted average calculation using weighted values from ComparisonSettings and total weight calc

        return ((float) salaryWeight /totalWeight) * AYS + ((float) bonusWeight /totalWeight) * AYB + ((float) companyMatchWeight /totalWeight) * match401k + ((float) internetStipendWeight /totalWeight)
                * IS + ((float) insuranceWeight /totalWeight) * AI + ((float) tuitionWeight /totalWeight) * TR;


    }
}
