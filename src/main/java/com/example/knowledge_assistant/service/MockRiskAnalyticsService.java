package com.example.knowledge_assistant.service;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Provides pre-computed mock answers for all 9 risk-assessment analytics categories.
 * Data is derived from the hardcoded seed dataset (9 customers, 6 rules, 9 assessments).
 */
@Service
public class MockRiskAnalyticsService {

    // ===== 1. CASE VOLUME / PIPELINE =====

    private static final String TOTAL_ASSESSMENTS = """
            Total risk assessments in the system: 9 cases.
            - RA-1001 | John Smith (USA) | MEDIUM | APPROVED
            - RA-1002 | Alice Johnson (Canada) | HIGH | UNDER_REVIEW
            - RA-1003 | Sophia Miller (Brazil) | LOW | REJECTED
            - RA-1004 | Lee Ji-Kyung (South Korea) | HIGH | PENDING
            - RA-1005 | Hwang Min-jun (China) | MEDIUM | PENDING
            - RA-1006 | Emma Brown (Australia) | HIGH | UNDER_REVIEW
            - RA-1007 | William Martinez (Argentina) | LOW | REJECTED
            - RA-1008 | Sakshi Patil (India) | HIGH | APPROVED
            - RA-1009 | Stefan Taylor (Zimbabwe) | HIGH | UNDER_REVIEW
            """;

    private static final String THIS_WEEK_APPLICATIONS = """
            Applications created this week (last 7 days): 4 cases
            - RA-1002 | Alice Johnson (Canada) | HIGH | created 12 hours ago
            - RA-1009 | Stefan Taylor (Zimbabwe) | HIGH | created 2 days ago
            - RA-1004 | Lee Ji-Kyung (South Korea) | HIGH | created 1 day ago
            - RA-1001 | John Smith (USA) | MEDIUM | created 3 days ago
            """;

    private static final String THIS_MONTH_APPLICATIONS = """
            Applications created this month (last 30 days): all 9 cases.
            Most recent: RA-1002 (12 hours ago), RA-1009 (2 days ago), RA-1004 (1 day ago), RA-1001 (3 days ago),
            RA-1008 (9 days ago), RA-1003 (10 days ago), RA-1005 (16 days ago), RA-1007 (18 days ago), RA-1006 (25 days ago).
            """;

    private static final String STATUS_BREAKDOWN = """
            Case status breakdown (total: 9):
            - APPROVED:      2 cases — RA-1001 (John Smith / USA), RA-1008 (Sakshi Patil / India)
            - REJECTED:      2 cases — RA-1003 (Sophia Miller / Brazil), RA-1007 (William Martinez / Argentina)
            - PENDING:       2 cases — RA-1004 (Lee Ji-Kyung / South Korea), RA-1005 (Hwang Min-jun / China)
            - UNDER_REVIEW:  3 cases — RA-1002 (Alice Johnson / Canada), RA-1006 (Emma Brown / Australia), RA-1009 (Stefan Taylor / Zimbabwe)
            """;

    private static final String HIGH_RISK_COUNT = """
            High-risk cases: 5 total (55.6% of portfolio)
            - RA-1002 | Alice Johnson (Canada) | Risk Score: 88 | UNDER_REVIEW
            - RA-1004 | Lee Ji-Kyung (South Korea) | Risk Score: 78 | PENDING
            - RA-1006 | Emma Brown (Australia) | Risk Score: 92 | UNDER_REVIEW
            - RA-1008 | Sakshi Patil (India) | Risk Score: 86 | APPROVED
            - RA-1009 | Stefan Taylor (Zimbabwe) | Risk Score: 72 | UNDER_REVIEW
            """;

    private static final String CASES_BY_ASSESSOR = """
            Cases assessed by each user:
            - Rachel Lee:      3 cases — RA-1006, RA-1007, RA-1009
            - David Wilson:    1 case  — RA-1001
            - Sarah Brown:     1 case  — RA-1002
            - Marc Johnson:    1 case  — RA-1003
            - Emily Davis:     1 case  — RA-1004
            - Steve Thompson:  1 case  — RA-1005
            - Paul Walker:     1 case  — RA-1008
            """;

    private static final String CASES_BY_COLLATERAL = """
            Total cases by collateral type:
            - PROPERTY: 4 cases — RA-1001, RA-1004, RA-1006, RA-1009
            - NONE:     3 cases — RA-1002, RA-1005, RA-1008
            - VEHICLE:  2 cases — RA-1003, RA-1007
            """;

    // ===== 2. RISK QUALITY =====

    private static final String AVERAGE_RISK_SCORE = """
            Average risk score overall: 64.0
            (Sum of all scores: 58+88+18+78+52+92+32+86+72 = 576 across 9 assessments)
            """;

