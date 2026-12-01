package com.phishgaurd.phishgaurd_backend.dataset;

import weka.core.Instances;

public class DatasetLoaderTest {

    public static void main(String[] args) {

        try {

            DatasetLoader loader =
                    new DatasetLoader();

            Instances training =
                    loader.loadTrainingData();

            Instances testing =
                    loader.loadTestingData();

            System.out.println("\n======================================");
            System.out.println("DATASET LOADING SUCCESSFUL");
            System.out.println("======================================");

            System.out.println(
                    "Training rows: "
                    + training.numInstances()
            );

            System.out.println(
                    "Training attributes: "
                    + training.numAttributes()
            );

            System.out.println(
                    "Testing rows: "
                    + testing.numInstances()
            );

            System.out.println(
                    "Testing attributes: "
                    + testing.numAttributes()
            );

            System.out.println(
                    "Class attribute: "
                    + training.classAttribute().name()
            );

        } catch (Exception e) {

            System.err.println(
                    "Dataset loading failed:"
            );

            e.printStackTrace();
        }
    }
}