# Changelog

All notable changes to iShowFile are documented here.

## [2.0.0-alpha.1] - 2026-12-12

### Added
- PNG structural validation.
- PNG signature and IHDR validation.
- IDAT decompression and scanline validation.
- CRC-32 verification.
- PLTE palette validation.
- tRNS transparency validation.
- PNG chunk ordering validation.
- IEND and trailing-data validation.
- Dedicated PNG validator test suite with 35 tests.

### Improved
- Organized the project into packages.
- Added structured scan results.
- Added basic risk analysis.

### Testing
- 35 PNG validator tests passing.
- No failing PNG tests.

### Not Yet Implemented
- ZIP structural validation.
- PDF structural validation.

