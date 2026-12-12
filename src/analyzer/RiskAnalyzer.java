
package analyzer;

import model.ScanResult;

public class RiskAnalyzer {

    public static ScanResult analyze(ScanResult result) {

        String expected = result.getExpectedFormat();
        String actual = result.getActualFormat();
        long size = result.getFileSize();

        // Case 1: Empty file
        if (size == 0) {

            result.setAssessment(
                    "EMPTY FILE",
                    "UNDETERMINED",
                    "The file is empty and contains no signature."
            );

        }

        // Case 2: Unknown signature
        else if (actual.equals("Unknown")) {

            result.setAssessment(
                    "UNKNOWN FORMAT",
                    "UNDETERMINED",
                    "The file signature does not match any supported format."
            );

        }

        // Case 3: Unsupported extension
        else if (expected.equals("Unknown")) {

            result.setAssessment(
                    "UNSUPPORTED EXTENSION",
                    "LOW",
                    "The file has a recognized signature but an unsupported extension."
            );

        }

        // Case 4: Extension matches signature
        else if (expected.equals(actual)) {

            result.setAssessment(
                    "MATCH",
                    "LOW",
                    "The file extension matches its detected signature."
            );

        }

        // Case 5: Extension mismatch
        else {

            result.setAssessment(
                    "MISMATCH DETECTED",
                    "MEDIUM",
                    "The file extension does not match its detected signature."
            );

        }

        return result;
    }
}

