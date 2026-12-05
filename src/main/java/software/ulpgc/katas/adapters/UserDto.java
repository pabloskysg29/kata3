package software.ulpgc.katas.adapters;

import java.util.NavigableMap;

public class UserDto {
    public String gender;
    public Name name;
    public Dob dob;

    public static class Name {
        public String first;
        private String last;
    }

    public static class Dob {
        public Integer age;
    }
}
