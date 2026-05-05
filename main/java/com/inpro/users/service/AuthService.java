package com.inpro.users.service;

public interface AuthService {

    boolean authenticate(String login, String password);
}
