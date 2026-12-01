package com.phishgaurd.phishgaurd_backend.blockchain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;

public class Block {

    private final int index;
    private final long timestamp;
    private final String url;
    private final String prediction;
    private final double phishingProbability;
    private final String previousHash;
    private final String hash;

    // Constructor for creating a new block
    public Block(
            int index,
            String url,
            String prediction,
            double phishingProbability,
            String previousHash) {

        this(
                index,
                Instant.now().toEpochMilli(),
                url,
                prediction,
                phishingProbability,
                previousHash,
                null
        );
    }

    // Constructor for restoring a block from JSON
    @JsonCreator
    public Block(
            @JsonProperty("index") int index,
            @JsonProperty("timestamp") long timestamp,
            @JsonProperty("url") String url,
            @JsonProperty("prediction") String prediction,
            @JsonProperty("phishingProbability") double phishingProbability,
            @JsonProperty("previousHash") String previousHash,
            @JsonProperty("hash") String savedHash) {

        this.index = index;
        this.timestamp = timestamp;
        this.url = url;
        this.prediction = prediction;
        this.phishingProbability = phishingProbability;
        this.previousHash = previousHash;

        this.hash = savedHash == null
                ? calculateHash()
                : savedHash;
    }

    // Generate SHA-256 hash
    public String calculateHash() {

        try {
            String data =
                    index + "|"
                    + timestamp + "|"
                    + url + "|"
                    + prediction + "|"
                    + Double.toString(phishingProbability) + "|"
                    + previousHash;

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    data.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashBytes);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to calculate block hash.",
                    e
            );
        }
    }

    public int getIndex() {
        return index;
    }

    public long getTimestamp() {
        return timestamp;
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

    public String getPreviousHash() {
        return previousHash;
    }

    public String getHash() {
        return hash;
    }
}