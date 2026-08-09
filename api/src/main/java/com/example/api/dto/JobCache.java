package com.example.api.dto;

public class JobCache {
    private String jobId;
    private String jobStatus;
    private String prediction;
    private Double confidence;

    public JobCache(){

    }

    public JobCache(String jobId, String jobStatus, String prediction, Double confidence){
        this.jobId = jobId;
        this.jobStatus = jobStatus;
        this.prediction = prediction;
        this.confidence = confidence;
    }

    public String getJobId() {
        return jobId;
    }

    public String getJobStatus() {
        return jobStatus;
    }

    public String getPrediction() {
        return prediction;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public void setJobStatus(String jobStatus) {
        this.jobStatus = jobStatus;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

}
