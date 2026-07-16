package util;

import model.Applicant;
import model.Company;
import model.User;

public class UserFactory {
    public static User createUser(String type, String username, String password, String email) {
        if ("APPLICANT".equalsIgnoreCase(type)) {
            return new Applicant(username, password, email);
        } else if ("COMPANY".equalsIgnoreCase(type)) {
            return new Company(username, password, email);
        }
        return null;
    }
}
