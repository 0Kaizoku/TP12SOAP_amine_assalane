package com.example.soap;

import com.example.soap.model.Person;
import com.example.soap.service.HelloService;
import com.example.soap.service.HelloServiceImpl;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HelloServiceTest {
    private final HelloService service = new HelloServiceImpl();

    @Test
    void returnsGreeting() {
        assertEquals("Bonjour, Sara !", service.sayHello("Sara"));
    }

    @Test
    void returnsPerson() {
        Person person = service.getPerson("Sara", 22);
        assertEquals("Sara", person.getName());
        assertEquals(22, person.getAge());
    }
}
