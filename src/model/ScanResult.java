
package model;

public class ScanResult {

    private String fileName;
    private long fileSize;
    private String expectedFormat;
    private String actualFormat;
    private String status;
    private String risk;
    private String explanation;
    private String hexSignature;

    public ScanResult(
            String fileName,
            long fileSize,
            String expectedFormat,
            String actualFormat,
            String status,
            String risk,
            String explanation,
            String hexSignature) {

        this.fileName = fileName;
        this.fileSize = fileSize;
        this.expectedFormat = expectedFormat;
        this.actualFormat = actualFormat;
        this.status = status;
        this.risk = risk;
        this.explanation = explanation;
        this.hexSignature = hexSignature;
    }

    public String getFileName() {
        return fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public String getExpectedFormat() {
        return expectedFormat;
    }

    public String getActualFormat() {
        return actualFormat;
    }

    public String getStatus() {
        return status;
    }

    public String getRisk() {
        return risk;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getHexSignature() {
        return hexSignature;
    }
    
    public void setAssessment(
        String status,
        String risk,
        String explanation) {

    this.status = status;
    this.risk = risk;
    this.explanation = explanation;
    }

}
