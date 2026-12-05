package com.example.soap.client;

import com.example.soap.model.Person;
import com.example.soap.security.PasswordCallback;
import com.example.soap.server.SoapServer;
import com.example.soap.service.HelloService;
import java.util.HashMap;
import java.util.Map;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;

public class SoapClient {
    public static HelloService connect(String address, String username, String password) {
        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress(address);
        HelloService proxy = (HelloService) factory.create();

        if (username != null) {
            Map<String, Object> properties = new HashMap<>();
            properties.put("action", "UsernameToken");
            properties.put("user", username);
            properties.put("passwordType", "PasswordDigest");
            properties.put("passwordCallbackRef", new PasswordCallback(username, password));
            ClientProxy.getClient(proxy).getOutInterceptors()
                    .add(new WSS4JOutInterceptor(properties));
        }
        return proxy;
    }

    public static void main(String[] args) {
        String mode = args.length == 0 ? "public" : args[0];
        String address;
        String username = null;
        String password = null;
        switch (mode) {
            case "public" -> address = SoapServer.BASE_URL + "/hello";
            case "secure" -> {
                address = SoapServer.BASE_URL + "/hello-secure";
                username = PasswordCallback.username();
                password = PasswordCallback.password();
            }
            case "unauthenticated" -> address = SoapServer.BASE_URL + "/hello-secure";
            case "wrong-password" -> {
                address = SoapServer.BASE_URL + "/hello-secure";
                username = PasswordCallback.username();
                password = PasswordCallback.password() + "-incorrect";
            }
            default -> throw new IllegalArgumentException(
                    "Modes : public, secure, unauthenticated, wrong-password");
        }

        HelloService service = connect(address, username, password);
        Client client = ClientProxy.getClient(service);
        try {
            System.out.println(service.sayHello("Etudiant"));
            Person person = service.getPerson("Etudiant", 22);
            System.out.println("Person : " + person.getName() + ", " + person.getAge() + " ans");
        } finally {
            client.destroy();
        }
    }
}
