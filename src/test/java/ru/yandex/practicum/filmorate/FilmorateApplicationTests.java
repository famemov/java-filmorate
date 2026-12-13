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
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void checksFilmReleaseDate() throws IOException, InterruptedException {
        try (var context = SpringApplication.run(
                FilmorateApplication.class, "--server.address=127.0.0.1", "--server.port=0");
             var client = HttpClient.newHttpClient()) {
            int port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
            String film = "{\"id\":1,\"name\":\"Фильм\",\"duration\":1,\"releaseDate\":\"%s\"}";
            String filmWithoutDate = "{\"name\":\"Фильм\",\"duration\":1}";

            HttpResponse<String> rejected = send(client, port, "POST", "/films", film.formatted("1895-12-27"));
            assertEquals(400, rejected.statusCode());
            assertTrue(rejected.body().contains("28 декабря 1895 года"));
            assertEquals(400, send(client, port, "POST", "/films", filmWithoutDate).statusCode());
            assertEquals(200, send(client, port, "POST", "/films", film.formatted("1895-12-28")).statusCode());
            assertEquals(400, send(client, port, "PUT", "/films", film.formatted("1895-12-27")).statusCode());
            assertEquals(200, send(client, port, "PUT", "/films", film.formatted("1895-12-28")).statusCode());
        }
    }

    private void assertBadRequest(HttpClient client, int port, String method, String path)
            throws IOException, InterruptedException {
        assertEquals(400, send(client, port, method, path, "").statusCode(), method + " " + path);
    }

    private HttpResponse<String> send(HttpClient client, int port, String method, String path, String body)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();

        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
