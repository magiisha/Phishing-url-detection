package com.phishgaurd.phishgaurd_backend.ml;

public class ModelSelectionTest {

    public static void main(String[] args) {

        ModelMetrics randomForest = new ModelMetrics(
                "Random Forest",
                84.54,
                85.00,
                83.82,
                84.41
        );

        ModelMetrics neuralNetwork = new ModelMetrics(
                "Feedforward Neural Network",
                61.33,
                74.17,
                34.54,
                47.13
        );

        ModelSelector.selectBestModel(
                randomForest,
                neuralNetwork
        );
    }
}