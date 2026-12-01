package com.phishgaurd.phishgaurd_backend.ml;


public class UrlFeatureVectorizer {

    public double[] toVector(UrlFeatures features) {

        return new double[] {
            features.getUrlLength(),                // 1. URL length
            features.getHttps(),                    // 2. HTTPS
            features.getIpAddress(),                // 3. IP address
            features.getAtSymbol(),                 // 4. @ symbol
            features.getDotCount(),                 // 5. Dot count
            features.getHyphenCount(),              // 6. Hyphen count
            features.getDigitCount(),               // 7. Digit count
            features.getSpecialCharacterCount(),    // 8. Special characters
            features.getSubdomainCount(),            // 9. Subdomain count
            features.getDomainLength(),              // 10. Domain length
            features.getPathLength(),                // 11. Path length
            features.getQueryLength(),               // 12. Query length
            features.getFragmentPresent(),            // 13. Fragment
            features.getSuspiciousKeywordCount(),    // 14. Suspicious keywords
            features.getUrlShortener(),              // 15. URL shortener
            features.getDoubleSlash(),                // 16. Double slash
            features.getUnderscoreCount(),            // 17. Underscore
            features.getPercentEncodingCount(),       // 18. Percent encoding
            features.getQueryParameterCount(),        // 19. Query parameters
            features.getLongUrl()                     // 20. Long URL
        };
    }
}