package com.example.soap;

import com.example.soap.client.SoapClient;
import com.example.soap.security.PasswordCallback;
import com.example.soap.server.SoapServer;
import com.example.soap.service.HelloService;
import jakarta.xml.ws.WebServiceException;
import java.io.IOException;
import java.net.ServerSocket;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.frontend.ClientProxy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SoapEndpointTest {
    private static String base;
    private static Server publicServer;
    private static Server secureServer;

    @BeforeAll
    static void start() throws IOException {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        base = "http://localhost:" + port + "/services";
        publicServer = SoapServer.publish(base + "/hello", false);
        secureServer = SoapServer.publish(base + "/hello-secure", true);
    }

    @AfterAll
    static void stop() {
        if (secureServer != null) secureServer.destroy();
        if (publicServer != null) publicServer.destroy();
    }

    @Test
    void acceptsPublicRequest() {
        HelloService client = SoapClient.connect(base + "/hello", null, null);
        try {
            assertEquals("Bonjour, Sara !", client.sayHello("Sara"));
            assertEquals(22, client.getPerson("Sara", 22).getAge());
        } finally { ClientProxy.getClient(client).destroy(); }
    }

    @Test
    void acceptsAuthenticatedRequest() {
        HelloService client = SoapClient.connect(base + "/hello-secure",
                PasswordCallback.username(), PasswordCallback.password());
        try {
            assertEquals("Bonjour, Sara !", client.sayHello("Sara"));
        } finally { ClientProxy.getClient(client).destroy(); }
    }

    @Test
    void rejectsMissingToken() {
        HelloService client = SoapClient.connect(base + "/hello-secure", null, null);
        try {
            assertThrows(WebServiceException.class, () -> client.sayHello("Sara"));
        } finally { ClientProxy.getClient(client).destroy(); }
    }

    @Test
    void rejectsWrongPassword() {
        HelloService client = SoapClient.connect(base + "/hello-secure",
                PasswordCallback.username(), PasswordCallback.password() + "-incorrect");
        try {
            assertThrows(WebServiceException.class, () -> client.sayHello("Sara"));
        } finally { ClientProxy.getClient(client).destroy(); }
    }
}
