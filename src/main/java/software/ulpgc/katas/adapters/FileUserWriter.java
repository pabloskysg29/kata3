package software.ulpgc.katas.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.katas.domain.model.UserSummary;
import software.ulpgc.katas.ports.UserWriter;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileUserWriter implements UserWriter {

    private final Path path;

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public FileUserWriter(Path path) {
        this.path = path;
    }

    @Override
    public void write(UserSummary summary)
        throws IOException {

        try (Writer writer = Files.newBufferedWriter(
                path, StandardCharsets.UTF_8)){

            gson.toJson(summary, writer);
        }
    }

}