    private static final String RISK_SCORE_BY_CATEGORY = """
            Average risk score by risk category:
            - HIGH:   83.2  (RA-1002=88, RA-1004=78, RA-1006=92, RA-1008=86, RA-1009=72)
            - MEDIUM: 55.0  (RA-1001=58, RA-1005=52)
            - LOW:    25.0  (RA-1003=18, RA-1007=32)
            """;

    private static final String TOP_HIGHEST_RISK = """
            Top applications by highest risk score:
            1. RA-1006 | Emma Brown (Australia)       | Score: 92 | HIGH | UNDER_REVIEW
            2. RA-1002 | Alice Johnson (Canada)        | Score: 88 | HIGH | UNDER_REVIEW
            3. RA-1008 | Sakshi Patil (India)          | Score: 86 | HIGH | APPROVED
            4. RA-1004 | Lee Ji-Kyung (South Korea)    | Score: 78 | HIGH | PENDING
            5. RA-1009 | Stefan Taylor (Zimbabwe)      | Score: 72 | HIGH | UNDER_REVIEW
            6. RA-1001 | John Smith (USA)              | Score: 58 | MEDIUM | APPROVED
            7. RA-1005 | Hwang Min-jun (China)         | Score: 52 | MEDIUM | PENDING
            8. RA-1007 | William Martinez (Argentina)  | Score: 32 | LOW | REJECTED
            9. RA-1003 | Sophia Miller (Brazil)        | Score: 18 | LOW | REJECTED
            """;

    private static final String AML_FLAGGED = """
            Applications with AML flag = true: 2 cases
            - RA-1002 | Alice Johnson (Canada) | HIGH | UNDER_REVIEW
            - RA-1006 | Emma Brown (Australia) | HIGH | UNDER_REVIEW
            """;

    private static final String PEP_FLAGGED = """
            Applications with PEP status = true: 2 cases
            - RA-1005 | Hwang Min-jun (China) | MEDIUM | PENDING
            - RA-1008 | Sakshi Patil (India) | HIGH | APPROVED
            """;

    private static final String AML_AND_PEP = """
            Applications flagged for BOTH AML and PEP: 0 cases.
            No single application has both aml_flag = true and pep_status = true simultaneously.
            (AML cases: RA-1002, RA-1006 | PEP cases: RA-1005, RA-1008 — no overlap)
            """;

    // ===== 3. FINANCIAL EXPOSURE =====

    private static final String TOTAL_LOAN_AMOUNT = """
            Total requested loan amount: $5,900,000
            Breakdown: RA-1001=$750K, RA-1002=$1.2M, RA-1003=$300K, RA-1004=$700K, RA-1005=$600K,
                       RA-1006=$450K, RA-1007=$500K, RA-1008=$900K, RA-1009=$500K
            """;

    private static final String AVG_LOAN_BY_CATEGORY = """
            Average loan amount by risk category:
            - HIGH:   $750,000  (RA-1002=$1.2M, RA-1004=$700K, RA-1006=$450K, RA-1008=$900K, RA-1009=$500K → total $3.75M / 5)
            - MEDIUM: $675,000  (RA-1001=$750K, RA-1005=$600K → total $1.35M / 2)
            - LOW:    $400,000  (RA-1003=$300K, RA-1007=$500K → total $800K / 2)
            """;

    private static final String EXISTING_LOAN_HIGH_RISK = """
            Total existing loan amount for HIGH-risk cases: $2,250,000
            - RA-1002 | Alice Johnson   | $700,000
            - RA-1004 | Lee Ji-Kyung    | $400,000
            - RA-1006 | Emma Brown      | $300,000
            - RA-1008 | Sakshi Patil    | $600,000
            - RA-1009 | Stefan Taylor   | $250,000
            """;

    private static final String DTI_BY_STATUS = """
            Average debt-to-income ratio by status:
            - UNDER_REVIEW: 0.83  (RA-1002=0.95, RA-1006=0.85, RA-1009=0.68)
            - APPROVED:     0.69  (RA-1001=0.55, RA-1008=0.82)
            - PENDING:      0.50  (RA-1004=0.72, RA-1005=0.28)
            - REJECTED:     0.34  (RA-1003=0.29, RA-1007=0.39)
            """;

    private static final String HIGHEST_DTI = """
            Applications with highest debt-to-income ratio:
            1. RA-1002 | Alice Johnson (Canada)      | DTI: 0.95 | HIGH
            2. RA-1006 | Emma Brown (Australia)      | DTI: 0.85 | HIGH
            3. RA-1008 | Sakshi Patil (India)        | DTI: 0.82 | HIGH
            4. RA-1004 | Lee Ji-Kyung (South Korea)  | DTI: 0.72 | HIGH
            5. RA-1009 | Stefan Taylor (Zimbabwe)    | DTI: 0.68 | HIGH
            """;

