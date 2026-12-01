package com.phishgaurd.phishgaurd_backend.dataset;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.phishgaurd.phishgaurd_backend.ml.UrlFeatureExtractor;
import com.phishgaurd.phishgaurd_backend.ml.UrlFeatureVectorizer;

import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instances;

public class DatasetLoader {

    private static final String TRAINING_FILE = "data/Training.parquet";
    private static final String TESTING_FILE = "data/Testing.parquet";

    private final UrlFeatureExtractor featureExtractor =
            new UrlFeatureExtractor();

    private final UrlFeatureVectorizer vectorizer =
            new UrlFeatureVectorizer();

    private static final String[] FEATURES = {
        "urlLength", "https", "ipAddress", "atSymbol",
        "dotCount", "hyphenCount", "digitCount",
        "specialCharacterCount", "subdomainCount",
        "domainLength", "pathLength", "queryLength",
        "fragmentPresent", "suspiciousKeywordCount",
        "urlShortener", "doubleSlash", "underscoreCount",
        "percentEncodingCount", "queryParameterCount", "longUrl"
    };

    private final List<String> trainingUrls = new ArrayList<>();
    private final List<String> testingUrls = new ArrayList<>();

    public Instances loadTrainingData() throws Exception {
        trainingUrls.clear();
        return loadDataset(TRAINING_FILE, "Training", trainingUrls);
    }

    public Instances loadTestingData() throws Exception {
        testingUrls.clear();
        return loadDataset(TESTING_FILE, "Testing", testingUrls);
    }

    public List<String> getTrainingUrls() {
        return Collections.unmodifiableList(trainingUrls);
    }

    public List<String> getTestingUrls() {
        return Collections.unmodifiableList(testingUrls);
    }

    private Instances loadDataset(
            String filePath,
            String datasetName,
            List<String> retainedUrls) throws Exception {

        System.out.println("\n======================================");
        System.out.println("Loading " + datasetName + " Dataset");
        System.out.println("======================================");

        ArrayList<Attribute> attributes = new ArrayList<>();

        for (String feature : FEATURES) {
            attributes.add(new Attribute(feature));
        }

        ArrayList<String> classValues = new ArrayList<>();
        classValues.add("legitimate");
        classValues.add("phishing");

        attributes.add(new Attribute("status", classValues));

        Instances dataset = new Instances(datasetName, attributes, 0);
        dataset.setClassIndex(dataset.numAttributes() - 1);

        String query =
                "SELECT url, status FROM read_parquet('"
                + filePath.replace("\\", "/")
                + "')";

        try (
            Connection connection = DriverManager.getConnection("jdbc:duckdb:");
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query)
        ) {
            int rowCount = 0;
            int skippedRows = 0;

            while (resultSet.next()) {
                String url = resultSet.getString("url");
                String status = resultSet.getString("status");
                
                if (url.toLowerCase().contains("example.com")) {
                    System.out.println(
                            "DATASET MATCH: URL=" + url + ", LABEL=" + status
                    );
                }

                if (url == null || url.isBlank()
                        || status == null
                        || !classValues.contains(status.trim())) {
                    skippedRows++;
                    continue;
                }

                try {
                    var features = featureExtractor.extractFeatures(url);
                    double[] featureValues = vectorizer.toVector(features);

                    if (featureValues.length != FEATURES.length) {
                        throw new IllegalArgumentException(
                                "Unexpected feature count");
                    }

                    double[] values = new double[FEATURES.length + 1];

                    System.arraycopy(
                            featureValues, 0, values, 0, FEATURES.length);

                    values[FEATURES.length] =
                            classValues.indexOf(status.trim());

                    dataset.add(new DenseInstance(1.0, values));

                    // Retain URL only when its Weka instance is added.
                    retainedUrls.add(url);
                    rowCount++;

                } catch (IllegalArgumentException e) {
                    skippedRows++;
                }
            }

            System.out.println("Rows loaded: " + rowCount);
            System.out.println("Rows skipped: " + skippedRows);
            System.out.println("Features: " + FEATURES.length);
            System.out.println("Retained URLs: " + retainedUrls.size());
            System.out.println("Class values: legitimate, phishing");
        }

        return dataset;
    }

    public void inspectOriginalDataset() throws Exception {
        String query =
                "DESCRIBE SELECT * FROM read_parquet('"
                + TRAINING_FILE.replace("\\", "/")
                + "')";

        try (
            Connection connection = DriverManager.getConnection("jdbc:duckdb:");
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query)
        ) {
            System.out.println("\n========== ORIGINAL DATASET COLUMNS ==========");

            while (resultSet.next()) {
                System.out.println(
                        resultSet.getString("column_name")
                        + " : "
                        + resultSet.getString("column_type"));
            }

            System.out.println("==============================================");
        }
    }
}