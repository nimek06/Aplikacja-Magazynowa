package com.model;

import java.math.BigDecimal;

public class KoszykPozycja {
    private Produkt produkt;
    private int ilosc;
    private BigDecimal cena;  
    public KoszykPozycja(Produkt produkt, int ilosc, double cenaDouble) {
        this.produkt = produkt;
        this.ilosc = ilosc;
        this.cena = BigDecimal.valueOf(cenaDouble);
    }

    public Produkt getProdukt() { return produkt; }
    public int getIlosc() { return ilosc; }
    public BigDecimal getCena() { return cena; }
    
    public double getWartosc() {
        return cena.doubleValue() * ilosc;
    }

    @Override
    public String toString() {
        return produkt.getNazwa() + " (x" + ilosc + ")";
    }
}