    private static final String INCOME_VS_LOAN = """
            Average annual income vs average loan amount comparison:
            - Average metric annual income: $1,427,778
              (Total: $12,850,000 across 9 assessments)
            - Average loan amount: $655,556
              (Total: $5,900,000 across 9 assessments)
            - Loan-to-Income ratio: ~45.9%
            Note: All 9 applications have loan amounts below their recorded annual income.
            """;

    // ===== 4. CUSTOMER SEGMENTATION =====

    private static final String CASES_BY_CUSTOMER_TYPE = """
            Case count by customer type:
            - INDIVIDUAL: 8 cases (RA-1002 through RA-1009)
            - BUSINESS:   1 case  (RA-1001 — John Smith, USA)
            """;

    private static final String CASES_BY_EMPLOYMENT_TYPE = """
            Case count by employment type:
            - SELF_EMPLOYED:   4 cases — RA-1002 (Alice Johnson), RA-1004 (Lee Ji-Kyung), RA-1006 (Emma Brown), RA-1009 (Stefan Taylor)
            - SALARIED:        4 cases — RA-1003 (Sophia Miller), RA-1005 (Hwang Min-jun), RA-1007 (William Martinez), RA-1008 (Sakshi Patil)
            - BUSINESS_OWNER:  1 case  — RA-1001 (John Smith)
            """;

    private static final String CASES_BY_COUNTRY = """
            Case count by country (1 case each across 9 countries):
            - USA:          1 case — RA-1001 (MEDIUM, APPROVED)
            - Canada:       1 case — RA-1002 (HIGH, UNDER_REVIEW)
            - Brazil:       1 case — RA-1003 (LOW, REJECTED)
            - South Korea:  1 case — RA-1004 (HIGH, PENDING)
            - China:        1 case — RA-1005 (MEDIUM, PENDING)
            - Australia:    1 case — RA-1006 (HIGH, UNDER_REVIEW)
            - Argentina:    1 case — RA-1007 (LOW, REJECTED)
            - India:        1 case — RA-1008 (HIGH, APPROVED)
            - Zimbabwe:     1 case — RA-1009 (HIGH, UNDER_REVIEW)
            """;

    private static final String COUNTRY_HIGH_RISK = """
            Countries with high-risk cases (each country has exactly 1 high-risk case):
            - Australia   | RA-1006 | Risk Score: 92 (highest)
            - Canada      | RA-1002 | Risk Score: 88
            - India       | RA-1008 | Risk Score: 86
            - South Korea | RA-1004 | Risk Score: 78
            - Zimbabwe    | RA-1009 | Risk Score: 72
            Countries with no high-risk cases: USA, Brazil, China, Argentina
            """;

    private static final String AVG_CREDIT_BY_COUNTRY = """
            Average credit score by country (1 customer each):
            - China:        820 (Hwang Min-jun)
            - Brazil:       780 (Sophia Miller)
            - Argentina:    740 (William Martinez)
            - USA:          680 (John Smith)
            - South Korea:  610 (Lee Ji-Kyung)
            - Zimbabwe:     590 (Stefan Taylor)
            - Canada:       570 (Alice Johnson)
            - Australia:    560 (Emma Brown)
            - India:         90 (Sakshi Patil)
            """;

    private static final String AVG_RISK_BY_CUSTOMER_TYPE = """
            Average risk score by customer type:
            - BUSINESS (1 case):    58.0  (RA-1001 John Smith)
            - INDIVIDUAL (8 cases): 66.0  (avg of RA-1002 to RA-1009: 88+18+78+52+92+32+86+72 = 518 / 8)
            """;

    // ===== 5. CREDIT & AFFORDABILITY =====

    private static final String CREDIT_SCORE_BY_CATEGORY = """
            Average metric credit score by risk category:
            - LOW:    760.0  (RA-1003=780, RA-1007=740)
            - MEDIUM: 750.0  (RA-1001=680, RA-1005=820)
            - HIGH:   584.0  (RA-1002=570, RA-1004=610, RA-1006=560, RA-1008=590, RA-1009=590)
            """;

    private static final String LOW_CREDIT_SCORE = """
            Applications with metric credit score below 600: 4 cases
            - RA-1002 | Alice Johnson (Canada)     | Credit Score: 570 | HIGH
            - RA-1006 | Emma Brown (Australia)     | Credit Score: 560 | HIGH
            - RA-1008 | Sakshi Patil (India)       | Credit Score: 590 | HIGH
            - RA-1009 | Stefan Taylor (Zimbabwe)   | Credit Score: 590 | HIGH
            """;

