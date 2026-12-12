
package validator;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public class FileValidator {

    private static final byte[] PNG_SIGNATURE = {
        (byte) 0x89, 0x50, 0x4E, 0x47,
        0x0D, 0x0A, 0x1A, 0x0A
    };

    private static final long MAX_DECOMPRESSED_SIZE = 100_000_000L;

    public static boolean isValidPng(Path filePath)
            throws IOException {

        try (DataInputStream input = new DataInputStream(
                Files.newInputStream(filePath))) {

            byte[] signature = input.readNBytes(8);

            if (!Arrays.equals(signature, PNG_SIGNATURE)) {
                return false;
            }

            boolean seenIHDR = false;
            boolean seenPLTE = false;
            boolean seenTRNS = false;
            boolean seenIDAT = false;
            boolean idatEnded = false;

            int width = 0;
            int height = 0;
            int bitDepth = 0;
            int colorType = 0;
            int interlaceMethod = 0;
            int paletteEntries = 0;

            ByteArrayOutputStream compressedData =
                    new ByteArrayOutputStream();

            while (true) {

                int length = input.readInt();

                if (length < 0) {
                    return false;
                }

                byte[] typeBytes = input.readNBytes(4);

                if (typeBytes.length != 4) {
                    return false;
                }

                String type = new String(
                        typeBytes,
                        StandardCharsets.US_ASCII
                );

                if (!isValidChunkType(typeBytes)) {
                    return false;
                }

                if (typeBytes[0] >= 'A' && typeBytes[0] <= 'Z'
                        && !isKnownCriticalChunk(type)) {
                    return false;
                }

                if (!seenIHDR && !type.equals("IHDR")) {
                    return false;
                }

                if (seenIHDR && type.equals("IHDR")) {
                    return false;
                }

                if (seenIDAT && !type.equals("IDAT")) {
                    idatEnded = true;
                }

                if (type.equals("IDAT") && idatEnded) {
                    return false;
                }

                // PLTE validation
                if (type.equals("PLTE")) {

                    if (seenPLTE || seenIDAT || seenTRNS) {
                        return false;
                    }

                    if (colorType == 0 || colorType == 4) {
                        return false;
                    }

                    if (length < 3 || length > 768
                            || length % 3 != 0) {
                        return false;
                    }

                    paletteEntries = length / 3;

                    if (colorType == 3
                            && paletteEntries > (1 << bitDepth)) {
                        return false;
                    }
                }

                // Indexed PNG requires PLTE before IDAT.
                if (type.equals("IDAT")
                        && colorType == 3
                        && !seenPLTE) {
                    return false;
                }

                // tRNS ordering and basic rules.
                if (type.equals("tRNS")) {

                    if (seenTRNS || seenIDAT) {
                        return false;
                    }

                    if (colorType == 4 || colorType == 6) {
                        return false;
                    }

                    if (colorType == 3 && !seenPLTE) {
                        return false;
                    }
                }

                CRC32 crc = new CRC32();
                crc.update(typeBytes);

                if (type.equals("IHDR")) {

                    if (length != 13) {
                        return false;
                    }

                    byte[] data = input.readNBytes(13);

                    if (data.length != 13) {
                        return false;
                    }

                    crc.update(data);

                    ByteBuffer header = ByteBuffer.wrap(data);

                    width = header.getInt();
                    height = header.getInt();

                    if (width <= 0 || height <= 0) {
                        return false;
                    }

                    bitDepth = data[8] & 0xFF;
                    colorType = data[9] & 0xFF;

                    int compressionMethod = data[10] & 0xFF;
                    int filterMethod = data[11] & 0xFF;

                    interlaceMethod = data[12] & 0xFF;

                    if (!validBitDepth(colorType, bitDepth)) {
                        return false;
                    }

                    if (compressionMethod != 0
                            || filterMethod != 0
                            || (interlaceMethod != 0
                                && interlaceMethod != 1)) {
                        return false;
                    }

                    seenIHDR = true;

                } else if (type.equals("PLTE")) {

                    byte[] palette = input.readNBytes(length);

                    if (palette.length != length) {
                        return false;
                    }

                    crc.update(palette);
                    seenPLTE = true;

                } else if (type.equals("tRNS")) {

                    byte[] transparency = input.readNBytes(length);

                    if (transparency.length != length) {
                        return false;
                    }

                    crc.update(transparency);

                    if (!validateTransparencyData(
                            transparency,
                            colorType,
                            bitDepth,
                            paletteEntries)) {
                        return false;
                    }

                    seenTRNS = true;

                } else {

                    byte[] buffer = new byte[8192];
                    int remaining = length;

                    while (remaining > 0) {

                        int count = input.read(
                                buffer,
                                0,
                                Math.min(buffer.length, remaining)
                        );

                        if (count == -1) {
                            return false;
                        }

                        crc.update(buffer, 0, count);

                        if (type.equals("IDAT")) {
                            compressedData.write(buffer, 0, count);
                        }

                        remaining -= count;
                    }
                }

                long storedCRC =
                        Integer.toUnsignedLong(input.readInt());

                if (crc.getValue() != storedCRC) {
                    return false;
                }

                if (type.equals("IDAT")) {
                    seenIDAT = true;
                }

                if (type.equals("IEND")) {

                    if (length != 0 || !seenIDAT) {
                        return false;
                    }

                    if (input.read() != -1) {
                        return false;
                    }

                    // Interlaced PNG validation is not implemented yet.
                    if (interlaceMethod != 0) {
                        return false;
                    }

                    return validateImageData(
                            compressedData.toByteArray(),
                            width,
                            height,
                            bitDepth,
                            colorType
                    );
                }
            }

        } catch (EOFException e) {
            return false;
        }
    }

    private static boolean validateTransparencyData(
            byte[] data,
            int colorType,
            int bitDepth,
            int paletteEntries) {

        switch (colorType) {

            case 0:
                // Grayscale: one 16-bit transparent sample.
                if (data.length != 2) {
                    return false;
                }

                return isValidSample(
                        readUnsignedShort(data, 0),
                        bitDepth
                );

            case 2:
                // Truecolour: three 16-bit transparent samples.
                if (data.length != 6) {
                    return false;
                }

                for (int i = 0; i < 6; i += 2) {

                    if (!isValidSample(
                            readUnsignedShort(data, i),
                            bitDepth)) {
                        return false;
                    }
                }

                return true;

            case 3:
                // Indexed: one alpha value per palette entry,
                // but the array may be shorter than the palette.
                return data.length >= 1
                        && data.length <= paletteEntries;

            default:
                return false;
        }
    }

    private static int readUnsignedShort(byte[] data, int offset) {

        return ((data[offset] & 0xFF) << 8)
                | (data[offset + 1] & 0xFF);
    }

    private static boolean isValidSample(
            int sample,
            int bitDepth) {

        int maximumSample = (1 << bitDepth) - 1;

        if (bitDepth == 16) {
            maximumSample = 65535;
        }

        return sample <= maximumSample;
    }

    private static boolean isValidChunkType(byte[] type) {

        if (type.length != 4) {
            return false;
        }

        for (byte b : type) {

            boolean uppercase = b >= 'A' && b <= 'Z';
            boolean lowercase = b >= 'a' && b <= 'z';

            if (!uppercase && !lowercase) {
                return false;
            }
        }

        return type[2] >= 'A' && type[2] <= 'Z';
    }

    private static boolean isKnownCriticalChunk(String type) {

        return type.equals("IHDR")
                || type.equals("PLTE")
                || type.equals("IDAT")
                || type.equals("IEND");
    }

    private static boolean validateImageData(
            byte[] compressedData,
            int width,
            int height,
            int bitDepth,
            int colorType) {

        int channels;

        switch (colorType) {

            case 0:
                channels = 1;
                break;

            case 2:
                channels = 3;
                break;

            case 3:
                channels = 1;
                break;

            case 4:
                channels = 2;
                break;

            case 6:
                channels = 4;
                break;

            default:
                return false;
        }

        long bitsPerPixel = (long) channels * bitDepth;

        long rowBytes =
                ((long) width * bitsPerPixel + 7) / 8;

        long expectedSize =
                height * (rowBytes + 1);

        if (expectedSize <= 0
                || expectedSize > MAX_DECOMPRESSED_SIZE) {
            return false;
        }

        Inflater inflater = new Inflater();

        try {
            inflater.setInput(compressedData);

            byte[] output = new byte[8192];

            long totalDecompressed = 0;
            long rowPosition = 0;

            while (!inflater.finished()) {

                int count = inflater.inflate(output);

                if (count > 0) {

                    totalDecompressed += count;

                    if (totalDecompressed > expectedSize) {
                        return false;
                    }

                    for (int i = 0; i < count; i++) {

                        if (rowPosition == 0) {

                            int filterType = output[i] & 0xFF;

                            if (filterType > 4) {
                                return false;
                            }
                        }

                        rowPosition++;

                        if (rowPosition == rowBytes + 1) {
                            rowPosition = 0;
                        }
                    }

                } else {

                    if (inflater.needsDictionary()
                            || inflater.needsInput()) {
                        return false;
                    }

                    return false;
                }
            }

            return totalDecompressed == expectedSize
                    && rowPosition == 0
                    && inflater.getRemaining() == 0;

        } catch (DataFormatException e) {
            return false;

        } finally {
            inflater.end();
        }
    }

    private static boolean validBitDepth(
            int colorType,
            int bitDepth) {

        switch (colorType) {

            case 0:
                return bitDepth == 1 || bitDepth == 2
                        || bitDepth == 4 || bitDepth == 8
                        || bitDepth == 16;

            case 2:
                return bitDepth == 8 || bitDepth == 16;

            case 3:
                return bitDepth == 1 || bitDepth == 2
                        || bitDepth == 4 || bitDepth == 8;

            case 4:
            case 6:
                return bitDepth == 8 || bitDepth == 16;

            default:
                return false;
        }
    }
}

