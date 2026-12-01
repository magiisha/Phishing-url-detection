package com.phishgaurd.phishgaurd_backend.ml;

public class ModelMetrics {

    private String modelName;
    private double accuracy;
    private double precision;
    private double recall;
    private double f1Score;

    public ModelMetrics(
            String modelName,
            double accuracy,
            double precision,
            double recall,
            double f1Score) {

        this.modelName = modelName;
        this.accuracy = accuracy;
        this.precision = precision;
        this.recall = recall;
        this.f1Score = f1Score;
    }

    public String getModelName() {
        return modelName;
    }

    public double getAccuracy() {
        return accuracy;
    }

    public double getPrecision() {
        return precision;
    }

    public double getRecall() {
        return recall;
    }

    public double getF1Score() {
        return f1Score;
    }

    @Override
    public String toString() {

        return String.format(
                "%s -> Accuracy: %.2f%%, Precision: %.2f%%, Recall: %.2f%%, F1: %.2f%%",
                modelName,
                accuracy,
                precision,
                recall,
                f1Score
        );
    }
}