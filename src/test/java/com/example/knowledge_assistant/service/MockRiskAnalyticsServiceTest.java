package com.example.knowledge_assistant.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MockRiskAnalyticsServiceTest {

    private final MockRiskAnalyticsService service = new MockRiskAnalyticsService();

    @Test
    void totalAssessments() {
        assertThat(service.resolveAnswer("How many total risk assessments do we have?"))
                .contains("9").contains("APPROVED").contains("REJECTED");
    }

    @Test
    void thisWeekApplications() {
        assertThat(service.resolveAnswer("How many applications were created this week?"))
                .contains("4").contains("RA-1002");
    }

    @Test
    void thisMonthApplications() {
        assertThat(service.resolveAnswer("How many applications were created this month?"))
                .contains("9");
    }

    @Test
    void statusBreakdown() {
        assertThat(service.resolveAnswer("How many cases are APPROVED, REJECTED, and PENDING?"))
                .contains("APPROVED").contains("REJECTED").contains("PENDING").contains("UNDER_REVIEW");
    }

    @Test
    void highRiskCount() {
        assertThat(service.resolveAnswer("How many high-risk cases do we currently have?"))
                .contains("5").contains("RA-1006");
    }

    @Test
    void casesByAssessor() {
        assertThat(service.resolveAnswer("How many cases were assessed by each assessor user?"))
                .contains("Rachel Lee").contains("3").contains("David Wilson");
    }

    @Test
    void casesByCollateral() {
        assertThat(service.resolveAnswer("Show total cases by collateral_type"))
                .contains("PROPERTY").contains("VEHICLE").contains("NONE");
    }

    @Test
    void averageRiskScoreOverall() {
        assertThat(service.resolveAnswer("What is the average risk score overall?"))
                .contains("64");
    }

    @Test
    void averageRiskScoreByCategory() {
        assertThat(service.resolveAnswer("Show average risk_score by risk_category"))
                .contains("HIGH").contains("83").contains("MEDIUM").contains("LOW");
    }

    @Test
    void top10HighestRisk() {
        assertThat(service.resolveAnswer("Show top 10 highest risk applications"))
                .contains("RA-1006").contains("92").contains("RA-1002");
    }

    @Test
    void amlFlagged() {
        assertThat(service.resolveAnswer("How many cases have aml_flag = true?"))
                .contains("2").contains("Alice Johnson").contains("Emma Brown");
    }

    @Test
    void pepFlagged() {
        assertThat(service.resolveAnswer("How many cases have pep_status = true?"))
                .contains("2").contains("Hwang Min-jun").contains("Sakshi Patil");
    }

    @Test
    void amlAndPepFlagged() {
        assertThat(service.resolveAnswer("How many cases are both AML and PEP flagged?"))
                .contains("0");
    }

    @Test
    void totalLoanAmount() {
        assertThat(service.resolveAnswer("What is total requested loan_amount?"))
                .contains("5,900,000");
    }

    @Test
    void averageLoanByCategory() {
        assertThat(service.resolveAnswer("What is average loan_amount by risk_category?"))
                .contains("750,000").contains("HIGH").contains("MEDIUM").contains("LOW");
    }

    @Test
    void existingLoanHighRisk() {
        assertThat(service.resolveAnswer("What is total existing_loan_amount for high-risk cases?"))
                .contains("2,250,000");
    }

    @Test
    void dtiByStatus() {
        assertThat(service.resolveAnswer("Show average debt_to_income_ratio by status"))
                .contains("UNDER_REVIEW").contains("0.83").contains("APPROVED");
    }

    @Test
    void highestDti() {
        assertThat(service.resolveAnswer("Which applications have highest debt_to_income_ratio?"))
                .contains("RA-1002").contains("0.95").contains("RA-1006");
    }

    @Test
    void casesByCustomerType() {
        assertThat(service.resolveAnswer("Show case count by customer_type"))
                .contains("INDIVIDUAL").contains("BUSINESS").contains("8");
    }

    @Test
    void casesByEmploymentType() {
        assertThat(service.resolveAnswer("Show case count by employment type"))
                .contains("SELF_EMPLOYED").contains("SALARIED").contains("BUSINESS_OWNER");
    }

    @Test
    void casesByCountry() {
        assertThat(service.resolveAnswer("Show case count by country"))
                .contains("USA").contains("India").contains("Australia");
    }

    @Test
    void countryHighestHighRisk() {
        assertThat(service.resolveAnswer("Which country has the highest number of high-risk cases?"))
                .contains("Australia").contains("92").contains("Canada");
    }

    @Test
    void averageCreditByCountry() {
        assertThat(service.resolveAnswer("Average credit_score by country"))
                .contains("820").contains("China").contains("India").contains("90");
    }

    @Test
    void creditScoreByCategory() {
        assertThat(service.resolveAnswer("What is average metric_credit_score by risk_category?"))
                .contains("LOW").contains("760").contains("HIGH").contains("584");
    }

    @Test
    void lowCreditScore() {
        assertThat(service.resolveAnswer("How many applications have metric_credit_score below 600?"))
                .contains("4").contains("570").contains("560");
    }

    @Test
    void loanGreaterThanIncome() {
        assertThat(service.resolveAnswer("Show cases where loan_amount is greater than annual income"))
                .contains("0");
    }

    @Test
    void dtiDistribution() {
        assertThat(service.resolveAnswer("Show distribution of debt_to_income_ratio bands"))
                .contains("High DTI").contains("Medium DTI").contains("Low DTI").contains("4").contains("3");
    }

    @Test
    void latestApplications() {
        assertThat(service.resolveAnswer("Show latest 10 applications"))
                .contains("RA-1002").contains("12 hours ago").contains("RA-1006");
    }

    @Test
    void latestHighRisk() {
        assertThat(service.resolveAnswer("Show latest high-risk applications"))
                .contains("RA-1002").contains("RA-1006").contains("RA-1008");
    }

    @Test
    void applicationDetailLookup() {
        assertThat(service.resolveAnswer("Show full details for application number RA-1006"))
                .contains("Emma Brown").contains("Australia").contains("92").contains("UNDER_REVIEW");
    }

    @Test
    void applicationStatusLookup() {
        assertThat(service.resolveAnswer("What is the status and risk score of application RA-1008?"))
                .contains("Sakshi Patil").contains("86").contains("APPROVED");
    }

    @Test
    void unknownApplicationNumber() {
        assertThat(service.resolveAnswer("Show details for RA-9999"))
                .contains("not found");
    }

    @Test
    void enabledRules() {
        assertThat(service.resolveAnswer("List all enabled risk rules"))
                .contains("High Debt Ratio").contains("Low Credit Score").contains("AML Screening").contains("6");
    }

    @Test
    void allRules() {
        assertThat(service.resolveAnswer("Show all risk rules with descriptions for audit"))
                .contains("PEP Verification").contains("Income Verification").contains("ENABLED");
    }

    @Test
    void countrySummary() {
        assertThat(service.resolveAnswer("For each country, show total cases, high-risk count, and avg risk score"))
                .contains("Australia").contains("92").contains("Brazil").contains("18");
    }

    @Test
    void customerTypeAmlPep() {
        assertThat(service.resolveAnswer("For each customer type, show AML count and PEP count"))
                .contains("INDIVIDUAL").contains("BUSINESS").contains("AML").contains("PEP");
    }

    @Test
    void assessorPerformance() {
        assertThat(service.resolveAnswer("For each assessor, show approval rate and average risk score"))
                .contains("Rachel Lee").contains("David Wilson").contains("100.0%").contains("0.0%");
    }

    @Test
    void riskCategoryLoanExposure() {
        assertThat(service.resolveAnswer("For each risk category, show total loan exposure"))
                .contains("3,750,000").contains("HIGH").contains("MEDIUM").contains("LOW");
    }

    @Test
    void trendOverview() {
        assertThat(service.resolveAnswer("How many assessments were created per day in the last 30 days?"))
                .contains("30 days").contains("9");
    }

    @Test
    void approvalTrend() {
        assertThat(service.resolveAnswer("Number of approved vs rejected applications over time"))
                .contains("Approved").contains("Rejected");
    }

}

