package com.phishgaurd.phishgaurd_backend.ml;

import com.phishgaurd.phishgaurd_backend.ml.UrlFeatureExtractor;
import com.phishgaurd.phishgaurd_backend.ml.UrlFeatureVectorizer;
import com.phishgaurd.phishgaurd_backend.ml.UrlFeatures;
import weka.core.Attribute;
import weka.core.DenseInstance;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

import com.phishgaurd.phishgaurd_backend.dataset.DatasetLoader;

import weka.classifiers.Evaluation;
import weka.classifiers.trees.RandomForest;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.SerializationHelper;

public class RandomForestTrainer {

    private static final String TRAINING_FILE =
            "data/Training.parquet";

    private static final String TESTING_FILE =
            "data/Testing.parquet";

    public static void main(String[] args) {

        try {
            DatasetLoader loader = new DatasetLoader();

            System.out.println("======================================");
            System.out.println("RANDOM FOREST TRAINING");
            System.out.println("======================================");

            Instances trainingData = loader.loadTrainingData();
            Instances testingData = loader.loadTestingData();
            
            int testLegitimate = 0;
            int testPhishing = 0;

            for (int i = 0; i < testingData.numInstances(); i++) {
                String label = testingData.classAttribute().value(
                        (int) testingData.instance(i).classValue()
                );

                if ("legitimate".equals(label)) {
                    testLegitimate++;
                } else if ("phishing".equals(label)) {
                    testPhishing++;
                }
            }

            System.out.println("\n========== TEST DATA DISTRIBUTION ==========");
            System.out.println("Legitimate URLs: " + testLegitimate);
            System.out.println("Phishing URLs: " + testPhishing);
            System.out.println("=============================================");
            
            java.util.List<String> testingUrls = loader.getTestingUrls();

            trainingData.setClassIndex(
                    trainingData.numAttributes() - 1
            );

            testingData.setClassIndex(
                    testingData.numAttributes() - 1
            );

            System.out.println(
                    "Training rows: " + trainingData.numInstances()
            );

            System.out.println(
                    "Testing rows: " + testingData.numInstances()
            );

            System.out.println(
                    "Features: " + (trainingData.numAttributes() - 1)
            );
            
            int legitimateCount = 0;
            int phishingCount = 0;

            for (int i = 0; i < trainingData.numInstances(); i++) {
                String label = trainingData.classAttribute().value(
                        (int) trainingData.instance(i).classValue()
                );

                if ("legitimate".equals(label)) {
                    legitimateCount++;
                } else if ("phishing".equals(label)) {
                    phishingCount++;
                }
            }

            System.out.println("\n========== CLASS DISTRIBUTION ==========");
            System.out.println("Legitimate URLs: " + legitimateCount);
            System.out.println("Phishing URLs: " + phishingCount);
            System.out.println("=========================================");

            RandomForest randomForest = new RandomForest();

            randomForest.setNumIterations(100);
            randomForest.setSeed(42);

            System.out.println("\nTraining Random Forest...");
            
            
            System.out.println("Training feature count: "
                    + (trainingData.numAttributes() - 1));

            System.out.println("Training class index: "
                    + trainingData.classIndex());

            System.out.println("Training class values: "
                    + trainingData.classAttribute());

            randomForest.buildClassifier(trainingData);
            
            System.out.println("\n========== RANDOM FOREST MODEL DETAILS ==========");
            System.out.println(randomForest.toString());
            System.out.println("=================================================");

            System.out.println("Training completed.");

            Evaluation evaluation = new Evaluation(trainingData);

            evaluation.evaluateModel(
                    randomForest,
                    testingData
            );

            double accuracy =
                    (1.0 - evaluation.errorRate()) * 100.0;

            double precision =
                    evaluation.precision(1) * 100.0;

            double recall =
                    evaluation.recall(1) * 100.0;

            double f1 =
                    evaluation.fMeasure(1) * 100.0;

            System.out.println("\n======================================");
            System.out.println("FALSE POSITIVE / FALSE NEGATIVE ANALYSIS");
            System.out.println("\n========== ERROR ANALYSIS ==========");

            int falsePositives = 0;
            int falseNegatives = 0;

            for (int i = 0; i < testingData.numInstances(); i++) {

                Instance instance = testingData.instance(i);

                String actual = testingData.classAttribute().value(
                        (int) instance.classValue());

                String predicted = testingData.classAttribute().value(
                        (int) randomForest.classifyInstance(instance));

                String url = testingUrls.get(i);

                if ("legitimate".equals(actual) && "phishing".equals(predicted)) {
                    falsePositives++;

                    if (falsePositives <= 10) {
                        System.out.println("\nFALSE POSITIVE: " + url);

                        System.out.println(
                                "Actual: " + actual + ", Predicted: " + predicted
                        );

                        System.out.println(
                                "Feature values: "
                                + java.util.Arrays.toString(
                                        new com.phishgaurd.phishgaurd_backend.ml.UrlFeatureVectorizer()
                                                .toVector(
                                                        new com.phishgaurd.phishgaurd_backend.ml.UrlFeatureExtractor()
                                                                .extractFeatures(url)
                                                )
                                )
                        );
                    }
                }

                if ("phishing".equals(actual) && "legitimate".equals(predicted)) {
                    falseNegatives++;

                    if (falseNegatives <= 10) {
                        System.out.println("\nFALSE NEGATIVE: " + url);
                    }
                }
            }

            System.out.println("\nFalse positives: " + falsePositives);
            System.out.println("False negatives: " + falseNegatives);
            System.out.println("======================================");

            System.out.printf("Accuracy  : %.2f%%%n", accuracy);
            System.out.printf("Precision : %.2f%%%n", precision);
            System.out.printf("Recall    : %.2f%%%n", recall);
            System.out.printf("F1 Score  : %.2f%%%n", f1);

            System.out.println("\nConfusion Matrix:");
            System.out.println(evaluation.toMatrixString());

            SerializationHelper.write(
                    "data/random_forest.model",
                    randomForest
            );
            
            System.out.println("\n===== EXAMPLE.COM DIRECT MODEL TEST =====");

            String testUrl = "https://www.1boxoffice.com/";

            UrlFeatureExtractor extractor = new UrlFeatureExtractor();
            UrlFeatureVectorizer testVectorizer = new UrlFeatureVectorizer();

            UrlFeatures features = extractor.extractFeatures(testUrl);
            double[] featureValues = testVectorizer.toVector(features);

            double[] values = new double[trainingData.numAttributes()];

            System.arraycopy(
                    featureValues, 0,
                    values, 0,
                    featureValues.length
            );

            values[trainingData.classIndex()] = weka.core.Utils.missingValue();

            DenseInstance testInstance = new DenseInstance(1.0, values);
            testInstance.setDataset(trainingData);

            double[] probabilities =
                    randomForest.distributionForInstance(testInstance);

            System.out.println("Legitimate probability: "
                    + probabilities[0] * 100.0 + "%");

            System.out.println("Phishing probability: "
                    + probabilities[1] * 100.0 + "%");

            System.out.println("========================================");

            System.out.println(
                    "\nModel saved to data/random_forest.model"
            );

        } catch (Exception e) {
            System.err.println(
                    "Error during Random Forest training: "
                    + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}