package com.inpro.users.service.v1;

public interface AuthService {

    boolean authenticate(String login, String password);
}