    private static final String LOAN_GREATER_THAN_INCOME = """
            Cases where loan amount > annual income: 0 cases.
            All 9 applications have loan amounts below their recorded metric annual income.
            Closest case: RA-1008 (Sakshi Patil) — Loan $900,000 vs Income $1,100,000 (82% ratio).
            """;

    private static final String DTI_DISTRIBUTION = """
            Distribution of debt-to-income ratio bands:
            - High DTI  (> 0.70):        4 cases — RA-1002 (0.95), RA-1006 (0.85), RA-1008 (0.82), RA-1004 (0.72)
            - Medium DTI (0.50 – 0.70):  2 cases — RA-1009 (0.68), RA-1001 (0.55)
            - Low DTI   (< 0.50):        3 cases — RA-1007 (0.39), RA-1003 (0.29), RA-1005 (0.28)
            """;

    private static final String LOWEST_CREDIT_BY_STATUS = """
            Average credit score by status (lowest first):
            - UNDER_REVIEW: 573.3  (RA-1002=570, RA-1006=560, RA-1009=590)  ← lowest
            - APPROVED:     635.0  (RA-1001=680, RA-1008=590)
            - PENDING:      715.0  (RA-1004=610, RA-1005=820)
            - REJECTED:     760.0  (RA-1003=780, RA-1007=740)
            → UNDER_REVIEW has the lowest average credit score: 573.3
            """;

    // ===== 6. TIME-BASED / TREND =====

    private static final String TREND_OVERVIEW = """
            Trend analysis (9 assessments over 25 days):
            - Created this week (last 7 days): 4 cases (RA-1002, RA-1009, RA-1004, RA-1001)
            - Created last month (last 30 days): all 9 cases
            - Average: ~0.36 applications per day
            - Approval vs Rejection trend: 2 Approved, 2 Rejected, 2 Pending, 3 Under Review
            - High-risk trend: 5 of 9 applications (55.6%) are HIGH risk
            - AML trend: 2 AML-flagged (RA-1002, RA-1006) — both UNDER_REVIEW
            - PEP trend: 2 PEP-flagged (RA-1005, RA-1008)
            """;

    // ===== 7. APPLICATION-LEVEL LOOKUP =====

    private static final String LATEST_APPLICATIONS = """
            Latest 9 applications (newest first):
            1. RA-1002 | Alice Johnson (Canada)       | HIGH   | UNDER_REVIEW | 12 hours ago
            2. RA-1009 | Stefan Taylor (Zimbabwe)     | HIGH   | UNDER_REVIEW | 2 days ago
            3. RA-1004 | Lee Ji-Kyung (South Korea)   | HIGH   | PENDING      | 1 day ago
            4. RA-1001 | John Smith (USA)             | MEDIUM | APPROVED     | 3 days ago
            5. RA-1008 | Sakshi Patil (India)         | HIGH   | APPROVED     | 9 days ago
            6. RA-1003 | Sophia Miller (Brazil)       | LOW    | REJECTED     | 10 days ago
            7. RA-1005 | Hwang Min-jun (China)        | MEDIUM | PENDING      | 16 days ago
            8. RA-1007 | William Martinez (Argentina) | LOW    | REJECTED     | 18 days ago
            9. RA-1006 | Emma Brown (Australia)       | HIGH   | UNDER_REVIEW | 25 days ago
            """;

    private static final String LATEST_HIGH_RISK = """
            Latest high-risk applications (newest first):
            1. RA-1002 | Alice Johnson (Canada)     | Score: 88 | UNDER_REVIEW | 12 hours ago
            2. RA-1009 | Stefan Taylor (Zimbabwe)   | Score: 72 | UNDER_REVIEW | 2 days ago
            3. RA-1004 | Lee Ji-Kyung (South Korea) | Score: 78 | PENDING      | 1 day ago
            4. RA-1008 | Sakshi Patil (India)       | Score: 86 | APPROVED     | 9 days ago
            5. RA-1006 | Emma Brown (Australia)     | Score: 92 | UNDER_REVIEW | 25 days ago
            """;

    // ===== 8. RULE GOVERNANCE =====

    private static final String ENABLED_RULES = """
            Enabled risk rules: 6 of 6 (all rules are enabled)
            1. High Debt Ratio     — Debt to Income Ratio above 0.60          | Threshold: 60
            2. Low Credit Score    — Credit Score below 650                   | Threshold: 650
            3. PEP Verification    — Enhanced due diligence required          | Threshold: 1
            4. AML Screening       — AML check must be passed                 | Threshold: 1
            5. Large Loan Amount   — Approval needed above limit              | Threshold: 5,000,000
            6. Income Verification — Income proof is mandatory                | Threshold: 300,000
            Disabled rules: 0
            """;

