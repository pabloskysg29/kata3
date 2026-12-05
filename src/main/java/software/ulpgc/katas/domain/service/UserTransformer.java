package software.ulpgc.katas.domain.service;

import software.ulpgc.katas.domain.model.User;
import software.ulpgc.katas.domain.model.UserSummary;

import java.util.ArrayList;
import java.util.List;

public class UserTransformer {

    public UserSummary transform(List<User> users) {

        List<String> names = new ArrayList<>();

        for (User user : users) {
            if (user.age() >= 18) {
                names.add(user.name());
            }
        }

        return new UserSummary(names, names.size());
    }
}
