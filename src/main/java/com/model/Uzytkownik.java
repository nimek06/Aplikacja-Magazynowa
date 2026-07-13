package com.model;

public class Uzytkownik {
    private int id;
    private String login;
    private String rola;

    public Uzytkownik(int id, String login, String rola) {
        this.id = id;
        this.login = login;
        this.rola = rola;
    }

    public int getId() { return id; }
    public String getLogin() { return login; }
    public String getRola() { return rola; }
}