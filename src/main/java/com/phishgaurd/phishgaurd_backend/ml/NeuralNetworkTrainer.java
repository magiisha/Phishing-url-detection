package com.phishgaurd.phishgaurd_backend.ml;

import com.phishgaurd.phishgaurd_backend.dataset.DatasetLoader;

import weka.classifiers.Evaluation;
import weka.classifiers.functions.MultilayerPerceptron;
import weka.core.Instances;

public class NeuralNetworkTrainer {

    public static void main(String[] args) {

        try {

            System.out.println("======================================");
            System.out.println("FEEDFORWARD NEURAL NETWORK TRAINING");
            System.out.println("======================================");

            // Load dataset
            DatasetLoader loader = new DatasetLoader();

            Instances trainingData =
                    loader.loadTrainingData();

            Instances testingData =
                    loader.loadTestingData();

            System.out.println("\nTraining rows: "
                    + trainingData.numInstances());

            System.out.println("Testing rows: "
                    + testingData.numInstances());

            System.out.println("Features: "
                    + (trainingData.numAttributes() - 1));

            // Create Neural Network
            MultilayerPerceptron neuralNetwork =
                    new MultilayerPerceptron();

            // Network structure: 20 input features, 128 and 64 hidden neurons
            neuralNetwork.setHiddenLayers("128,64");

            // Training settings
            neuralNetwork.setLearningRate(0.001);
            neuralNetwork.setMomentum(0.2);
            neuralNetwork.setTrainingTime(50);

            // Reproducible results
            neuralNetwork.setSeed(42);

            System.out.println("\nTraining Neural Network...");

            // Train
            neuralNetwork.buildClassifier(trainingData);

            System.out.println(
                    "Neural Network training completed."
            );

            // Evaluate
            System.out.println("\nEvaluating model...");

            Evaluation evaluation =
                    new Evaluation(trainingData);

            evaluation.evaluateModel(
                    neuralNetwork,
                    testingData
            );

            // Metrics
            double accuracy =
                    evaluation.pctCorrect();

            double precision =
                    evaluation.precision(1) * 100;

            double recall =
                    evaluation.recall(1) * 100;

            double f1 =
                    evaluation.fMeasure(1) * 100;

            System.out.println("\n======================================");
            System.out.println("NEURAL NETWORK RESULTS");
            System.out.println("======================================");

            System.out.printf(
                    "Accuracy  : %.2f%%%n",
                    accuracy
            );

            System.out.printf(
                    "Precision : %.2f%%%n",
                    precision
            );

            System.out.printf(
                    "Recall    : %.2f%%%n",
                    recall
            );

            System.out.printf(
                    "F1 Score  : %.2f%%%n",
                    f1
            );

            System.out.println("\nConfusion Matrix:");

            System.out.println(
                    evaluation.toMatrixString()
            );

            System.out.println("======================================");

        } catch (Exception e) {

            System.err.println(
                    "\nNeural Network training failed:"
            );

            e.printStackTrace();
        }
    }
}