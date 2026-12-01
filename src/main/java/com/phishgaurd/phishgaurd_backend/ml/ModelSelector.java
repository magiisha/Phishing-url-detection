package com.phishgaurd.phishgaurd_backend.ml;

public class ModelSelector {

    public static ModelMetrics selectBestModel(
            ModelMetrics randomForest,
            ModelMetrics neuralNetwork) {

        System.out.println("\n======================================");
        System.out.println("MODEL COMPARISON");
        System.out.println("======================================");

        System.out.println(randomForest);
        System.out.println(neuralNetwork);

        System.out.println("\nSelection metric: F1 Score");

        ModelMetrics selected;

        if (randomForest.getF1Score()
                >= neuralNetwork.getF1Score()) {

            selected = randomForest;

        } else {

            selected = neuralNetwork;
        }

        System.out.println(
                "\nSelected model: "
                + selected.getModelName()
        );

        System.out.printf(
                "Selected F1 Score: %.2f%%%n",
                selected.getF1Score()
        );

        System.out.println("======================================");

        return selected;
    }
}