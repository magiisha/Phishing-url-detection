package com.phishgaurd.phishgaurd_backend.dataset;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class ParquetInspector {

    public static void main(String[] args) {

        String trainingFile = "data/Training.parquet";
        String testingFile = "data/Testing.parquet";

        inspect(trainingFile);
        inspect(testingFile);
    }

    private static void inspect(String filePath) {

        System.out.println("\n========================================");
        System.out.println("DATASET: " + filePath);
        System.out.println("========================================");

        String connectionUrl = "jdbc:duckdb:";

        try (Connection connection =
                     DriverManager.getConnection(connectionUrl);
             Statement statement = connection.createStatement()) {

            // Get column information
            String describeQuery =
                    "DESCRIBE SELECT * FROM read_parquet('" +
                    filePath.replace("\\", "/") +
                    "')";

            ResultSet columns = statement.executeQuery(describeQuery);

            System.out.println("\nCOLUMNS:");
            System.out.println("----------------------------------------");

            while (columns.next()) {

                String columnName = columns.getString("column_name");
                String dataType = columns.getString("column_type");

                System.out.println(
                        columnName + " -> " + dataType
                );
            }

            columns.close();

            // Get row count
            String countQuery =
                    "SELECT COUNT(*) FROM read_parquet('" +
                    filePath.replace("\\", "/") +
                    "')";

            ResultSet countResult =
                    statement.executeQuery(countQuery);

            if (countResult.next()) {

                System.out.println("\nTOTAL ROWS: "
                        + countResult.getLong(1));
            }

            countResult.close();

            // Display first 5 rows
            String sampleQuery =
                    "SELECT * FROM read_parquet('" +
                    filePath.replace("\\", "/") +
                    "') LIMIT 5";

            ResultSet sample =
                    statement.executeQuery(sampleQuery);

            System.out.println("\nFIRST 5 ROWS:");
            System.out.println("----------------------------------------");

            int columnCount =
                    sample.getMetaData().getColumnCount();

            while (sample.next()) {

                for (int i = 1; i <= columnCount; i++) {

                    System.out.print(
                            sample.getMetaData()
                                  .getColumnName(i)
                            + "="
                            + sample.getString(i)
                            + " | "
                    );
                }

                System.out.println();
            }

            sample.close();

        } catch (Exception e) {

            System.err.println("\nERROR READING DATASET:");
            e.printStackTrace();
        }
    }
}