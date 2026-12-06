package ru.idsys.inncheck.api;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.response.Response;
import ru.idsys.inncheck.config.Settings;
import ru.idsys.inncheck.model.Customer;
import java.util.UUID;
import java.util.logging.Logger;

/** Минималистичный SOAP-клиент (стиль document/literal) с аутентификацией WS-Security (UsernameToken / PasswordText). */
public class SoapClient {
    private static final Logger LOG=Logger.getLogger(SoapClient.class.getName());
    private static final String SOAP="http://schemas.xmlsoap.org/soap/envelope/";
    private static final String WSSE="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd";
    private static final String WSU="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-utility-1.0.xsd";
    private static final String TNS="http://www.id-sys.ru/schemas/idbank/customer/2015/0.01/";
    private static final String ID="http://www.id-sys.ru/schemas/idbank/common/2012/0.01/";

    public SoapResult submit(Customer customer) { return post(envelope(customerXml(customer))); }
    public SoapResult poll(String queryId) { return post(envelope("<tns:DataFilter><tns:FilterItem>INN_MATCH</tns:FilterItem></tns:DataFilter>"+
            "<tns:Customers><tns:Customer><tns:queryID>"+escape(queryId)+"</tns:queryID></tns:Customer></tns:Customers>")); }
    public SoapResult submitWithCredentials(Customer customer, String username, String password) {
        return post(envelope(customerXml(customer), username, password));
    }
    private SoapResult post(String xml) {
        LOG.info("SOAP POST " + Settings.soapEndpoint() + " (request body redacted)");
        Response response=RestAssured.given()
                .config(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", Settings.httpTimeoutMs())
                        .setParam("http.socket.timeout", Settings.httpTimeoutMs())))
                .contentType("text/xml; charset=UTF-8")
                .header("SOAPAction", "\""+TNS+"/LookupCustomers\"")
                .body(xml).post(Settings.soapEndpoint());
        SoapResult result=new SoapResult(response.statusCode(), response.asString());
        LOG.info("SOAP response HTTP " + result.getHttpStatus() + "; bytes=" + result.getBody().length());
        return result;
    }
    private String envelope(String body) { return envelope(body, Settings.wsUsername(), Settings.wsPassword()); }
    private String envelope(String body, String username, String password) {
        if (username==null || username.isEmpty() || password==null || password.isEmpty())
            throw new IllegalStateException("Set WS_USERNAME and WS_PASSWORD before API tests");
        return "<soap:Envelope xmlns:soap=\""+SOAP+"\" xmlns:wsse=\""+WSSE+"\" xmlns:wsu=\""+WSU+"\" xmlns:tns=\""+TNS+"\" xmlns:id=\""+ID+"\">"+
                "<soap:Header><wsse:Security soap:mustUnderstand=\"1\"><wsse:UsernameToken wsu:Id=\"uuid_"+UUID.randomUUID()+"\">"+
                "<wsse:Username>"+escape(username)+"</wsse:Username><wsse:Password Type=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText\">"+escape(password)+"</wsse:Password>"+
                "</wsse:UsernameToken></wsse:Security></soap:Header><soap:Body><tns:LookupCustomersRq>"+body+"</tns:LookupCustomersRq></soap:Body></soap:Envelope>";
    }
    private String customerXml(Customer c) {
        StringBuilder xml=new StringBuilder("<tns:DataFilter><tns:FilterItem>INN_MATCH</tns:FilterItem></tns:DataFilter><tns:Customers><tns:Customer><tns:FIO>");
        xml.append(tag("id:Surname",c.getSurname())).append(tag("id:FirstName",c.getFirstName()));
        if(c.getPatronymic()!=null && !c.getPatronymic().isEmpty()) xml.append(tag("id:Patronymic",c.getPatronymic()));
        xml.append("</tns:FIO>").append(tag("tns:INN",c.getInn())).append("<tns:Identification type=\"").append(escape(c.getDocumentType())).append("\">")
                .append(tag("id:Series",c.getSeries())).append(tag("id:Number",c.getNumber()));
        if(c.getIssuer()!=null && !c.getIssuer().isEmpty()) xml.append(tag("id:Issuer",c.getIssuer()));
        if(c.getDepartmentCode()!=null && !c.getDepartmentCode().isEmpty()) xml.append(tag("id:DeptCode",c.getDepartmentCode()));
        if(c.getIssued()!=null && !c.getIssued().isEmpty()) xml.append(tag("id:Issued",c.getIssued()));
        return xml.append("</tns:Identification></tns:Customer></tns:Customers>").toString();
    }
    private String tag(String name, String value) { return "<"+name+">"+escape(value)+"</"+name+">"; }
    private String escape(String text) { return text==null ? "" : text.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&apos;"); }
}
