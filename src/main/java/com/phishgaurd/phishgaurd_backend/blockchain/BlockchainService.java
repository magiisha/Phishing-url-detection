package com.phishgaurd.phishgaurd_backend.blockchain;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class BlockchainService {

    private static final Path STORAGE_PATH =
            Paths.get("data", "blockchain.json");

    private final List<Block> chain = new ArrayList<>();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public synchronized void initializeBlockchain() {

        try {
            Files.createDirectories(STORAGE_PATH.getParent());

            if (Files.exists(STORAGE_PATH)
                    && Files.size(STORAGE_PATH) > 0) {

                List<Block> savedBlocks = objectMapper.readValue(
                        STORAGE_PATH.toFile(),
                        new TypeReference<List<Block>>() {}
                );

                if (savedBlocks == null || savedBlocks.isEmpty()) {
                    throw new IllegalStateException(
                            "Saved blockchain is empty."
                    );
                }

                chain.clear();
                chain.addAll(savedBlocks);

                if (!isChainValid()) {
                    chain.clear();

                    throw new IllegalStateException(
                            "Saved blockchain failed integrity validation."
                    );
                }

                System.out.println(
                        "Blockchain restored successfully. Blocks: "
                        + chain.size()
                );

            } else {

                chain.clear();

                Block genesisBlock = new Block(
                        0,
                        "GENESIS",
                        "GENESIS",
                        0.0,
                        "0"
                );

                chain.add(genesisBlock);

                saveBlockchain();

                System.out.println(
                        "New blockchain created successfully."
                );
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to load or initialize blockchain storage.",
                    e
            );
        }
    }

    public synchronized Block addThreat(
            String url,
            String prediction,
            double phishingProbability) {

        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException(
                    "URL cannot be empty."
            );
        }

        if (!"PHISHING".equalsIgnoreCase(prediction)) {
            throw new IllegalArgumentException(
                    "Only phishing predictions can be recorded."
            );
        }

        if (!Double.isFinite(phishingProbability)
                || phishingProbability < 0
                || phishingProbability > 100) {

            throw new IllegalArgumentException(
                    "Probability must be between 0 and 100."
            );
        }

        Block previousBlock = chain.get(chain.size() - 1);

        Block newBlock = new Block(
                chain.size(),
                url,
                prediction.toUpperCase(),
                phishingProbability,
                previousBlock.getHash()
        );

        chain.add(newBlock);

        try {
            saveBlockchain();
        } catch (RuntimeException e) {
            chain.remove(chain.size() - 1);

            throw e;
        }

        return newBlock;
    }

    public synchronized List<Block> getChain() {

        return Collections.unmodifiableList(
                new ArrayList<>(chain)
        );
    }

    public synchronized boolean isChainValid() {

        if (chain.isEmpty()) {
            return false;
        }

        Block genesisBlock = chain.get(0);

        if (genesisBlock.getIndex() != 0
                || !"GENESIS".equals(genesisBlock.getUrl())
                || !"GENESIS".equals(genesisBlock.getPrediction())
                || !"0".equals(genesisBlock.getPreviousHash())
                || !genesisBlock.getHash().equals(
                        genesisBlock.calculateHash())) {

            return false;
        }

        for (int i = 1; i < chain.size(); i++) {

            Block currentBlock = chain.get(i);
            Block previousBlock = chain.get(i - 1);

            if (currentBlock.getIndex() != i) {
                return false;
            }

            if (!currentBlock.getHash().equals(
                    currentBlock.calculateHash())) {

                return false;
            }

            if (!currentBlock.getPreviousHash().equals(
                    previousBlock.getHash())) {

                return false;
            }
        }

        return true;
    }

    public synchronized int getChainLength() {
        return chain.size();
    }

    private void saveBlockchain() {

        try {
            Path temporaryPath = Paths.get(
                    STORAGE_PATH.toString() + ".tmp"
            );

            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(temporaryPath.toFile(), chain);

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
                    "Unable to save blockchain to disk.",
                    e
            );
        }
    }
}