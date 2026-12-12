
package tests;

import analyzer.RiskAnalyzer;
import model.ScanResult;

public class RiskAnalyzerTest {

    static int passed = 0;
    static int failed = 0;

    public static void check(String testName, boolean result) {

        if (result) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.out.println("[FAIL] " + testName);
            failed++;
        }
    }

    public static ScanResult createResult(
            long size,
            String expected,
            String actual) {

        return new ScanResult(
                "test.file",
                size,
                expected,
                actual,
                "PENDING",
                "PENDING",
                "Pending",
                "00 11 22"
        );
    }

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("       RISK ANALYZER TESTS");
        System.out.println("======================================");

        // Test 1: Empty file
        ScanResult empty = createResult(0, "PDF", "Unknown");
        RiskAnalyzer.analyze(empty);

        check("Empty file detection",
                empty.getStatus().equals("EMPTY FILE")
                && empty.getRisk().equals("UNDETERMINED"));

        // Test 2: Unknown signature
        ScanResult unknown = createResult(100, "PDF", "Unknown");
        RiskAnalyzer.analyze(unknown);

        check("Unknown format detection",
                unknown.getStatus().equals("UNKNOWN FORMAT")
                && unknown.getRisk().equals("UNDETERMINED"));

        // Test 3: Unsupported extension
        ScanResult unsupported = createResult(100, "Unknown", "PDF");
        RiskAnalyzer.analyze(unsupported);

        check("Unsupported extension detection",
                unsupported.getStatus().equals("UNSUPPORTED EXTENSION")
                && unsupported.getRisk().equals("LOW"));

        // Test 4: Matching extension and signature
        ScanResult matching = createResult(100, "PDF", "PDF");
        RiskAnalyzer.analyze(matching);

        check("Matching extension",
                matching.getStatus().equals("MATCH")
                && matching.getRisk().equals("LOW"));

        // Test 5: Extension mismatch
        ScanResult mismatch = createResult(100, "JPG", "PDF");
        RiskAnalyzer.analyze(mismatch);

        check("Extension mismatch",
                mismatch.getStatus().equals("MISMATCH DETECTED")
                && mismatch.getRisk().equals("MEDIUM"));

        System.out.println();
        System.out.println("======================================");
        System.out.println("           TEST SUMMARY");
        System.out.println("======================================");

        System.out.println("Passed : " + passed);
        System.out.println("Failed : " + failed);
        System.out.println("Total  : " + (passed + failed));

        if (failed == 0) {
            System.out.println("\nAll risk analyzer tests passed!");
        }
    }
}

