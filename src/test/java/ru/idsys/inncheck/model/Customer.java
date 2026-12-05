package ru.idsys.inncheck.model;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Input payload for the INN_MATCH scenario. */
public class Customer {
    private final String surname, firstName, patronymic, inn, documentType, series, number, issuer, departmentCode, issued;
    public Customer(String surname, String firstName, String patronymic, String inn, String documentType,
                    String series, String number, String issuer, String departmentCode, String issued) {
        this.surname=surname; this.firstName=firstName; this.patronymic=patronymic; this.inn=inn;
        this.documentType=documentType; this.series=series; this.number=number; this.issuer=issuer;
        this.departmentCode=departmentCode; this.issued=issued;
    }
    public static Customer matchingFixture() {
        return new Customer("ЧАХЛОВ", "ПЕТР", "АЛЕКСЕЕВИЧ", "010205004656", "21", "2202",
                "919928", "", "000-000", "2002-11-16");
    }
    public static Customer uniqueUiFixture() {
        String documentNumber = String.format(Locale.ROOT,
                "%06d", ThreadLocalRandom.current().nextInt(100_000, 1_000_000));
        return matchingFixture().withNumber(documentNumber);
    }
    public Customer withSurname(String value) { return new Customer(value, firstName, patronymic, inn, documentType, series, number, issuer, departmentCode, issued); }
    public Customer withInn(String value) { return new Customer(surname, firstName, patronymic, value, documentType, series, number, issuer, departmentCode, issued); }
    public Customer withNumber(String value) { return new Customer(surname, firstName, patronymic, inn, documentType, series, value, issuer, departmentCode, issued); }
    public Customer withDepartmentCode(String value) { return new Customer(surname, firstName, patronymic, inn, documentType, series, number, issuer, value, issued); }
    public String getSurname(){return surname;} public String getFirstName(){return firstName;} public String getPatronymic(){return patronymic;}
    public String getInn(){return inn;} public String getDocumentType(){return documentType;} public String getSeries(){return series;}
    public String getNumber(){return number;} public String getIssuer(){return issuer;} public String getDepartmentCode(){return departmentCode;} public String getIssued(){return issued;}
}
