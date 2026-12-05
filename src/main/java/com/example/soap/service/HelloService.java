package com.example.soap.service;

import com.example.soap.model.Person;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService(name = "HelloService", targetNamespace = HelloService.NAMESPACE)
public interface HelloService {
    String NAMESPACE = "http://example.com/hello";

    @WebMethod
    @WebResult(name = "message")
    String sayHello(@WebParam(name = "name") String name);

    @WebMethod
    @WebResult(name = "person")
    Person getPerson(@WebParam(name = "name") String name,
                     @WebParam(name = "age") int age);
}
