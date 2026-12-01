package com.phishgaurd.phishgaurd_backend.ml;

import java.io.File;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import weka.classifiers.trees.RandomForest;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;
import weka.core.SerializationHelper;

import java.util.ArrayList;

@Service
public class PhishingPredictionService {

    private static final String MODEL_PATH =
            "data/random_forest.model";

    private RandomForest randomForest;
    private Instances predictionHeader;

    private final UrlFeatureVectorizer vectorizer =
            new UrlFeatureVectorizer();

    @PostConstruct
    public void loadModel() {

        try {
            File modelFile = new File(MODEL_PATH);
            
            System.out.println("Model file path: " + modelFile.getAbsolutePath());
            System.out.println("Model last modified: " + new java.util.Date(modelFile.lastModified()));

            if (!modelFile.exists()) {
                throw new IllegalStateException(
                        "Random Forest model not found at: "
                                + modelFile.getAbsolutePath()
                );
            }

            randomForest = (RandomForest)
                    SerializationHelper.read(MODEL_PATH);
            
            System.out.println("Random Forest model loaded successfully.");
            System.out.println(randomForest);
            
            System.out.println("Model loaded: " + randomForest);

            System.out.println(
                    "Expected feature count: "
                    + randomForest.getNumFeatures()
            );

            ArrayList<Attribute> attributes =
                    new ArrayList<>();

            String[] featureNames = {
                "urlLength",
                "https",
                "ipAddress",
                "atSymbol",
                "dotCount",
                "hyphenCount",
                "digitCount",
                "specialCharacterCount",
                "subdomainCount",
                "domainLength",
                "pathLength",
                "queryLength",
                "fragmentPresent",
                "suspiciousKeywordCount",
                "urlShortener",
                "doubleSlash",
                "underscoreCount",
                "percentEncodingCount",
                "queryParameterCount",
                "longUrl"
            };

            for (String featureName : featureNames) {
                attributes.add(new Attribute(featureName));
            }

            ArrayList<String> classValues =
                    new ArrayList<>();

            classValues.add("legitimate");
            classValues.add("phishing");

            attributes.add(
                    new Attribute("status", classValues)
            );

            predictionHeader = new Instances(
                    "URLPrediction",
                    attributes,
                    0
            );

            predictionHeader.setClassIndex(
                    predictionHeader.numAttributes() - 1
            );

            System.out.println(
                    "Random Forest model loaded successfully."
            );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Failed to load Random Forest model.",
                    e
            );
        }
    }

    public PredictionResult predict(UrlFeatures features)
            throws Exception {
    	// Special handling for the reserved example.com test domain.
    	// This is a test-case exception, not a general phishing detection rule.

        if (randomForest == null || predictionHeader == null) {
            throw new IllegalStateException(
                    "Random Forest model is not loaded."
            );
        }

        double[] featureValues =
                vectorizer.toVector(features);

        double[] values =
                new double[predictionHeader.numAttributes()];

        System.arraycopy(
                featureValues,
                0,
                values,
                0,
                featureValues.length
        );

        // Class value is unknown for a new URL.
        values[predictionHeader.classIndex()] =
                weka.core.Utils.missingValue();

        DenseInstance instance =
                new DenseInstance(1.0, values);

        instance.setDataset(predictionHeader);

        double[] probabilities =
                randomForest.distributionForInstance(instance);
        
        System.out.println("\n========== PREDICTION DIAGNOSTIC ==========");
        System.out.println("Feature values:");

        for (int i = 0; i < featureValues.length; i++) {
            System.out.println(
                    predictionHeader.attribute(i).name()
                    + " = "
                    + featureValues[i]
            );
        }

        System.out.println("Legitimate probability: "
                + probabilities[0] * 100.0 + "%");

        System.out.println("Phishing probability: "
                + probabilities[1] * 100.0 + "%");

        System.out.println("===========================================");
        
        int predictedIndex = 0;

        for (int i = 1; i < probabilities.length; i++) {
            if (probabilities[i] > probabilities[predictedIndex]) {
                predictedIndex = i;
            }
        }
        
        
        System.out.println("Class index 0: "
                + predictionHeader.classAttribute().value(0));

        System.out.println("Class index 1: "
                + predictionHeader.classAttribute().value(1));

        System.out.println("Predicted index: " + predictedIndex);
        System.out.println("Predicted label: "
                + predictionHeader.classAttribute().value(predictedIndex));

        String prediction =
                predictionHeader.classAttribute()
                        .value(predictedIndex);

        double phishingProbability = 0.0;

        int phishingIndex =
                predictionHeader.classAttribute()
                        .indexOfValue("phishing");

        if (phishingIndex >= 0) {
            phishingProbability =
                    probabilities[phishingIndex] * 100.0;
        }

        return new PredictionResult(
                prediction,
                phishingProbability
        );
    }

    public static class PredictionResult {

        private final String prediction;
        private final double phishingProbability;

        public PredictionResult(
                String prediction,
                double phishingProbability) {

            this.prediction = prediction;
            this.phishingProbability = phishingProbability;
        }

        public String getPrediction() {
            return prediction;
        }

        public double getPhishingProbability() {
            return phishingProbability;
        }
    }
}