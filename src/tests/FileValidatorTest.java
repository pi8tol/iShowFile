
package tests;

import validator.FileValidator;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.CRC32;
import java.util.zip.DeflaterOutputStream;

public class FileValidatorTest {

    static int passed = 0;
    static int failed = 0;

    private static final byte[] PNG_SIGNATURE = {
        (byte) 0x89, 0x50, 0x4E, 0x47,
        0x0D, 0x0A, 0x1A, 0x0A
    };

    public static void check(String name, boolean result) {
        if (result) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }

    private static byte[] compress(byte[] data) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (DeflaterOutputStream deflater =
                     new DeflaterOutputStream(output)) {
            deflater.write(data);
        }

        return output.toByteArray();
    }

    private static byte[] createImageData() throws IOException {
        return compress(new byte[] {
            0, (byte) 255, 0, 0
        });
    }

    private static void writeChunk(
            DataOutputStream output,
            String type,
            byte[] data,
            boolean corruptCRC) throws IOException {

        byte[] typeBytes = type.getBytes("US-ASCII");

        output.writeInt(data.length);
        output.write(typeBytes);
        output.write(data);

        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(data);

        long crcValue = crc.getValue();

        if (corruptCRC) {
            crcValue ^= 1;
        }

        output.writeInt((int) crcValue);
    }

    private static byte[] createPng(
            boolean includeIHDR,
            byte[] imageData,
            boolean includeIEND,
            boolean corruptCRC) throws IOException {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.write(PNG_SIGNATURE);

            byte[] ihdr = {
                0, 0, 0, 1,
                0, 0, 0, 1,
                8, 2, 0, 0, 0
            };

            if (includeIHDR) {
                writeChunk(output, "IHDR", ihdr, corruptCRC);
            }

            if (imageData != null) {
                writeChunk(output, "IDAT", imageData, false);
            }

            if (includeIEND) {
                writeChunk(output, "IEND", new byte[0], false);
            }
        }

        return bytes.toByteArray();
    }

    private static byte[] createPngWithExtraChunk(
            String chunkType) throws IOException {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.write(PNG_SIGNATURE);

            byte[] ihdr = {
                0, 0, 0, 1,
                0, 0, 0, 1,
                8, 2, 0, 0, 0
            };

            writeChunk(output, "IHDR", ihdr, false);
            writeChunk(output, chunkType, new byte[] {1}, false);
            writeChunk(output, "IDAT", createImageData(), false);
            writeChunk(output, "IEND", new byte[0], false);
        }

        return bytes.toByteArray();
    }

    // Creates PNGs with custom colour type, bit depth and PLTE placement.
    private static byte[] createCustomPng(
            int bitDepth,
            int colorType,
            byte[] firstPalette,
            byte[] secondPalette,
            boolean paletteAfterIDAT) throws IOException {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.write(PNG_SIGNATURE);

            byte[] ihdr = {
                0, 0, 0, 1,
                0, 0, 0, 1,
                (byte) bitDepth,
                (byte) colorType,
                0, 0, 0
            };

            writeChunk(output, "IHDR", ihdr, false);

            if (firstPalette != null && !paletteAfterIDAT) {
                writeChunk(output, "PLTE", firstPalette, false);
            }

            byte[] rawImage;

            if (colorType == 3) {
                rawImage = new byte[] {0, 0};
            } else if (colorType == 0) {
                rawImage = new byte[] {0, (byte) 128};
            } else {
                rawImage = new byte[] {0, (byte) 255, 0, 0};
            }

            writeChunk(output, "IDAT", compress(rawImage), false);

            if (paletteAfterIDAT && firstPalette != null) {
                writeChunk(output, "PLTE", firstPalette, false);
            }

            if (secondPalette != null) {
                writeChunk(output, "PLTE", secondPalette, false);
            }

            writeChunk(output, "IEND", new byte[0], false);
        }

        return bytes.toByteArray();
    }

    // Creates PNGs for testing tRNS transparency validation.
    private static byte[] createTransparencyPng(int testCase)
            throws IOException {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.write(PNG_SIGNATURE);

            int bitDepth = 8;
            int colorType = 0;

            byte[] transparency;
            byte[] palette = null;
            byte[] rawImage;

            switch (testCase) {

                case 0:
                    colorType = 0;
                    transparency = new byte[] {0, (byte) 128};
                    rawImage = new byte[] {0, (byte) 128};
                    break;

                case 1:
                    colorType = 0;
                    transparency = new byte[] {(byte) 128};
                    rawImage = new byte[] {0, (byte) 128};
                    break;

                case 2:
                    colorType = 2;
                    transparency = new byte[] {
                        0, 100, 0, 100, 0, 100
                    };
                    rawImage = new byte[] {0, (byte) 255, 0, 0};
                    break;

                case 3:
                    colorType = 2;
                    transparency = new byte[] {
                        1, 0, 0, 100, 0, 100
                    };
                    rawImage = new byte[] {0, (byte) 255, 0, 0};
                    break;

                case 4:
                    colorType = 3;
                    bitDepth = 2;
                    palette = new byte[] {
                        (byte) 255, 0, 0,
                        0, (byte) 255, 0
                    };
                    transparency = new byte[] {0, (byte) 128};
                    rawImage = new byte[] {0, 0};
                    break;

                case 5:
                    colorType = 3;
                    bitDepth = 2;
                    transparency = new byte[] {0};
                    rawImage = new byte[] {0, 0};
                    break;

                case 6:
                    colorType = 6;
                    transparency = new byte[] {0, 100};
                    rawImage = new byte[] {
                        0, (byte) 255, 0, 0, (byte) 255
                    };
                    break;

                case 7:
                    colorType = 0;
                    transparency = new byte[] {0, (byte) 128};
                    rawImage = new byte[] {0, (byte) 128};
                    break;

                case 8:
                    colorType = 0;
                    transparency = new byte[] {0, (byte) 128};
                    rawImage = new byte[] {0, (byte) 128};
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unknown transparency test case"
                    );
            }

            byte[] ihdr = {
                0, 0, 0, 1,
                0, 0, 0, 1,
                (byte) bitDepth,
                (byte) colorType,
                0, 0, 0
            };

            writeChunk(output, "IHDR", ihdr, false);

            if (palette != null) {
                writeChunk(output, "PLTE", palette, false);
            }

            byte[] compressed = compress(rawImage);

            if (testCase == 7) {
                writeChunk(output, "IDAT", compressed, false);
                writeChunk(output, "tRNS", transparency, false);

            } else if (testCase == 8) {
                writeChunk(output, "tRNS", transparency, false);
                writeChunk(output, "tRNS", transparency, false);
                writeChunk(output, "IDAT", compressed, false);

            } else {
                writeChunk(output, "tRNS", transparency, false);
                writeChunk(output, "IDAT", compressed, false);
            }

            writeChunk(output, "IEND", new byte[0], false);
        }

        return bytes.toByteArray();
    }

    // Creates PNGs for testing structural chunk ordering.
    private static byte[] createStructuralPng(int testCase)
            throws IOException {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.write(PNG_SIGNATURE);

            byte[] ihdr = {
                0, 0, 0, 1,
                0, 0, 0, 1,
                8, 2, 0, 0, 0
            };

            byte[] compressed = createImageData();

            int midpoint = compressed.length / 2;

            byte[] firstHalf = Arrays.copyOfRange(
                    compressed, 0, midpoint
            );

            byte[] secondHalf = Arrays.copyOfRange(
                    compressed, midpoint, compressed.length
            );

            byte[] textData = {
                'K', 'e', 'y', 0, 'V'
            };

            switch (testCase) {

                case 0:
                    // IHDR is not the first chunk.
                    writeChunk(output, "tEXt", textData, false);
                    writeChunk(output, "IHDR", ihdr, false);
                    writeChunk(output, "IDAT", compressed, false);
                    writeChunk(output, "IEND", new byte[0], false);
                    break;

                case 1:
                    // Duplicate IHDR.
                    writeChunk(output, "IHDR", ihdr, false);
                    writeChunk(output, "IHDR", ihdr, false);
                    writeChunk(output, "IDAT", compressed, false);
                    writeChunk(output, "IEND", new byte[0], false);
                    break;

                case 2:
                    // Two consecutive IDAT chunks are valid.
                    writeChunk(output, "IHDR", ihdr, false);
                    writeChunk(output, "IDAT", firstHalf, false);
                    writeChunk(output, "IDAT", secondHalf, false);
                    writeChunk(output, "IEND", new byte[0], false);
                    break;

                case 3:
                    // An ancillary chunk separates two IDAT chunks.
                    writeChunk(output, "IHDR", ihdr, false);
                    writeChunk(output, "IDAT", firstHalf, false);
                    writeChunk(output, "tEXt", textData, false);
                    writeChunk(output, "IDAT", secondHalf, false);
                    writeChunk(output, "IEND", new byte[0], false);
                    break;

                case 4:
                    // Raw trailing bytes after IEND.
                    writeChunk(output, "IHDR", ihdr, false);
                    writeChunk(output, "IDAT", compressed, false);
                    writeChunk(output, "IEND", new byte[0], false);
                    output.write(new byte[] {1, 2, 3, 4});
                    break;

                case 5:
                    // A complete chunk after IEND.
                    writeChunk(output, "IHDR", ihdr, false);
                    writeChunk(output, "IDAT", compressed, false);
                    writeChunk(output, "IEND", new byte[0], false);
                    writeChunk(output, "tEXt", textData, false);
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unknown structural test case"
                    );
            }
        }

        return bytes.toByteArray();
    }

    private static boolean validate(byte[] data) throws IOException {
        Path tempFile = Files.createTempFile("png-test-", ".png");

        try {
            Files.write(tempFile, data);
            return FileValidator.isValidPng(tempFile);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    public static void main(String[] args) throws IOException {

        System.out.println("======================================");
        System.out.println("       PNG VALIDATOR TESTS");
        System.out.println("======================================");

        byte[] validPng = createPng(
                true, createImageData(), true, false
        );

        check("Valid PNG", validate(validPng));

        byte[] invalidSignature = validPng.clone();
        invalidSignature[0] = 0;

        check("Invalid PNG signature", !validate(invalidSignature));

        check("Missing IHDR",
                !validate(createPng(false, createImageData(), true, false)));

        check("Missing IDAT",
                !validate(createPng(true, null, true, false)));

        check("Missing IEND",
                !validate(createPng(true, createImageData(), false, false)));

        check("Corrupted CRC",
                !validate(createPng(true, createImageData(), true, true)));

        byte[] truncated = Arrays.copyOf(
                validPng, validPng.length - 1
        );

        check("Truncated PNG", !validate(truncated));

        byte[] invalidCompressedData = {1, 2, 3, 4, 5, 6};

        check("Corrupted compressed IDAT",
                !validate(createPng(
                        true, invalidCompressedData, true, false
                )));

        byte[] invalidFilterData = compress(new byte[] {
            5, (byte) 255, 0, 0
        });

        check("Invalid scanline filter",
                !validate(createPng(
                        true, invalidFilterData, true, false
                )));

        byte[] incorrectLengthData = compress(new byte[] {
            0, (byte) 255, 0
        });

        check("Incorrect decompressed length",
                !validate(createPng(
                        true, incorrectLengthData, true, false
                )));

        check("Unknown critical chunk",
                !validate(createPngWithExtraChunk("ABCD")));

        check("Invalid chunk name",
                !validate(createPngWithExtraChunk("AB1D")));

        // PLTE tests.
        byte[] validPalette = {
            (byte) 255, 0, 0
        };

        check("Valid PLTE in indexed PNG",
                validate(createCustomPng(
                        2, 3, validPalette, null, false
                )));

        check("Missing PLTE in indexed PNG",
                !validate(createCustomPng(
                        2, 3, null, null, false
                )));

        check("PLTE forbidden in grayscale PNG",
                !validate(createCustomPng(
                        8, 0, validPalette, null, false
                )));

        check("Duplicate PLTE",
                !validate(createCustomPng(
                        2, 3,
                        validPalette,
                        validPalette,
                        false
                )));

        check("PLTE after IDAT",
                !validate(createCustomPng(
                        2, 3, validPalette, null, true
                )));

        check("Invalid PLTE length",
                !validate(createCustomPng(
                        2, 3,
                        new byte[] {1, 2},
                        null,
                        false
                )));

        byte[] oversizedPalette = new byte[9];

        check("Palette exceeds bit-depth capacity",
                !validate(createCustomPng(
                        1, 3,
                        oversizedPalette,
                        null,
                        false
                )));

        check("Optional PLTE in truecolour PNG",
                validate(createCustomPng(
                        8, 2, validPalette, null, false
                )));

        // tRNS transparency tests.
        System.out.println();
        System.out.println("======================================");
        System.out.println("       PNG tRNS VALIDATOR TESTS");
        System.out.println("======================================");

        check("Valid grayscale tRNS",
                validate(createTransparencyPng(0)));

        check("Invalid grayscale tRNS length",
                !validate(createTransparencyPng(1)));

        check("Valid truecolour tRNS",
                validate(createTransparencyPng(2)));

        check("Invalid truecolour tRNS sample",
                !validate(createTransparencyPng(3)));

        check("Valid indexed tRNS after PLTE",
                validate(createTransparencyPng(4)));

        check("Indexed tRNS without PLTE",
                !validate(createTransparencyPng(5)));

        check("tRNS forbidden with alpha colour type",
                !validate(createTransparencyPng(6)));

        check("tRNS after IDAT",
                !validate(createTransparencyPng(7)));

        check("Duplicate tRNS",
                !validate(createTransparencyPng(8)));

        // PNG structural chunk-order tests.
        System.out.println();
        System.out.println("======================================");
        System.out.println("     PNG STRUCTURAL ORDER TESTS");
        System.out.println("======================================");

        check("IHDR must be first chunk",
                !validate(createStructuralPng(0)));

        check("Duplicate IHDR rejected",
                !validate(createStructuralPng(1)));

        check("Consecutive IDAT chunks accepted",
                validate(createStructuralPng(2)));

        check("Non-consecutive IDAT chunks rejected",
                !validate(createStructuralPng(3)));

        check("Trailing data after IEND rejected",
                !validate(createStructuralPng(4)));

        check("Chunk after IEND rejected",
                !validate(createStructuralPng(5)));

        // Final test summary.
        System.out.println();
        System.out.println("======================================");
        System.out.println("           TEST SUMMARY");
        System.out.println("======================================");

        System.out.println("Passed : " + passed);
        System.out.println("Failed : " + failed);
        System.out.println("Total  : " + (passed + failed));

        if (failed == 0) {
            System.out.println("\nAll PNG validator tests passed!");
        } else {
            System.out.println("\nSome PNG validator tests failed.");
        }
    }
}

