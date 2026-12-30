package com.signoraann.javalearning.lesson34;

import com.signoraann.javalearning.lesson23.UserConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
    private static final UserConverter<User> CONVERTER = new UserConverter<>(User.class);
    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    static void main() {
        try (Scanner scanner = new Scanner(System.in);
                final HttpClient client = HttpClient.newHttpClient()) {
            String menuChoice;
            do {

                LOGGER.info("""
                        Menu:
                        1. Compare strings
                        2. Do GET request
                        3. Exit
                        Enter an option:
                    """);
                menuChoice = scanner.nextLine();
                try {
                    String message = switch (menuChoice) {
                        case "1" -> {
                            String a = "Hello";
                            compareStrings(a, scanner);
                            yield "compared Strings different ways";
                        }
                        case "2" -> {
                            printAllUsersUsingGetRequest(client, BASE_URL + "/users");
                            printAllUsersUsingGetRequest(client, BASE_URL + "/wrongUrl");
                            yield "printed users using GET query";
                        }
                        case "3" -> "Close program";
                        default -> "Unknown menu option";
                    };
                    LOGGER.info("{}", message);

                } catch (ResourceNotFoundException ex) {
                    LOGGER.warn(ex.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    LOGGER.warn("Request failed!", e);
                } catch (IOException exception) {
                    LOGGER.warn("Request failed!", exception);
                } catch (RuntimeException e) {
                    LOGGER.error("Operation failed: ", e);
                }
            } while (!"3".equals(menuChoice));
        }
    }

    private static void compareStrings(String a, Scanner scanner) {
        LOGGER.info("Input 'Hello' ");
        String b = scanner.nextLine();
        while (!a.equals(b)) {
            LOGGER.warn("Wrong input! Enter word 'Hello' please!");
            b = scanner.nextLine();
        }
        LOGGER.info("a==b result: {}", a == b); // false
        LOGGER.info("a.equals(b) result: {}", a.equals(b)); // true

        String c = "Ann";
        String d = "Ann";
        LOGGER.info("c==d result: {}", c == d); // true
        LOGGER.info("c.equals(d) result: {}", c.equals(d)); // true
    }

    private static void printAllUsersUsingGetRequest(HttpClient client, String url)
            throws ResourceNotFoundException, InterruptedException, IOException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        int status = response.statusCode();
        LOGGER.info("Status code: {}", status);
        try (InputStream body = response.body();
                Reader reader = new InputStreamReader(body, StandardCharsets.UTF_8)) {
            if (status == 200) {
                List<User> users = CONVERTER.fromJson(reader);
                if (users == null) {
                    LOGGER.warn(" Server returned null body for url {}", url);
                    return;
                }
                LOGGER.info("Loaded users: {}", users.size());
                LOGGER.info("Users Json: {}", CONVERTER.toJson(users));

            } else {
                throw new ResourceNotFoundException("Resource with url " + url + " not found!");
            }
        }
    }
}
