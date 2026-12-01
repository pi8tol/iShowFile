# iShowFile

**iShowFile** is a Java-based file signature checker that identifies file types using their magic bytes and checks whether the detected file type matches the file extension.

It helps identify files whose extensions may not match their actual formats.

## Features

- File signature detection using magic bytes
- Detects PDF, PNG, JPEG, GIF, ZIP, and EXE files
- Checks file extensions against detected formats
- Detects extension mismatches
- Handles empty and unknown files
- Displays file size and hexadecimal signatures
- Generates CSV scan reports
- Automated testing with 14 test cases

## Supported File Formats

| File Format | Signature |
|---|---|
| PDF | `25 50 44 46` |
| PNG | `89 50 4E 47` |
| JPEG | `FF D8 FF` |
| GIF | `GIF87a` / `GIF89a` |
| ZIP | `50 4B 03 04` |
| EXE | `4D 5A` |

## How It Works

iShowFile reads the beginning of a file and checks its bytes against known file signatures.

It then compares the detected file format with the file's extension.

If they don't match, it reports a possible extension mismatch.

## Example Detection

A file named `suspicious.jpg` might actually contain ZIP file data.

iShowFile can detect this mismatch and report it.

### Example Output

```text
FILE TYPE DETECTIVE
File Name       : suspicious.jpg
File Size       : 4 bytes
File Signature  : 50 4B 03 04
Detected Format : ZIP
Claimed Format : JPEG
Status          : MISMATCH DETECTED
Risk Level      : MEDIUM
```

## Automated Testing

iShowFile includes a simple automated testing system to check whether its main features are working correctly.

It currently contains **14 tests** covering file signature detection, format recognition, extension checking, and invalid input handling.

All 14 tests are currently passing.

### Run the Tests

```bash
javac src/*.java
java -cp src SignatureDetectorTest
```

### Test Output

```text
[PASS] Detect PDF
[PASS] Detect PNG
[PASS] Detect JPEG
[PASS] Detect GIF89a
[PASS] Detect GIF87a
[PASS] Detect ZIP
[PASS] Detect EXE
[PASS] Detect unknown format
[PASS] Matching signatures
[PASS] Reject mismatching signatures
[PASS] Reject too-short bytes
[PASS] Recognize PDF extension
[PASS] Recognize JPG extension
[PASS] Recognize unsupported extension

Passed: 14
Failed: 0
Total: 14
```

## How to Run

### Compile

```bash
javac src/*.java
```

### Scan a File

```bash
java -cp src SignatureDetector samples/test.pdf
```

Replace `samples/test.pdf` with the path of the file you want to scan.

### Example: Successful Match

```text
FILE TYPE DETECTIVE
File Name       : test.pdf
File Size       : 47 bytes
File Signature  : 25 50 44 46
Detected Format : PDF
Claimed Format : PDF
Status          : MATCH
Risk Level      : LOW
```

### Example: Empty File

```text
FILE TYPE DETECTIVE
File Name       : empty.pdf
File Size       : 0 bytes
File Signature  :
Detected Format : Unknown
Claimed Format : PDF
Status          : EMPTY FILE
Risk Level      : UNDETERMINED
```

## CSV Reports

iShowFile automatically saves scan results to:

```text
reports/scan-report.csv
```

The report contains information about scanned files, including:

- File name
- File size
- Detected format
- Claimed format
- File signature
- Scan status
- Risk level

Each scan is added to the CSV report.

### Example CSV Output

```csv
File Name,File Size,Detected Format,Claimed Format,Signature,Status,Risk Level
"suspicious.jpg","4","ZIP","JPEG","50 4B 03 04","MISMATCH DETECTED","MEDIUM"
"test.pdf","47","PDF","PDF","25 50 44 46","MATCH","LOW"
"empty.pdf","0","Unknown","PDF","","EMPTY FILE","UNDETERMINED"
```

## Project Structure

```text
iShowFile/
├── src/
│   ├── SignatureDetector.java
│   └── SignatureDetectorTest.java
├── samples/
│   ├── empty.pdf
│   ├── fake.jpg
│   ├── suspicious.jpg
│   ├── test.exe
│   ├── test.gif
│   ├── test.pdf
│   ├── test.png
│   └── test.zip
├── .gitignore
└── README.md
```

## Future Improvements

Coming soon...

## Disclaimer

iShowFile is an educational project designed to demonstrate file signature detection and extension mismatch checking.

It is not an antivirus or malware detection tool.

## Author

**pi8tol**
