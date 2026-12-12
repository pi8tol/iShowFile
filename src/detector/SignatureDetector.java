
package detector;

public class SignatureDetector {

    private static final byte[] PDF_SIGNATURE = {
        0x25, 0x50, 0x44, 0x46
    };

    private static final byte[] PNG_SIGNATURE = {
        (byte) 0x89, 0x50, 0x4E, 0x47,
        0x0D, 0x0A, 0x1A, 0x0A
    };

    private static final byte[] JPEG_SIGNATURE = {
        (byte) 0xFF, (byte) 0xD8, (byte) 0xFF
    };

    private static final byte[] GIF87_SIGNATURE = {
        0x47, 0x49, 0x46, 0x38, 0x37, 0x61
    };

    private static final byte[] GIF89_SIGNATURE = {
        0x47, 0x49, 0x46, 0x38, 0x39, 0x61
    };

    private static final byte[] ZIP_SIGNATURE = {
        0x50, 0x4B, 0x03, 0x04
    };

    private static final byte[] EXE_SIGNATURE = {
        0x4D, 0x5A
    };

    public static boolean isMatch(byte[] expected, byte[] actual) {

        if (actual == null || expected == null) {
            return false;
        }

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

        if (isMatch(PDF_SIGNATURE, actual)) {
            return "PDF";
        }

        if (isMatch(PNG_SIGNATURE, actual)) {
            return "PNG";
        }

        if (isMatch(JPEG_SIGNATURE, actual)) {
            return "JPEG";
        }

        if (isMatch(GIF87_SIGNATURE, actual)
                || isMatch(GIF89_SIGNATURE, actual)) {
            return "GIF";
        }

        if (isMatch(ZIP_SIGNATURE, actual)) {
            return "ZIP";
        }

        if (isMatch(EXE_SIGNATURE, actual)) {
            return "EXE";
        }

        return "Unknown";
    }
}

