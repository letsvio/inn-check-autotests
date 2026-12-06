package ru.idsys.inncheck.api;

public class SoapResult {
    private final int httpStatus;
    private final String body;
    public SoapResult(int httpStatus, String body) { this.httpStatus=httpStatus; this.body=body == null ? "" : body; }
    public int getHttpStatus(){return httpStatus;}
    public String getBody(){return body;}
    public String value(String localName) { return XmlSupport.firstText(body, localName); }
    public String attribute(String element, String attribute) { return XmlSupport.firstAttribute(body, element, attribute); }
    public boolean isFault() {
        String normalized = body.toLowerCase(java.util.Locale.ROOT);
        return normalized.contains(":fault") || normalized.contains("<fault") || normalized.contains("faultstring");
    }
    public boolean hasApplicationError() {
        return XmlSupport.hasElement(body, "Error", "Errors", "error", "errors");
    }
    public String toString(){return "HTTP " + httpStatus + " SOAP body=" + XmlSupport.redact(body);}
}
