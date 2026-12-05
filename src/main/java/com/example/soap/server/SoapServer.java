package com.example.soap.server;

import com.example.soap.security.PasswordCallback;
import com.example.soap.service.HelloService;
import com.example.soap.service.HelloServiceImpl;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;

public class SoapServer {
    public static final String BASE_URL = "http://localhost:8080/services";

    public static Server publish(String address, boolean secure) {
        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setServiceBean(new HelloServiceImpl());
        factory.setAddress(address);

        if (secure) {
            // Authentification des messages SOAP entrants avec WS-Security.
            Map<String, Object> properties = new HashMap<>();
            properties.put("action", "UsernameToken");
            properties.put("passwordType", "PasswordDigest");
            properties.put("passwordCallbackRef", new PasswordCallback(
                    PasswordCallback.username(), PasswordCallback.password()));
            factory.getInInterceptors().add(new WSS4JInInterceptor(properties));
        }
        return factory.create();
    }

    public static void main(String[] args) throws InterruptedException {
        Server publicServer = publish(BASE_URL + "/hello", false);
        try {
            Server secureServer = publish(BASE_URL + "/hello-secure", true);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                secureServer.destroy();
                publicServer.destroy();
            }));
            System.out.println("Service public : " + BASE_URL + "/hello?wsdl");
            System.out.println("Service sécurisé : " + BASE_URL + "/hello-secure?wsdl");
            System.out.println("Ctrl+C pour arrêter le serveur.");
            new CountDownLatch(1).await();
        } catch (RuntimeException e) {
            publicServer.destroy();
            throw e;
        }
    }
}