    private static final String ALL_RULES = """
            All risk rules (6 total):
            | # | Rule Name           | Description                         | Threshold  | Status  |
            |---|---------------------|-------------------------------------|------------|---------|
            | 1 | High Debt Ratio     | Debt to Income Ratio above 0.60     |         60 | ENABLED |
            | 2 | Low Credit Score    | Credit Score below 650              |        650 | ENABLED |
            | 3 | PEP Verification    | Enhanced due diligence required     |          1 | ENABLED |
            | 4 | AML Screening       | AML check must be passed            |          1 | ENABLED |
            | 5 | Large Loan Amount   | Approval needed above limit         |  5,000,000 | ENABLED |
            | 6 | Income Verification | Income proof is mandatory           |    300,000 | ENABLED |
            """;

    // ===== 9. COMBINED BUSINESS QUESTIONS =====

    private static final String COUNTRY_SUMMARY = """
            Country-wise summary (total cases | high-risk count | avg risk score):
            | Country      | Total | High-Risk | Avg Risk Score |
            |--------------|-------|-----------|----------------|
            | Australia    |   1   |     1     |      92.0      |
            | Canada       |   1   |     1     |      88.0      |
            | India        |   1   |     1     |      86.0      |
            | South Korea  |   1   |     1     |      78.0      |
            | Zimbabwe     |   1   |     1     |      72.0      |
            | USA          |   1   |     0     |      58.0      |
            | China        |   1   |     0     |      52.0      |
            | Argentina    |   1   |     0     |      32.0      |
            | Brazil       |   1   |     0     |      18.0      |
            """;

    private static final String CUSTOMER_TYPE_AML_PEP = """
            AML and PEP counts by customer type:
            - INDIVIDUAL (8 cases): AML flagged = 2 (Alice Johnson / Canada, Emma Brown / Australia)
                                    PEP flagged = 2 (Hwang Min-jun / China, Sakshi Patil / India)
            - BUSINESS   (1 case):  AML flagged = 0, PEP flagged = 0
            """;

    private static final String ASSESSOR_PERFORMANCE = """
            Assessor performance (cases | approved | approval rate | avg risk score):
            | Assessor        | Cases | Approved | Approval Rate | Avg Risk Score |
            |-----------------|-------|----------|---------------|----------------|
            | David Wilson    |   1   |    1     |    100.0%     |      58.0      |
            | Paul Walker     |   1   |    1     |    100.0%     |      86.0      |
            | Rachel Lee      |   3   |    0     |      0.0%     |      65.3      |
            | Emily Davis     |   1   |    0     |      0.0%     |      78.0      |
            | Sarah Brown     |   1   |    0     |      0.0%     |      88.0      |
            | Steve Thompson  |   1   |    0     |      0.0%     |      52.0      |
            | Marc Johnson    |   1   |    0     |      0.0%     |      18.0      |
            """;

    private static final String RISK_CATEGORY_LOAN_EXPOSURE = """
            Total loan exposure by risk category:
            - HIGH:   $3,750,000 (5 cases: RA-1002=$1.2M, RA-1004=$700K, RA-1006=$450K, RA-1008=$900K, RA-1009=$500K)
            - MEDIUM: $1,350,000 (2 cases: RA-1001=$750K, RA-1005=$600K)
            - LOW:      $800,000 (2 cases: RA-1003=$300K, RA-1007=$500K)
            Total portfolio loan exposure: $5,900,000
            """;

    // ===== APPLICATION DETAILS =====

