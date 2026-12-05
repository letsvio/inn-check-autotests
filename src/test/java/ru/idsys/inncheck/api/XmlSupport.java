package ru.idsys.inncheck.api;

import org.w3c.dom.*;
import org.xml.sax.InputSource;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

final class XmlSupport {
    private XmlSupport() { }
    private static Document parse(String xml) {
        try {
            DocumentBuilderFactory f=DocumentBuilderFactory.newInstance(); f.setNamespaceAware(true);
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setFeature("http://xml.org/sax/features/external-general-entities", false);
            f.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            f.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, ""); f.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            return f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        } catch (Exception e) { throw new IllegalArgumentException("SOAP response is not valid XML", e); }
    }
    static String firstText(String xml, String localName) {
        if (xml == null || xml.isEmpty()) return "";
        NodeList nodes=parse(xml).getElementsByTagNameNS("*", localName);
        return nodes.getLength()==0 ? "" : nodes.item(0).getTextContent().trim();
    }
    static String firstAttribute(String xml, String element, String attribute) {
        if (xml == null || xml.isEmpty()) return "";
        NodeList nodes=parse(xml).getElementsByTagNameNS("*", element);
        return nodes.getLength()==0 ? "" : ((Element)nodes.item(0)).getAttribute(attribute);
    }
    static boolean hasElement(String xml, String... localNames) {
        if (xml == null || xml.isEmpty()) return false;
        try {
            Document document = parse(xml);
            for (String localName : localNames) {
                if (document.getElementsByTagNameNS("*", localName).getLength() > 0) return true;
            }
            return false;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }
    static String redact(String xml) {
        String withoutPasswords = xml.replaceAll("(?is)(<[^>]*\\bPassword\\b[^>]*>).*?(</[^>]*\\bPassword\\s*>)", "$1***$2");
        return withoutPasswords.replaceAll("(?is)(<[^>]*\\bUsername\\b[^>]*>).*?(</[^>]*\\bUsername\\s*>)", "$1***$2");
    }
}
