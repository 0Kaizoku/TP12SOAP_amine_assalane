package com.example.soap.service;

import com.example.soap.model.Person;
import jakarta.jws.WebService;

@WebService(endpointInterface = "com.example.soap.service.HelloService",
            targetNamespace = HelloService.NAMESPACE,
            serviceName = "HelloServiceImplService",
            portName = "HelloServicePort")
public class HelloServiceImpl implements HelloService {
    @Override
    public String sayHello(String name) {
        return "Bonjour, " + name + " !";
    }

    @Override
    public Person getPerson(String name, int age) {
        return new Person(name, age);
    }
}