    private static final String DETAILS_RA_1001 = "RA-1001 | John Smith | USA | BUSINESS / BUSINESS_OWNER | Income: $1,500,000 | Loan: $750,000 | Existing Loan: $250,000 | DTI: 0.55 | Credit: 680 | AML: No | PEP: No | Risk Score: 58 | MEDIUM | Collateral: PROPERTY | Status: APPROVED | Assessed by: David Wilson | Created: 3 days ago";
    private static final String DETAILS_RA_1002 = "RA-1002 | Alice Johnson | Canada | INDIVIDUAL / SELF_EMPLOYED | Income: $2,000,000 | Loan: $1,200,000 | Existing Loan: $700,000 | DTI: 0.95 | Credit: 570 | AML: YES | PEP: No | Risk Score: 88 | HIGH | Collateral: NONE | Status: UNDER_REVIEW | Assessed by: Sarah Brown | Created: 12 hours ago";
    private static final String DETAILS_RA_1003 = "RA-1003 | Sophia Miller | Brazil | INDIVIDUAL / SALARIED | Income: $1,200,000 | Loan: $300,000 | Existing Loan: $50,000 | DTI: 0.29 | Credit: 780 | AML: No | PEP: No | Risk Score: 18 | LOW | Collateral: VEHICLE | Status: REJECTED | Assessed by: Marc Johnson | Created: 10 days ago";
    private static final String DETAILS_RA_1004 = "RA-1004 | Lee Ji-Kyung | South Korea | INDIVIDUAL / SELF_EMPLOYED | Income: $900,000 | Loan: $700,000 | Existing Loan: $400,000 | DTI: 0.72 | Credit: 610 | AML: No | PEP: No | Risk Score: 78 | HIGH | Collateral: PROPERTY | Status: PENDING | Assessed by: Emily Davis | Created: 1 day ago";
    private static final String DETAILS_RA_1005 = "RA-1005 | Hwang Min-jun | China | INDIVIDUAL / SALARIED | Income: $2,500,000 | Loan: $600,000 | Existing Loan: $100,000 | DTI: 0.28 | Credit: 820 | AML: No | PEP: YES | Risk Score: 52 | MEDIUM | Collateral: NONE | Status: PENDING | Assessed by: Steve Thompson | Created: 16 days ago";
    private static final String DETAILS_RA_1006 = "RA-1006 | Emma Brown | Australia | INDIVIDUAL / SELF_EMPLOYED | Income: $750,000 | Loan: $450,000 | Existing Loan: $300,000 | DTI: 0.85 | Credit: 560 | AML: YES | PEP: No | Risk Score: 92 | HIGH | Collateral: PROPERTY | Status: UNDER_REVIEW | Assessed by: Rachel Lee | Created: 25 days ago";
    private static final String DETAILS_RA_1007 = "RA-1007 | William Martinez | Argentina | INDIVIDUAL / SALARIED | Income: $1,800,000 | Loan: $500,000 | Existing Loan: $200,000 | DTI: 0.39 | Credit: 740 | AML: No | PEP: No | Risk Score: 32 | LOW | Collateral: VEHICLE | Status: REJECTED | Assessed by: Rachel Lee | Created: 18 days ago";
    private static final String DETAILS_RA_1008 = "RA-1008 | Sakshi Patil | India | INDIVIDUAL / SALARIED | Income: $1,100,000 | Loan: $900,000 | Existing Loan: $600,000 | DTI: 0.82 | Credit: 590 | AML: No | PEP: YES | Risk Score: 86 | HIGH | Collateral: NONE | Status: APPROVED | Assessed by: Paul Walker | Created: 9 days ago";
    private static final String DETAILS_RA_1009 = "RA-1009 | Stefan Taylor | Zimbabwe | INDIVIDUAL / SELF_EMPLOYED | Income: $1,100,000 | Loan: $500,000 | Existing Loan: $250,000 | DTI: 0.68 | Credit: 590 | AML: No | PEP: No | Risk Score: 72 | HIGH | Collateral: PROPERTY | Status: UNDER_REVIEW | Assessed by: Rachel Lee | Created: 2 days ago";

    // ========== ROUTING ==========

