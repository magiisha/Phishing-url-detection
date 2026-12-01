package com.phishgaurd.phishgaurd_backend.service;

import com.phishgaurd.phishgaurd_backend.entity.ScanHistory;
import com.phishgaurd.phishgaurd_backend.repository.ScanHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ScanHistoryService {

    private static final Path STORAGE_PATH =
            Paths.get("data", "scan-history.json");

    private final List<ScanRecord> history = new ArrayList<>();

    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private ScanHistoryRepository scanHistoryRepository;

    @PostConstruct
    public synchronized void initialize() {
        try {
            Files.createDirectories(STORAGE_PATH.getParent());

            if (Files.exists(STORAGE_PATH)
                    && Files.size(STORAGE_PATH) > 0) {

                List<ScanRecord> savedRecords =
                        objectMapper.readValue(
                                STORAGE_PATH.toFile(),
                                new TypeReference<List<ScanRecord>>() {}
                        );

                history.clear();

                if (savedRecords != null) {
                    history.addAll(savedRecords);
                }

                System.out.println(
                        "Scan history restored. Records: " + history.size()
                );

            } else {
                saveHistory();
                System.out.println("New scan history initialized.");
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to initialize scan history.", e
            );
        }
    }

    public synchronized ScanRecord addScan(
            String url,
            String prediction,
            double phishingProbability) {

        ScanRecord record = new ScanRecord(
                history.size() + 1,
                url,
                prediction,
                phishingProbability,
                Instant.now().toString()
        );

        history.add(record);
        
        scanHistoryRepository.save(
                new ScanHistory(url, prediction)
        );

        try {
            saveHistory();
        } catch (RuntimeException e) {
            history.remove(history.size() - 1);
            throw e;
        }

        return record;
    }

    public synchronized List<ScanRecord> getHistory() {
        return Collections.unmodifiableList(
                new ArrayList<>(history)
        );
    }

    private void saveHistory() {
        try {
            Path temporaryPath =
                    Paths.get(STORAGE_PATH.toString() + ".tmp");

            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(temporaryPath.toFile(), history);

            try {
                Files.move(
                        temporaryPath,
                        STORAGE_PATH,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE
                );
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(
                        temporaryPath,
                        STORAGE_PATH,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save scan history.", e
            );
        }
    }

    public static class ScanRecord {

        private int id;
        private String url;
        private String prediction;
        private double phishingProbability;
        private String timestamp;

        public ScanRecord() {
        }

        public ScanRecord(
                int id,
                String url,
                String prediction,
                double phishingProbability,
                String timestamp) {

            this.id = id;
            this.url = url;
            this.prediction = prediction;
            this.phishingProbability = phishingProbability;
            this.timestamp = timestamp;
        }

        public int getId() {
            return id;
        }

        public String getUrl() {
            return url;
        }

        public String getPrediction() {
            return prediction;
        }

        public double getPhishingProbability() {
            return phishingProbability;
        }

        public String getTimestamp() {
            return timestamp;
        }
    }
}