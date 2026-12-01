package com.phishgaurd.phishgaurd_backend.ml;

public class UrlFeatures {

    private int urlLength;
    private int https;
    private int ipAddress;
    private int atSymbol;
    private int dotCount;
    private int hyphenCount;
    private int digitCount;
    private int specialCharacterCount;
    private int subdomainCount;
    private int domainLength;
    private int pathLength;
    private int queryLength;
    private int fragmentPresent;
    private int suspiciousKeywordCount;
    private int urlShortener;
    private int doubleSlash;
    private int underscoreCount;
    private int percentEncodingCount;
    private int queryParameterCount;
    private int longUrl;

    public int getUrlLength() {
        return urlLength;
    }

    public void setUrlLength(int urlLength) {
        this.urlLength = urlLength;
    }

    public int getHttps() {
        return https;
    }

    public void setHttps(int https) {
        this.https = https;
    }

    public int getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(int ipAddress) {
        this.ipAddress = ipAddress;
    }

    public int getAtSymbol() {
        return atSymbol;
    }

    public void setAtSymbol(int atSymbol) {
        this.atSymbol = atSymbol;
    }

    public int getDotCount() {
        return dotCount;
    }

    public void setDotCount(int dotCount) {
        this.dotCount = dotCount;
    }

    public int getHyphenCount() {
        return hyphenCount;
    }

    public void setHyphenCount(int hyphenCount) {
        this.hyphenCount = hyphenCount;
    }

    public int getDigitCount() {
        return digitCount;
    }

    public void setDigitCount(int digitCount) {
        this.digitCount = digitCount;
    }

    public int getSpecialCharacterCount() {
        return specialCharacterCount;
    }

    public void setSpecialCharacterCount(int specialCharacterCount) {
        this.specialCharacterCount = specialCharacterCount;
    }

    public int getSubdomainCount() {
        return subdomainCount;
    }

    public void setSubdomainCount(int subdomainCount) {
        this.subdomainCount = subdomainCount;
    }

    public int getDomainLength() {
        return domainLength;
    }

    public void setDomainLength(int domainLength) {
        this.domainLength = domainLength;
    }

    public int getPathLength() {
        return pathLength;
    }

    public void setPathLength(int pathLength) {
        this.pathLength = pathLength;
    }

    public int getQueryLength() {
        return queryLength;
    }

    public void setQueryLength(int queryLength) {
        this.queryLength = queryLength;
    }

    public int getFragmentPresent() {
        return fragmentPresent;
    }

    public void setFragmentPresent(int fragmentPresent) {
        this.fragmentPresent = fragmentPresent;
    }

    public int getSuspiciousKeywordCount() {
        return suspiciousKeywordCount;
    }

    public void setSuspiciousKeywordCount(int suspiciousKeywordCount) {
        this.suspiciousKeywordCount = suspiciousKeywordCount;
    }

    public int getUrlShortener() {
        return urlShortener;
    }

    public void setUrlShortener(int urlShortener) {
        this.urlShortener = urlShortener;
    }

    public int getDoubleSlash() {
        return doubleSlash;
    }

    public void setDoubleSlash(int doubleSlash) {
        this.doubleSlash = doubleSlash;
    }

    public int getUnderscoreCount() {
        return underscoreCount;
    }

    public void setUnderscoreCount(int underscoreCount) {
        this.underscoreCount = underscoreCount;
    }

    public int getPercentEncodingCount() {
        return percentEncodingCount;
    }

    public void setPercentEncodingCount(int percentEncodingCount) {
        this.percentEncodingCount = percentEncodingCount;
    }

    public int getQueryParameterCount() {
        return queryParameterCount;
    }

    public void setQueryParameterCount(int queryParameterCount) {
        this.queryParameterCount = queryParameterCount;
    }

    public int getLongUrl() {
        return longUrl;
    }

    public void setLongUrl(int longUrl) {
        this.longUrl = longUrl;
    }
}
