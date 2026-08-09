package com.example.api.dto;

public class InferenceResponseMessage {
    
    private String jobId;
    private String prediction;
    private Double confidence;

    public InferenceResponseMessage() {

    }

    public InferenceResponseMessage(String jobId,
                               String prediction, 
                               Double confidence) {
        this.jobId = jobId;
        this.prediction = prediction;
        this.confidence = confidence;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }
    
    public String getPrediction() {
        return prediction;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }
}