    public String resolveAnswer(String question) {

        String q = question.toLowerCase(Locale.ROOT);

        // --- Application-level lookup (specific app number) ---
        String appNum = extractApplicationNumber(question);
        if (appNum != null) {
            return getApplicationDetails(appNum);
        }

        // --- Combined business questions ---
        if (q.contains("country") && (q.contains("total") || q.contains("high-risk") || q.contains("high risk")) && (q.contains("each") || q.contains("per") || q.contains("by"))) {
            return COUNTRY_SUMMARY;
        }
        if (q.contains("country") && (q.contains("avg") || q.contains("average")) && (q.contains("risk score") || q.contains("risk_score")) && (q.contains("each") || q.contains("per") || q.contains("by"))) {
            return COUNTRY_SUMMARY;
        }
        if (q.contains("customer type") && (q.contains("aml") || q.contains("pep"))) {
            return CUSTOMER_TYPE_AML_PEP;
        }
        if (q.contains("assessor") && (q.contains("approval") || q.contains("rate") || q.contains("average") || q.contains("performance"))) {
            return ASSESSOR_PERFORMANCE;
        }
        if (q.contains("risk categor") && q.contains("loan") && (q.contains("exposure") || q.contains("total") || q.contains("each"))) {
            return RISK_CATEGORY_LOAN_EXPOSURE;
        }

        // --- Time-based / trend questions (run BEFORE generic count/total) ---
        if (q.contains("trend") || q.contains("over time") || q.contains("month over month") || q.contains("per day") || q.contains("by week") || q.contains("per week")) {
            return TREND_OVERVIEW;
        }
        if (q.contains("last 30 days") || q.contains("30 days")) {
            return TREND_OVERVIEW;
        }

        // --- Case volume questions ---
        if ((q.contains("how many total") || (q.contains("total") && q.contains("assessment"))) && !q.contains("loan")) {
            return TOTAL_ASSESSMENTS;
        }
        if (q.contains("how many") && (q.contains("assessment") || q.contains("case") || q.contains("application")) && !q.contains("week") && !q.contains("month") && !q.contains("status") && !q.contains("aml") && !q.contains("pep") && !q.contains("high") && !q.contains("credit") && !q.contains("loan") && !q.contains("assessor") && !q.contains("assessed") && !q.contains("collateral")) {
            return TOTAL_ASSESSMENTS;
        }
        if (q.contains("created") && q.contains("week")) {
            return THIS_WEEK_APPLICATIONS;
        }
        if (q.contains("created") && q.contains("month")) {
            return THIS_MONTH_APPLICATIONS;
        }
        if (q.contains("approved") && q.contains("rejected") && q.contains("pending")) {
            return STATUS_BREAKDOWN;
        }
        if ((q.contains("status") || q.contains("breakdown")) && (q.contains("cases") || q.contains("applications")) && !q.contains("risk score") && !q.contains("credit") && !q.contains("dti") && !q.contains("debt")) {
            return STATUS_BREAKDOWN;
        }
        if ((q.contains("high-risk") || q.contains("high risk")) && q.contains("country")) {
            return COUNTRY_HIGH_RISK;
        }
        if ((q.contains("high-risk") || q.contains("high risk")) && (q.contains("how many") || q.contains("currently") || (q.contains("total") && !q.contains("loan") && !q.contains("existing")) || (q.contains("count") && !q.contains("country")))) {
            return HIGH_RISK_COUNT;
        }
        if ((q.contains("assessed by") || q.contains("each user") || q.contains("each assessor") || q.contains("per user") || q.contains("per assessor") || (q.contains("assessor") && q.contains("how many"))) && !q.contains("approval") && !q.contains("rate")) {
            return CASES_BY_ASSESSOR;
        }
        if (q.contains("collateral")) {
            return CASES_BY_COLLATERAL;
        }

        // --- Risk quality questions ---
        if ((q.contains("average") || q.contains("avg") || q.contains("show")) && (q.contains("risk score") || q.contains("risk_score")) && (q.contains("categ") || q.contains("by risk"))) {
            return RISK_SCORE_BY_CATEGORY;
        }
        if ((q.contains("average") || q.contains("avg")) && q.contains("risk") && q.contains("customer type")) {
            return AVG_RISK_BY_CUSTOMER_TYPE;
        }
        if ((q.contains("average") || q.contains("avg")) && (q.contains("risk score") || q.contains("risk_score"))) {
            return AVERAGE_RISK_SCORE;
        }
        if (q.contains("top 10") || q.contains("top ten") || q.contains("highest risk application") || q.contains("highest risk app")) {
            return TOP_HIGHEST_RISK;
        }
        if (q.contains("aml") && q.contains("pep")) {
            return AML_AND_PEP;
        }
        if (q.contains("aml")) {
            return AML_FLAGGED;
        }
        if (q.contains("pep")) {
            return PEP_FLAGGED;
        }

        // --- Financial exposure questions ---
        if ((q.contains("existing loan") || q.contains("existing_loan")) && (q.contains("high") || q.contains("high-risk"))) {
            return EXISTING_LOAN_HIGH_RISK;
        }
        if (q.contains("total") && (q.contains("loan") || q.contains("loan_amount")) && !q.contains("existing") && !q.contains("existing_loan")) {
            return TOTAL_LOAN_AMOUNT;
        }
        if ((q.contains("average") || q.contains("avg")) && q.contains("loan") && q.contains("categ")) {
            return AVG_LOAN_BY_CATEGORY;
        }
        if ((q.contains("debt") || q.contains("dti")) && q.contains("status")) {
            return DTI_BY_STATUS;
        }
        if ((q.contains("highest") || q.contains("top")) && (q.contains("debt") || q.contains("dti"))) {
            return HIGHEST_DTI;
        }
        if (q.contains("income") && q.contains("loan") && (q.contains("compare") || q.contains("vs") || q.contains("versus") || q.contains("against"))) {
            return INCOME_VS_LOAN;
        }

        // --- Customer segmentation questions ---
        if ((q.contains("customer type") || q.contains("customer_type")) && (q.contains("aml") || q.contains("pep"))) {
            return CUSTOMER_TYPE_AML_PEP;
        }
        if ((q.contains("average") || q.contains("avg")) && (q.contains("credit") || q.contains("credit_score") || q.contains("credit score")) && q.contains("country")) {
            return AVG_CREDIT_BY_COUNTRY;
        }
        if ((q.contains("average") || q.contains("avg")) && q.contains("risk") && (q.contains("customer type") || q.contains("customer_type"))) {
            return AVG_RISK_BY_CUSTOMER_TYPE;
        }
        if ((q.contains("customer type") || q.contains("customer_type")) && !q.contains("aml") && !q.contains("pep")) {
            return CASES_BY_CUSTOMER_TYPE;
        }
        if (q.contains("employment type")) {
            return CASES_BY_EMPLOYMENT_TYPE;
        }
        if (q.contains("by country") || (q.contains("count") && q.contains("country")) || (q.contains("how many") && q.contains("country"))) {
            return CASES_BY_COUNTRY;
        }
        if (q.contains("highest") && (q.contains("high-risk") || q.contains("high risk")) && q.contains("country")) {
            return COUNTRY_HIGH_RISK;
        }
        if ((q.contains("high-risk") || q.contains("high risk")) && q.contains("country")) {
            return COUNTRY_HIGH_RISK;
        }

        // --- Credit and affordability questions ---
        if ((q.contains("average") || q.contains("avg")) && q.contains("credit") && q.contains("categ")) {
            return CREDIT_SCORE_BY_CATEGORY;
        }
        if ((q.contains("credit score") || q.contains("credit_score")) && (q.contains("below") || q.contains("600") || q.contains("low"))) {
            return LOW_CREDIT_SCORE;
        }
        if (q.contains("loan") && (q.contains("greater") || q.contains("more") || q.contains("higher") || q.contains("exceed")) && q.contains("income")) {
            return LOAN_GREATER_THAN_INCOME;
        }
        if ((q.contains("debt") || q.contains("dti")) && (q.contains("distribution") || q.contains("band") || q.contains("range"))) {
            return DTI_DISTRIBUTION;
        }
        if (q.contains("status") && q.contains("credit") && (q.contains("lowest") || q.contains("average") || q.contains("avg"))) {
            return LOWEST_CREDIT_BY_STATUS;
        }

        // --- Fallback for unmatched generic count/total questions ---
        if (q.contains("how many") && (q.contains("assessment") || q.contains("case") || q.contains("application"))) {
            return TOTAL_ASSESSMENTS;
        }
        if ((q.contains("rule") || q.contains("rules")) && (q.contains("disabled") || q.contains("vs") || q.contains("versus") || q.contains("how many"))) {
            return ENABLED_RULES;
        }
        if (q.contains("risk rule") || q.contains("risk_rule") || (q.contains("rule") && (q.contains("threshold") || q.contains("audit") || q.contains("description") || q.contains("list") || q.contains("show") || q.contains("all")))) {
            return ALL_RULES;
        }

        // --- Lookup questions ---
        if (q.contains("latest") && (q.contains("high-risk") || q.contains("high risk"))) {
            return LATEST_HIGH_RISK;
        }
        if (q.contains("latest") || q.contains("recent") || q.contains("last 10") || q.contains("show all")) {
            return LATEST_APPLICATIONS;
        }
        if ((q.contains("assessed by") || q.contains("cases by") || q.contains("assigned to")) && q.contains("user")) {
            return CASES_BY_ASSESSOR;
        }

        // --- Fallback for unmatched generic count/total questions ---
        if (q.contains("how many") && (q.contains("assessment") || q.contains("case") || q.contains("application"))) {
            return TOTAL_ASSESSMENTS;
        }

        return null;

    }

    private String getApplicationDetails(String appNum) {

        return switch (appNum.toUpperCase()) {
            case "RA-1001" -> DETAILS_RA_1001;
            case "RA-1002" -> DETAILS_RA_1002;
            case "RA-1003" -> DETAILS_RA_1003;
            case "RA-1004" -> DETAILS_RA_1004;
            case "RA-1005" -> DETAILS_RA_1005;
            case "RA-1006" -> DETAILS_RA_1006;
            case "RA-1007" -> DETAILS_RA_1007;
            case "RA-1008" -> DETAILS_RA_1008;
            case "RA-1009" -> DETAILS_RA_1009;
            default -> "Application " + appNum + " not found. Available applications: RA-1001 through RA-1009.";
        };

    }

    private String extractApplicationNumber(String question) {

        Pattern pattern = Pattern.compile("(RA-\\d{4})", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(question);
        return matcher.find() ? matcher.group(1).toUpperCase() : null;

    }

}
















