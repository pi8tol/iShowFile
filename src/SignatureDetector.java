import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.io.IOException;
import java.io.InputStream;

public class SignatureDetector {

    static byte[] pdfSignature = {
        0x25, 0x50, 0x44, 0x46
    };

    static byte[] pngSignature = {
        (byte) 0x89, 0x50, 0x4E, 0x47,
        0x0D, 0x0A, 0x1A, 0x0A
    };

    static byte[] jpegSignature = {
        (byte) 0xFF, (byte) 0xD8, (byte) 0xFF
    };

    static byte[] gif87Signature = {
        0x47, 0x49, 0x46, 0x38, 0x37, 0x61
    };

    static byte[] gif89Signature = {
        0x47, 0x49, 0x46, 0x38, 0x39, 0x61
    };

    static byte[] zipSignature = {
        0x50, 0x4B, 0x03, 0x04
    };

    static byte[] exeSignature = {
        0x4D, 0x5A
    };

    static Path reportPath = Path.of("reports", "scan-report.csv");

    public static boolean isMatch(byte[] expected, byte[] actual) {

        if (actual.length < expected.length) {
            return false;
        }

        for (int i = 0; i < expected.length; i++) {
            if (expected[i] != actual[i]) {
                return false;
            }
        }

        return true;
    }

    public static String detectFormat(byte[] actual) {

        if (isMatch(pdfSignature, actual)) {
            return "PDF";
        }

        if (isMatch(pngSignature, actual)) {
            return "PNG";
        }

        if (isMatch(jpegSignature, actual)) {
            return "JPEG";
        }

        if (isMatch(gif87Signature, actual)
                || isMatch(gif89Signature, actual)) {
            return "GIF";
        }

        if (isMatch(zipSignature, actual)) {
            return "ZIP";
        }

        if (isMatch(exeSignature, actual)) {
            return "EXE";
        }

        return "Unknown";
    }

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

    public static byte[] readSignature(Path filePath) throws IOException {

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

    public static String csvEscape(String value) {

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    public static void saveCSVReport(
            String fileName,
            long fileSize,
            String expectedFormat,
            String actualFormat,
            String status,
            String risk,
            String hexSignature) throws IOException {

        Files.createDirectories(reportPath.getParent());

        boolean hasContent = Files.exists(reportPath)
                && Files.size(reportPath) > 0;

        if (!hasContent) {

            String header = "Filename,Size (bytes),Claimed Type,"
                    + "Detected Type,Status,Risk,Magic Bytes\n";

            Files.writeString(
                reportPath,
                header,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        }

        String row =
                csvEscape(fileName) + ","
                + fileSize + ","
                + csvEscape(expectedFormat) + ","
                + csvEscape(actualFormat) + ","
                + csvEscape(status) + ","
                + csvEscape(risk) + ","
                + csvEscape(hexSignature) + "\n";

        Files.writeString(
            reportPath,
            row,
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    public static void scanFile(Path filePath) {

        try {

            byte[] signature = readSignature(filePath);
            long fileSize = Files.size(filePath);

            String actualFormat = detectFormat(signature);
            String expectedFormat = getExpectedFormat(filePath);

            String status;
            String risk;
            String explanation;

            if (fileSize == 0) {

                status = "EMPTY FILE";
                risk = "UNDETERMINED";
                explanation = "The file contains no data.";

            } else if (actualFormat.equals("Unknown")) {

                status = "UNKNOWN FORMAT";
                risk = "UNDETERMINED";
                explanation = "Signature is not recognized.";

            } else if (expectedFormat.equals("Unknown")) {

                status = "UNSUPPORTED EXTENSION";
                risk = "LOW";
                explanation = "Detected format, but extension is unsupported.";

            } else if (actualFormat.equals(expectedFormat)) {

                status = "MATCH";
                risk = "LOW";
                explanation = "Extension matches the detected signature.";

            } else {

                status = "MISMATCH DETECTED";
                risk = "MEDIUM";
                explanation = "Extension does not match the detected signature.";
            }

            String hexSignature = toHexSignature(signature);

            System.out.println();
            System.out.println("------------------------------------------");
            System.out.println("File          : " + filePath.getFileName());
            System.out.println("File size     : " + fileSize + " bytes");
            System.out.println("Claimed type  : " + expectedFormat);
            System.out.println("Detected type : " + actualFormat);
            System.out.println("Magic bytes   : " + hexSignature);
            System.out.println("Status        : " + status);
            System.out.println("Risk level    : " + risk);
            System.out.println("Explanation   : " + explanation);
            System.out.println("------------------------------------------");

            saveCSVReport(
                filePath.getFileName().toString(),
                fileSize,
                expectedFormat,
                actualFormat,
                status,
                risk,
                hexSignature
            );

            System.out.println("CSV report saved to: " + reportPath);

        } catch (IOException e) {

            System.out.println(
                "Could not scan " + filePath + ": " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        if (args.length == 0) {

            System.out.println("Usage: java SignatureDetector <file-path>");
            return;
        }

        Path filePath = Path.of(args[0]);

        if (!Files.exists(filePath)) {

            System.out.println("File does not exist: " + filePath);
            return;
        }

        if (!Files.isRegularFile(filePath)) {

            System.out.println("Please provide a regular file.");
            return;
        }

        System.out.println();
        System.out.println("==========================================");
        System.out.println("          FILE TYPE DETECTIVE");
        System.out.println("==========================================");

        scanFile(filePath);

        System.out.println();
        System.out.println("Scan complete.");
    }
}
