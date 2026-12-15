package com.artur_sres.multinova.security;

import com.artur_sres.multinova.domain.User;
import com.artur_sres.multinova.service.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "MULTINOVA_ISOLATION_TEST", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestExecutionListeners(DependencyInjectionTestExecutionListener.class)
class AccountIsolationIntegrationTests {
    @Autowired JdbcTemplate jdbc;
    @Autowired JwtService jwt;
    @Autowired Environment environment;

    @Test
    void accountsCannotReadOrModifyEachOthersResources() throws Exception {
        long ownerId = jdbc.queryForObject("INSERT INTO users(name,email,password,is_verified) VALUES ('Loja A','a@example.invalid','hash',true) RETURNING id", Long.class);
        long visitorId = jdbc.queryForObject("INSERT INTO users(name,email,password,is_verified) VALUES ('Loja B','b@example.invalid','hash',true) RETURNING id", Long.class);
        long productId = jdbc.queryForObject("INSERT INTO products(user_id,name,stock) VALUES (?,'Produto privado A',3) RETURNING id", Long.class, ownerId);
        jdbc.update("INSERT INTO prices(product_id,purchase_price,sale_price) VALUES (?,10,20)", productId);
        long customerId = jdbc.queryForObject("INSERT INTO customers(user_id,name,debt_balance) VALUES (?,'Cliente privado A',0) RETURNING id", Long.class, ownerId);
        User owner = new User(); owner.setId(ownerId); owner.setEmail("a@example.invalid");
        User visitor = new User(); visitor.setId(visitorId); visitor.setEmail("b@example.invalid");
        String ownerToken = jwt.generateToken(owner);
        String visitorToken = jwt.generateToken(visitor);

        assertEquals(200, request("GET", "/products/" + productId, ownerToken, null).statusCode());
        assertEquals(200, request("GET", "/customers/" + customerId, ownerToken, null).statusCode());
        assertEquals(404, request("GET", "/products/" + productId, visitorToken, null).statusCode());
        assertEquals(404, request("GET", "/customers/" + customerId, visitorToken, null).statusCode());
        assertEquals(403, request("GET", "/products/" + productId + "/prices", visitorToken, null).statusCode());
        assertEquals(404, request("PATCH", "/customers/" + customerId, visitorToken, "{\"name\":\"Alterado\"}").statusCode());
        assertEquals(404, request("DELETE", "/products/" + productId, visitorToken, null).statusCode());
        assertFalse(request("GET", "/products", visitorToken, null).body().contains("Produto privado A"));
        assertFalse(request("GET", "/customers", visitorToken, null).body().contains("Cliente privado A"));
        assertEquals("Cliente privado A", jdbc.queryForObject("SELECT name FROM customers WHERE id=?", String.class, customerId));
    }

    private HttpResponse<String> request(String method, String path, String token, String body) throws Exception {
        String base = "http://127.0.0.1:" + environment.getProperty("local.server.port");
        var builder = HttpRequest.newBuilder(URI.create(base + path)).header("Authorization", "Bearer " + token);
        if (body != null) builder.header("Content-Type", "application/json");
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        return HttpClient.newHttpClient().send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
