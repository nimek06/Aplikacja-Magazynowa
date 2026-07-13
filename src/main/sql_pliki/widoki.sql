-- 1. WIDOK PRODUKTÓW
CREATE OR REPLACE VIEW v_produkty_full AS
SELECT
    p.id, 
    p.nazwa, 
    k.nazwa AS kategoria, 
    p.stan_magazynowy, 
    p.cena_netto
FROM produkty p 
LEFT JOIN kategorie k ON p.id_kategorii = k.id;

-- 2. WIDOK DOKUMENTÓW
CREATE OR REPLACE VIEW v_dokumenty_rejestr AS
SELECT 
    d.id, 
    d.numer_dokumentu, 
    d.typ, 
    d.data_utworzenia, 
    k.nazwa AS kontrahent, 
    u.login AS wystawil,
    f_wartosc_dokumentu(d.id) AS wartosc_calkowita
FROM dokumenty d
JOIN kontrahenci k ON d.id_kontrahenta = k.id
JOIN uzytkownicy u ON d.id_uzytkownika = u.id;

-- 3. WIDOK LOGÓW
CREATE OR REPLACE VIEW v_logi_czytelne AS
SELECT 
    l.data_zmiany, 
    COALESCE(p.nazwa, '-') AS produkt, 
    l.stara_ilosc, 
    l.nowa_ilosc, 
    l.komunikat
FROM logi_magazynowe l 
LEFT JOIN produkty p ON l.id_produktu = p.id;