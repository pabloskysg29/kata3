package software.ulpgc.katas.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import software.ulpgc.katas.domain.model.Gender;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.ports.UserReader;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class JsonRandomUserReader implements UserReader {

    private final String url;

    private final Gson gson = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create();

    public JsonRandomUserReader(String url) {
        this.url = url;
    }

    @Override
    public List<User> read() {
        try {
            return readFrom(URI.create(url));
        } catch (HttpTimeoutException e) {
            throw new IllegalStateException(
                    "Tiempo de espera agotado", e);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Error de conexión", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Petición interrumpida", e);
        } catch (JsonParseException e) {
            throw new IllegalStateException(
                    "Respuesta JSON inválida", e);
        }
    }

    private List<User> readFrom(URI uri)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();

        return readFrom(request);
    }

    private List<User> readFrom(HttpRequest request)
            throws IOException, InterruptedException {

        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build()) {

            return readFrom(client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()));
        }
    }

    private List<User> readFrom(HttpResponse<String> response) {

        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Error HTTP: " + response.statusCode());
        }

        return readFrom(response.body());
    }

    private List<User> readFrom(String json) {

        ResponseDto response = gson.fromJson(
                json, ResponseDto.class);

        if (response == null || response.results == null) {
            throw new JsonParseException("Missing results");
        }

        List<User> users = new ArrayList<>();

        for (UserDto dto : response.results) {
            users.add(readFrom(dto));
        }

        return users;
    }

    private User readFrom(UserDto dto) {

        if (dto == null || dto.name == null ||
                dto.name.first == null ||
                dto.name.last == null ||
                dto.dob == null ||
                dto.dob.age == null ||
                dto.dob.age < 0 ||
                dto.gender == null) {

            throw new JsonParseException("Invalid user");
        }

        try {
            return new User(
                    dto.name.first + " " + dto.name.last,
                    Gender.valueOf(dto.gender),
                    dto.dob.age
            );
        } catch (IllegalArgumentException e) {
            throw new JsonParseException("Invalid gender", e);
        }
    }
}