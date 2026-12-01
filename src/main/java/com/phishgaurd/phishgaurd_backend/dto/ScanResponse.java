package com.phishgaurd.phishgaurd_backend.dto;

import com.phishgaurd.phishgaurd_backend.ml.UrlFeatures;

public class ScanResponse {

    private String url;
    private String status;
    private String message;
    private UrlFeatures features;

    // Machine learning prediction
    private String prediction;
    private double phishingProbability;
    private String modelName;

    public ScanResponse() {
    }

    public ScanResponse(
            String url,
            String status,
            String message,
            UrlFeatures features) {

        this.url = url;
        this.status = status;
        this.message = message;
        this.features = features;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UrlFeatures getFeatures() {
        return features;
    }

    public void setFeatures(UrlFeatures features) {
        this.features = features;
    }

    public String getPrediction() {
        return prediction;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public double getPhishingProbability() {
        return phishingProbability;
    }

    public void setPhishingProbability(double phishingProbability) {
        this.phishingProbability = phishingProbability;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
}