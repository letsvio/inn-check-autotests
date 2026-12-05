package ru.idsys.inncheck.utils;

import ru.idsys.inncheck.model.Customer;

public class TestContext {
    private Customer customer;
    private String queryId;
    private String status;
    public Customer getCustomer(){return customer;} public void setCustomer(Customer customer){this.customer=customer;}
    public String getQueryId(){return queryId;} public void setQueryId(String queryId){this.queryId=queryId;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
}
