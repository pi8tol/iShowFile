
package scanner;

import analyzer.RiskAnalyzer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import detector.SignatureDetector;
import model.ScanResult;

public class FileScanner {

    public static String getExpectedFormat(Path filePath) {

        String fileName = filePath.getFileName()
                .toString()
                .toLowerCase();

        if (fileName.endsWith(".pdf")) {
            return "PDF";
        }

        if (fileName.endsWith(".png")) {
            return "PNG";
        }

        if (fileName.endsWith(".jpg")
                || fileName.endsWith(".jpeg")) {
            return "JPEG";
        }

        if (fileName.endsWith(".gif")) {
            return "GIF";
        }

        if (fileName.endsWith(".zip")) {
            return "ZIP";
        }

        if (fileName.endsWith(".exe")) {
            return "EXE";
        }

        return "Unknown";
    }

    public static byte[] readSignature(Path filePath)
            throws IOException {

        try (InputStream input = Files.newInputStream(filePath)) {
            return input.readNBytes(8);
        }
    }

    public static String toHexSignature(byte[] bytes) {

        StringBuilder hex = new StringBuilder();

        for (int i = 0; i < bytes.length; i++) {

            hex.append(String.format("%02X", bytes[i] & 0xFF));

            if (i < bytes.length - 1) {
                hex.append(" ");
            }
        }

        return hex.toString();
    }

    public static ScanResult scanFile(Path filePath)
            throws IOException {

        byte[] signature = readSignature(filePath);

        long fileSize = Files.size(filePath);

        String actualFormat =
                SignatureDetector.detectFormat(signature);

        String expectedFormat =
                getExpectedFormat(filePath);

        String hexSignature =
                toHexSignature(signature);

        ScanResult result = new ScanResult(
                filePath.getFileName().toString(),
                fileSize,
                expectedFormat,
                actualFormat,
                "PENDING",
                "PENDING",
                "Risk analysis not performed yet.",
                hexSignature
        );
	return  RiskAnalyzer.analyze(result);
    }
}

