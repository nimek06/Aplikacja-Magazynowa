package com.model;

import java.math.BigDecimal;

public class Produkt {
    private int id;
    private String nazwa;
    private String kategoria; 
    private int stanMagazynowy;
    private BigDecimal cena;

    public Produkt(int id, String nazwa, String kategoria, int stanMagazynowy, BigDecimal cena) {
        this.id = id;
        this.nazwa = nazwa;
        this.kategoria = kategoria;
        this.stanMagazynowy = stanMagazynowy;
        this.cena = cena;
    }

    
    public int getId() { return id; }
    public String getNazwa() { return nazwa; }
    public String getKategoria() { return kategoria; }
    public int getStanMagazynowy() { return stanMagazynowy; }
    public BigDecimal getCena() { return cena; }

    @Override
    public String toString() {
        return String.format("[%d] %s | Kat: %s | Ilość: %d | Cena: %.2f zł", 
                             id, nazwa, kategoria, stanMagazynowy, cena);
    }
}