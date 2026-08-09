package com.example.api.dto;

public class ResultResponse {

    private String jobId;
    private String jobStatus;
    private String prediction;
    private Double confidence;

    public ResultResponse() {

    }

    public ResultResponse(String jobId, String jobStatus, 
                          String prediction, Double confidence) {
        this.jobId = jobId;
        this.jobStatus = jobStatus;
        this.prediction = prediction;
        this.confidence = confidence;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getJobStatus(){
        return jobStatus;
    }

    public void setJobStatus(String jobStatus){
        this.jobStatus = jobStatus;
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