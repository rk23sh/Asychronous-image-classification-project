package com.example.api.dto;

public class InferenceRequestMessage {

    private String jobId;
    private String imagePath;

    public InferenceRequestMessage() {

    }

    public InferenceRequestMessage(String jobId, String imagePath) {
        this.jobId = jobId;
        this.imagePath = imagePath;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}