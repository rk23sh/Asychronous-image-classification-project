package com.example.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "results")
public class Result {

    @Id
    private String jobId;

    private String prediction;

    private Double confidence;

    public Result() {

    }

    public Result(String jobId,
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