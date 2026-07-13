DELIMITER //

-- 1. FUNKCJA: Oblicza całkowitą wartość magazynu (FIFO z PZ)
DROP FUNCTION IF EXISTS f_oblicz_wartosc_magazynu;
CREATE FUNCTION f_oblicz_wartosc_magazynu() 
RETURNS DECIMAL(10,2)
DETERMINISTIC
BEGIN
    DECLARE wartosc DECIMAL(10,2);
    SELECT SUM(pd.ilosc_pozostala * pd.cena_jednostkowa) INTO wartosc
    FROM pozycje_dokumentu pd 
    JOIN dokumenty d ON pd.id_dokumentu = d.id 
    WHERE d.typ = 'PZ' AND pd.ilosc_pozostala > 0;
    RETURN COALESCE(wartosc, 0);
END;
//

-- 2. FUNKCJA: Oblicza wartość konkretnego dokumentu
DROP FUNCTION IF EXISTS f_wartosc_dokumentu;
CREATE FUNCTION f_wartosc_dokumentu(p_id_dok INT) 
RETURNS DECIMAL(10,2)
DETERMINISTIC
BEGIN
    DECLARE v_suma DECIMAL(10,2);
    SELECT SUM(ilosc * cena_jednostkowa) INTO v_suma
    FROM pozycje_dokumentu
    WHERE id_dokumentu = p_id_dok;
    RETURN COALESCE(v_suma, 0);
END;
//

-- 3. PROCEDURA: Dodawanie produktu 
DROP PROCEDURE IF EXISTS p_dodaj_nowy_produkt;
CREATE PROCEDURE p_dodaj_nowy_produkt(
    IN p_nazwa VARCHAR(100), 
    IN p_kategoria VARCHAR(50), 
    IN p_cena DECIMAL(10,2)
)
BEGIN
    DECLARE v_id_kat INT;

    
    SELECT id INTO v_id_kat FROM kategorie WHERE nazwa = p_kategoria LIMIT 1;

    IF v_id_kat IS NULL THEN
        INSERT INTO kategorie(nazwa) VALUES (p_kategoria);
        SET v_id_kat = LAST_INSERT_ID();
    END IF;

    INSERT INTO produkty (nazwa, id_kategorii, cena_netto, stan_magazynowy) 
    VALUES (p_nazwa, v_id_kat, p_cena, 0);
END;
//

-- 4. PROCEDURA: Edycja produktu (Też obsługuje kategorię)
DROP PROCEDURE IF EXISTS p_edytuj_produkt;
CREATE PROCEDURE p_edytuj_produkt(
    IN p_id INT,
    IN p_nazwa VARCHAR(100),
    IN p_kategoria VARCHAR(50),
    IN p_cena DECIMAL(10,2)
)
BEGIN
    DECLARE v_id_kat INT;
    SELECT id INTO v_id_kat FROM kategorie WHERE nazwa = p_kategoria LIMIT 1;

    IF v_id_kat IS NULL THEN
        INSERT INTO kategorie(nazwa) VALUES (p_kategoria);
        SET v_id_kat = LAST_INSERT_ID();
    END IF;

    UPDATE produkty 
    SET nazwa = p_nazwa, id_kategorii = v_id_kat, cena_netto = p_cena
    WHERE id = p_id;
END;
//

-- 5. PROCEDURA: Archiwizacja logów 
DROP PROCEDURE IF EXISTS p_archiwizuj_logi;
CREATE PROCEDURE p_archiwizuj_logi(IN p_dni INT)
BEGIN
    DELETE FROM logi_magazynowe 
    WHERE data_zmiany < DATE_SUB(NOW(), INTERVAL p_dni DAY);
END;
//

DELIMITER ;