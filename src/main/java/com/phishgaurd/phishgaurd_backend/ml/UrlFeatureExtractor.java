package com.phishgaurd.phishgaurd_backend.ml;

import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class UrlFeatureExtractor {

    private static final Set<String> SUSPICIOUS_KEYWORDS = Set.of(
            "login",
            "signin",
            "verify",
            "verification",
            "secure",
            "account",
            "update",
            "password",
            "bank",
            "confirm",
            "wallet",
            "credential",
            "payment",
            "invoice",
            "webscr"
    );

    private static final Set<String> URL_SHORTENERS = Set.of(
            "bit.ly",
            "tinyurl.com",
            "t.co",
            "goo.gl",
            "is.gd",
            "buff.ly",
            "ow.ly",
            "shorturl.at"
    );

    private static final Pattern IPV4_PATTERN = Pattern.compile(
            "^(\\d{1,3}\\.){3}\\d{1,3}$"
    );

    public UrlFeatures extractFeatures(String url) {

        UrlFeatures features = new UrlFeatures();

        String normalizedUrl = normalizeUrl(url);

        try {
            URI uri = URI.create(normalizedUrl);

            String host = uri.getHost() == null
                    ? ""
                    : uri.getHost().toLowerCase();

            String path = uri.getPath() == null
                    ? ""
                    : uri.getPath();

            String query = uri.getQuery() == null
                    ? ""
                    : uri.getQuery();

            String fragment = uri.getFragment() == null
                    ? ""
                    : uri.getFragment();

            String lowerUrl = normalizedUrl.toLowerCase();

            // 1. URL length
            features.setUrlLength(normalizedUrl.length());

            // 2. HTTPS
            features.setHttps(
                    "https".equalsIgnoreCase(uri.getScheme()) ? 1 : 0
            );

            // 3. IP address
            features.setIpAddress(
                    isIpAddress(host) ? 1 : 0
            );

            // 4. @ symbol
            features.setAtSymbol(
                    normalizedUrl.contains("@") ? 1 : 0
            );

            // 5. Dot count
            features.setDotCount(
                    countCharacter(normalizedUrl, '.')
            );

            // 6. Hyphen count
            features.setHyphenCount(
                    countCharacter(normalizedUrl, '-')
            );

            // 7. Digit count
            features.setDigitCount(
                    countDigits(normalizedUrl)
            );

            // 8. Special characters
            features.setSpecialCharacterCount(
                    countSpecialCharacters(normalizedUrl)
            );

            // 9. Subdomain count
            features.setSubdomainCount(
                    calculateSubdomainCount(host)
            );

            // 10. Domain length
            features.setDomainLength(host.length());

            // 11. Path length
            features.setPathLength(path.length());

            // 12. Query length
            features.setQueryLength(query.length());

            // 13. Fragment
            features.setFragmentPresent(
                    fragment.isEmpty() ? 0 : 1
            );

            // 14. Suspicious keywords
            features.setSuspiciousKeywordCount(
                    countSuspiciousKeywords(lowerUrl)
            );

            // 15. URL shortener
            features.setUrlShortener(
                    isUrlShortener(host) ? 1 : 0
            );

            // 16. Double slash after protocol
            String withoutProtocol = lowerUrl
                    .replaceFirst("^https?://", "");

            features.setDoubleSlash(
                    withoutProtocol.contains("//") ? 1 : 0
            );

            // 17. Underscore
            features.setUnderscoreCount(
                    countCharacter(normalizedUrl, '_')
            );

            // 18. Percent encoding
            features.setPercentEncodingCount(
                    countPercentEncoding(normalizedUrl)
            );

            // 19. Query parameters
            features.setQueryParameterCount(
                    countQueryParameters(query)
            );

            // 20. Long URL
            features.setLongUrl(
                    normalizedUrl.length() > 75 ? 1 : 0
            );

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Unable to extract features from URL"
            );
        }

        return features;
    }

    private String normalizeUrl(String url) {

        String normalized = url.trim();

        if (!normalized.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*$")) {
            normalized = "https://" + normalized;
        }

        return normalized;
    }

    private boolean isIpAddress(String host) {

        if (!IPV4_PATTERN.matcher(host).matches()) {
            return false;
        }

        String[] parts = host.split("\\.");

        for (String part : parts) {
            try {
                int value = Integer.parseInt(part);

                if (value < 0 || value > 255) {
                    return false;
                }

            } catch (NumberFormatException e) {
                return false;
            }
        }

        return true;
    }

    private int countCharacter(String value, char character) {

        int count = 0;

        for (char current : value.toCharArray()) {
            if (current == character) {
                count++;
            }
        }

        return count;
    }

    private int countDigits(String value) {

        int count = 0;

        for (char character : value.toCharArray()) {
            if (Character.isDigit(character)) {
                count++;
            }
        }

        return count;
    }

    private int countSpecialCharacters(String value) {

        int count = 0;

        for (char character : value.toCharArray()) {

            if (!Character.isLetterOrDigit(character)
                    && character != ':'
                    && character != '/'
                    && character != '.'
                    && character != '-'
                    && character != '_') {

                count++;
            }
        }

        return count;
    }

    private int calculateSubdomainCount(String host) {

        if (host.isEmpty() || isIpAddress(host)) {
            return 0;
        }

        String[] parts = host.split("\\.");

        if (parts.length <= 2) {
            return 0;
        }

        return parts.length - 2;
    }

    private int countSuspiciousKeywords(String url) {

        int count = 0;

        for (String keyword : SUSPICIOUS_KEYWORDS) {

            if (url.contains(keyword)) {
                count++;
            }
        }

        return count;
    }

    private boolean isUrlShortener(String host) {

        return URL_SHORTENERS.contains(host);
    }

    private int countPercentEncoding(String url) {

        int count = 0;

        for (int i = 0; i < url.length() - 2; i++) {

            if (url.charAt(i) == '%'
                    && isHexDigit(url.charAt(i + 1))
                    && isHexDigit(url.charAt(i + 2))) {

                count++;
            }
        }

        return count;
    }

    private boolean isHexDigit(char character) {

        return Character.digit(character, 16) != -1;
    }

    private int countQueryParameters(String query) {

        if (query == null || query.isBlank()) {
            return 0;
        }

        return query.split("&").length;
    }
}
