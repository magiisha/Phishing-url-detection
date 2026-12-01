package com.phishgaurd.phishgaurd_backend.blockchain;

import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/blockchain")
public class BlockchainController {

    private final BlockchainService blockchainService;

    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    // Get the complete blockchain
    @GetMapping("/chain")
    public ResponseEntity<List<Block>> getBlockchain() {
        return ResponseEntity.ok(blockchainService.getChain());
    }

    // Validate blockchain integrity
    @GetMapping("/validate")
    public ResponseEntity<BlockchainValidationResponse> validateBlockchain() {

        boolean valid = blockchainService.isChainValid();

        BlockchainValidationResponse response =
                new BlockchainValidationResponse(
                        valid,
                        blockchainService.getChainLength(),
                        valid
                                ? "Blockchain integrity verified"
                                : "Blockchain integrity check failed"
                );

        return ResponseEntity.ok(response);
    }

    // Retrieve only recorded phishing threats
    @GetMapping("/threats")
    public ResponseEntity<List<Block>> getThreats() {

        List<Block> threats = blockchainService.getChain()
                .stream()
                .filter(block -> "PHISHING".equalsIgnoreCase(block.getPrediction()))
                .toList();

        return ResponseEntity.ok(threats);
    }

    // Search the blockchain for a URL
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchUrl(
            @RequestParam String url) {

        if (url == null || url.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "URL must not be empty")
            );
        }

        String searchedUrl = url.trim();

        List<Block> matches = blockchainService.getChain()
                .stream()
                .filter(block -> block.getUrl() != null)
                .filter(block -> block.getUrl().equalsIgnoreCase(searchedUrl))
                .filter(block -> "PHISHING".equalsIgnoreCase(block.getPrediction()))
                .toList();

        return ResponseEntity.ok(
                Map.of(
                        "url", searchedUrl,
                        "found", !matches.isEmpty(),
                        "occurrences", matches.size(),
                        "threats", matches
                )
        );
    }

    // Get basic blockchain statistics
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStatistics() {

        List<Block> chain = blockchainService.getChain();

        long threatCount = chain.stream()
                .filter(block ->
                        "PHISHING".equalsIgnoreCase(block.getPrediction()))
                .count();

        long genesisCount = chain.stream()
                .filter(block -> block.getIndex() == 0)
                .count();

        return ResponseEntity.ok(
                Map.of(
                        "chainLength", chain.size(),
                        "threatCount", threatCount,
                        "genesisBlocks", genesisCount,
                        "integrityValid", blockchainService.isChainValid()
                )
        );
    }

    public static class BlockchainValidationResponse {

        private final boolean valid;
        private final int chainLength;
        private final String message;

        public BlockchainValidationResponse(
                boolean valid,
                int chainLength,
                String message) {
            this.valid = valid;
            this.chainLength = chainLength;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public int getChainLength() {
            return chainLength;
        }

        public String getMessage() {
            return message;
        }
    }
}