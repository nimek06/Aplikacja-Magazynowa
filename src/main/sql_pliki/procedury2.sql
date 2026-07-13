DELIMITER //

-- 1. Procedura: Dodaj Użytkownika
DROP PROCEDURE IF EXISTS p_dodaj_uzytkownika;
CREATE PROCEDURE p_dodaj_uzytkownika(
    IN p_login VARCHAR(50),
    IN p_haslo VARCHAR(255),
    IN p_rola VARCHAR(20)
)
BEGIN
    INSERT INTO uzytkownicy (login, haslo, rola) 
    VALUES (p_login, p_haslo, p_rola);
END;
//

-- 2. Procedura: Usuń Użytkownika
DROP PROCEDURE IF EXISTS p_usun_uzytkownika;
CREATE PROCEDURE p_usun_uzytkownika(IN p_id INT)
BEGIN
    DELETE FROM uzytkownicy WHERE id = p_id;
END;
//

-- 3. Procedura: Dodaj Kontrahenta
DROP PROCEDURE IF EXISTS p_dodaj_kontrahenta;
CREATE PROCEDURE p_dodaj_kontrahenta(
    IN p_nazwa VARCHAR(100),
    IN p_nip VARCHAR(20),
    IN p_adres VARCHAR(200)
)
BEGIN
    INSERT INTO kontrahenci (nazwa, nip, adres) 
    VALUES (p_nazwa, p_nip, p_adres);
END;
//

-- 4. Procedura: Usuń Kontrahenta
DROP PROCEDURE IF EXISTS p_usun_kontrahenta;
CREATE PROCEDURE p_usun_kontrahenta(IN p_id INT)
BEGIN
    DELETE FROM kontrahenci WHERE id = p_id;
END;
//

DELIMITER ;