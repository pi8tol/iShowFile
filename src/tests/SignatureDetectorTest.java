package tests;

import detector.SignatureDetector;
import scanner.FileScanner;
import java.nio.file.Path;

public class SignatureDetectorTest {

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

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("     FILE TYPE DETECTIVE TESTS");
        System.out.println("======================================\n");

        // Test 1: PDF detection
        byte[] pdf = {
            0x25, 0x50, 0x44, 0x46
        };

        check(
            "Detect PDF",
            SignatureDetector.detectFormat(pdf).equals("PDF")
        );

        // Test 2: PNG detection
        byte[] png = {
            (byte) 0x89, 0x50, 0x4E, 0x47,
            0x0D, 0x0A, 0x1A, 0x0A
        };

        check(
            "Detect PNG",
            SignatureDetector.detectFormat(png).equals("PNG")
        );

        // Test 3: JPEG detection
        byte[] jpeg = {
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF
        };

        check(
            "Detect JPEG",
            SignatureDetector.detectFormat(jpeg).equals("JPEG")
        );

        // Test 4: GIF89a detection
        byte[] gif89 = {
            0x47, 0x49, 0x46, 0x38, 0x39, 0x61
        };

        check(
            "Detect GIF89a",
            SignatureDetector.detectFormat(gif89).equals("GIF")
        );

        // Test 5: GIF87a detection
        byte[] gif87 = {
            0x47, 0x49, 0x46, 0x38, 0x37, 0x61
        };

        check(
            "Detect GIF87a",
            SignatureDetector.detectFormat(gif87).equals("GIF")
        );

        // Test 6: ZIP detection
        byte[] zip = {
            0x50, 0x4B, 0x03, 0x04
        };

        check(
            "Detect ZIP",
            SignatureDetector.detectFormat(zip).equals("ZIP")
        );

        // Test 7: EXE detection
        byte[] exe = {
            0x4D, 0x5A
        };

        check(
            "Detect EXE",
            SignatureDetector.detectFormat(exe).equals("EXE")
        );

        // Test 8: Unknown format
        byte[] unknown = {
            0x01, 0x02, 0x03, 0x04
        };

        check(
            "Detect unknown format",
            SignatureDetector.detectFormat(unknown).equals("Unknown")
        );

        // Test 9: Matching signatures
        check(
            "Matching signatures",
            SignatureDetector.isMatch(pdf, pdf)
        );

        // Test 10: Mismatching signatures
        check(
            "Reject mismatching signatures",
            !SignatureDetector.isMatch(pdf, zip)
        );

        // Test 11: Too-short signature
        byte[] shortBytes = {
            0x25, 0x50
        };

        check(
            "Reject too-short bytes",
            !SignatureDetector.isMatch(pdf, shortBytes)
        );

        // Test 12: PDF extension
        check(
            "Recognize PDF extension",
            FileScanner.getExpectedFormat(
                Path.of("document.pdf")
            ).equals("PDF")
        );

        // Test 13: JPG extension
        check(
            "Recognize JPG extension",
            FileScanner.getExpectedFormat(
                Path.of("photo.jpg")
            ).equals("JPEG")
        );

        // Test 14: Unsupported extension
        check(
            "Recognize unsupported extension",
            FileScanner.getExpectedFormat(
                Path.of("document.txt")
            ).equals("Unknown")
        );

        // Summary
        System.out.println("\n======================================");
        System.out.println("           TEST SUMMARY");
        System.out.println("======================================");

        System.out.println("Passed : " + passed);
        System.out.println("Failed : " + failed);
        System.out.println("Total  : " + (passed + failed));

        if (failed > 0) {

            throw new AssertionError("Some tests failed!");

        } else {

            System.out.println("\nAll tests passed successfully!");
        }
    }
}
