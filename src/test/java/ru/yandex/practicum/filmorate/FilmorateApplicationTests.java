package ru.yandex.practicum.filmorate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FilmorateApplicationTests {

    @Test
    void rejectsRequestsWithoutBody() throws IOException, InterruptedException {
        // Порт 0 позволяет серверу выбрать свободный порт.
        try (var context = SpringApplication.run(
                FilmorateApplication.class, "--server.address=127.0.0.1", "--server.port=0");
             var client = HttpClient.newHttpClient()) {
            int port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();

            assertBadRequest(client, port, "POST", "/films");
            assertBadRequest(client, port, "POST", "/users");
            assertBadRequest(client, port, "PUT", "/films");
            assertBadRequest(client, port, "PUT", "/users");
        }
    }

    private void assertBadRequest(HttpClient client, int port, String method, String path)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());

        assertEquals(400, response.statusCode(), method + " " + path);
    }
}
