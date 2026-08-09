package com.example.api.dto;

public class ImageResponse {

    private String message;
    private String jobId;

    public ImageResponse() {

    }

    public ImageResponse(String message, String jobId) {
        this.message = message;
        this.jobId = jobId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }
}