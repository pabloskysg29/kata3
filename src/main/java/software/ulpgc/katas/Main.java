package software.ulpgc.katas;

import software.ulpgc.katas.adapters.FileUserWriter;
import software.ulpgc.katas.adapters.JsonRandomUserReader;
import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.domain.model.UserSummary;
import software.ulpgc.katas.domain.service.UserTransformer;
import software.ulpgc.katas.ports.UserReader;
import software.ulpgc.katas.ports.UserWriter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        String url = args.length > 0
                ? args[0]
                : "https://randomuser.me/api/?results=20&nat=us,gb";

        String output = args.length > 1
                ? args[1]
                : "users.json";

        try {
            UserReader reader = new JsonRandomUserReader(url);
            List<User> users = reader.read();

            UserTransformer transformer = new UserTransformer();
            UserSummary summary = transformer.transform(users);

            UserWriter writer = new FileUserWriter(Path.of(output));
            writer.write(summary);

            System.out.println("Users received: " + users.size());
            System.out.println("Users selected: " + summary.total());
            System.out.println("JSON saved in: " + output);

        } catch (IllegalStateException | IllegalArgumentException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error al escribir el fichero");
            System.exit(1);
        }
    }
}
