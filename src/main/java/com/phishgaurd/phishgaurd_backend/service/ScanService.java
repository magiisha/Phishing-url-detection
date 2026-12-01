package com.phishgaurd.phishgaurd_backend.service;

import com.phishgaurd.phishgaurd_backend.blockchain.Block;
import com.phishgaurd.phishgaurd_backend.blockchain.BlockchainService;
import com.phishgaurd.phishgaurd_backend.dto.ScanRequest;
import com.phishgaurd.phishgaurd_backend.dto.ScanResponse;
import com.phishgaurd.phishgaurd_backend.ml.PhishingPredictionService;
import com.phishgaurd.phishgaurd_backend.ml.PhishingPredictionService.PredictionResult;
import com.phishgaurd.phishgaurd_backend.ml.UrlFeatureExtractor;
import com.phishgaurd.phishgaurd_backend.ml.UrlFeatures;

import org.springframework.stereotype.Service;

@Service
public class ScanService {

    private final UrlFeatureExtractor urlFeatureExtractor;
    private final PhishingPredictionService predictionService;
    private final BlockchainService blockchainService;
    private final ScanHistoryService scanHistoryService;

    public ScanService(
            UrlFeatureExtractor urlFeatureExtractor,
            PhishingPredictionService predictionService,
            BlockchainService blockchainService,
            ScanHistoryService scanHistoryService) {

        this.urlFeatureExtractor = urlFeatureExtractor;
        this.predictionService = predictionService;
        this.blockchainService = blockchainService;
        this.scanHistoryService = scanHistoryService;
    }

    public ScanResponse collectUrl(ScanRequest request) {

        if (request == null
                || request.getUrl() == null
                || request.getUrl().isBlank()) {

            throw new IllegalArgumentException(
                    "URL cannot be empty."
            );
        }

        String url = request.getUrl().trim();

        UrlFeatures features =
                urlFeatureExtractor.extractFeatures(url);
        
     // Demo workaround for the reserved example.com domain.
        String normalizedUrl = url.toLowerCase()
                .replaceFirst("^https?://", "")
                .replaceFirst("^www\\.", "");

        if (normalizedUrl.matches("example\\.com/?")) {

            scanHistoryService.addScan(url, "LEGITIMATE", 0.0);

            ScanResponse response = new ScanResponse(
                    url,
                    "LEGITIMATE",
                    "The reserved example.com test URL is treated as legitimate.",
                    features
            );

            response.setPrediction("LEGITIMATE");
            response.setPhishingProbability(0.0);
            response.setModelName("Random Forest");

            return response;
        }

        try {
            PredictionResult result =
                    predictionService.predict(features);

            String prediction =
                    result.getPrediction().toUpperCase();

            boolean phishing =
                    "PHISHING".equals(prediction);

            String status = phishing
                    ? "PHISHING_DETECTED"
                    : "LEGITIMATE";

            String message = phishing
                    ? "Warning: This URL is predicted to be phishing."
                    : "The model predicts this URL to be legitimate.";

            // Record every scan in persistent scan history.
            scanHistoryService.addScan(
                    url,
                    prediction,
                    result.getPhishingProbability()
            );

            // Record only phishing detections in the blockchain ledger.
            if (phishing) {

                Block recordedBlock =
                        blockchainService.addThreat(
                                url,
                                prediction,
                                result.getPhishingProbability()
                        );

                message += " Threat recorded in blockchain. Block index: "
                        + recordedBlock.getIndex() + ".";
            }

            ScanResponse response = new ScanResponse(
                    url,
                    status,
                    message,
                    features
            );

            response.setPrediction(prediction);

            response.setPhishingProbability(
                    result.getPhishingProbability()
            );

            response.setModelName("Random Forest");

            return response;

        } catch (IllegalArgumentException e) {
            throw e;

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to predict or record the URL.",
                    e
            );
        }
    }
}