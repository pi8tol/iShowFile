# iShowFile

**iShowFile** is a Java-based file validation tool that identifies file formats using magic bytes, checks file extension mismatches, and performs structural validation to identify malformed files.

The project aims to go beyond basic file signature detection by examining the internal structure of supported file formats.

> **Current version: v2.0.0-alpha.1**
>
> PNG structural validation is implemented. ZIP and PDF structural validation are planned for upcoming releases.

## Features

### File Detection
- File signature detection using magic bytes.
- Supports PDF, PNG, JPEG, GIF, ZIP and EXE signatures.
- Detects file extension mismatches.
- Handles empty and unknown files.
- Displays file size and hexadecimal signatures.

### Risk Analysis
- Basic risk assessment based on file detection results.
- Identifies mismatched, unknown and unsupported file formats.
- Provides explanations for scan results.

### Structural Validation

**PNG — Implemented**
- PNG signature validation.
- IHDR chunk validation.
- IDAT decompression and scanline validation.
- CRC-32 verification.
- PLTE palette validation.
- tRNS transparency validation.
- PNG chunk ordering validation.
- IEND and trailing-data validation.

**ZIP — Planned**

**PDF — Planned**

### Reporting
- CSV scan reports.
- Structured scan results.
- Risk level and validation information.

## Supported File Signatures

| Format | Magic Bytes |
|---|---|
| PDF | `25 50 44 46` |
| PNG | `89 50 4E 47` |
| JPEG | `FF D8 FF` |
| GIF | `GIF87a` / `GIF89a` |
| ZIP | `50 4B 03 04` |
| EXE | `4D 5A` |

*Signature detection does not mean that structural validation is implemented for every listed format.*

## PNG Structural Validation

The current alpha release includes a dedicated PNG structural validator.

It checks important PNG structures, including:
- Valid PNG signature.
- Required IHDR, IDAT and IEND chunks.
- Valid chunk CRC values.
- Legal image dimensions, bit depths and colour types.
- Palette and transparency constraints.
- Consecutive IDAT chunks.
- Valid compressed image data and scanline filters.
- Invalid or truncated PNG structures.

### PNG Test Results

The PNG validator currently has **35 automated tests**, covering valid files, malformed structures, invalid chunk ordering, palette validation, transparency validation and corrupted image data.

| Result | Tests |
|---|---:|
| Passed | 35 |
| Failed | 0 |
| Total | 35 |

### Run PNG Tests

```bash
rm -rf out
javac -d out $(find src -name "*.java")
java -cp out tests.FileValidatorTest
```

## How It Works

iShowFile uses multiple stages of file analysis:

1. **Signature Detection:** Reads file bytes and identifies the probable format.
2. **Extension Checking:** Compares the detected format against the file extension.
3. **Risk Analysis:** Assigns a basic risk classification based on scan results.
4. **Structural Validation:** Examines supported file formats for structural inconsistencies.
5. **Reporting:** Produces scan information and reports.

## Project Structure

```text
iShowFile/
├── src/
│   ├── analyzer/
│   │   └── RiskAnalyzer.java
│   ├── detector/
│   │   └── SignatureDetector.java
│   ├── model/
│   │   └── ScanResult.java
│   ├── scanner/
│   │   └── FileScanner.java
│   ├── validator/
│   │   └── FileValidator.java
│   └── tests/
│       ├── SignatureDetectorTest.java
│       ├── RiskAnalyzerTest.java
│       └── FileValidatorTest.java
├── reports/
├── samples/
├── .gitignore
└── README.md
```

## Development Roadmap

| Version | Planned Features |
|---|---|
| v2.0.0-alpha.1 | PNG structural validation |
| v2.0.0-alpha.2 | ZIP basic structural validation |
| v2.0.0-alpha.3 | ZIP advanced structural validation |
| v2.0.0-beta.1 | PDF structural validation |
| v2.0.0 | Complete structural validation release |
| v2.1.0 | Risk analysis improvements |
| v2.2.0 | Recursive folder scanning |
| v2.3.0 | Reporting improvements |
| v2.4.0 | CLI improvements |
| v2.5.0 | Reliability and documentation improvements |

## Limitations

- Structural validation is currently implemented for PNG only.
- ZIP and PDF structural validation are not yet implemented.
- PNG validation does not perform full pixel reconstruction or guarantee that an image is safe.
- Interlaced PNG validation is not currently supported.
- The project does not perform malware scanning or antivirus detection.

## Disclaimer

iShowFile is an educational file detection and validation project.

It is not an antivirus, malware scanner or guarantee of file safety. A structurally valid file can still contain malicious content.

## Author

**pi8tol**

