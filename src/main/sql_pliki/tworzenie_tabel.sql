CREATE TABLE kategorie (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nazwa VARCHAR(100) NOT NULL
);

CREATE TABLE kontrahenci (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nazwa VARCHAR(200) NOT NULL,
    nip VARCHAR(20),
    adres VARCHAR(255)
);

CREATE TABLE uzytkownicy (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    haslo VARCHAR(255) NOT NULL, 
    rola VARCHAR(20) NOT NULL 
);


CREATE TABLE produkty (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nazwa VARCHAR(150) NOT NULL,
    ean VARCHAR(50), 
    stan_magazynowy INT DEFAULT 0, 
    cena_netto DECIMAL(10, 2), 
    id_kategorii INT,
    FOREIGN KEY (id_kategorii) REFERENCES kategorie(id)
);


CREATE TABLE dokumenty (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numer_dokumentu VARCHAR(50) NOT NULL, 
    typ VARCHAR(10) NOT NULL, 
    data_utworzenia DATETIME DEFAULT CURRENT_TIMESTAMP,
    id_kontrahenta INT,
    id_uzytkownika INT,
    FOREIGN KEY (id_kontrahenta) REFERENCES kontrahenci(id),
    FOREIGN KEY (id_uzytkownika) REFERENCES uzytkownicy(id)
);

CREATE TABLE pozycje_dokumentu (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_dokumentu INT NOT NULL,
    id_produktu INT NOT NULL,
    ilosc INT NOT NULL, 
    
    
    ilosc_pozostala INT DEFAULT 0, 
    cena_jednostkowa DECIMAL(10, 2),
     
    FOREIGN KEY (id_dokumentu) REFERENCES dokumenty(id),
    FOREIGN KEY (id_produktu) REFERENCES produkty(id)
);

CREATE TABLE IF NOT EXISTS logi_magazynowe (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_produktu INT,
    stara_ilosc INT,
    nowa_ilosc INT,
    data_zmiany DATETIME DEFAULT CURRENT_TIMESTAMP,
    komunikat VARCHAR(255)
);

INSERT INTO uzytkownicy (login, haslo, rola) VALUES 
('admin', '$2a$12$GpQ2c3Z.g9dkh1gMh/EpdeuS37H1ZAD.Xt9dsKGy/mIdyWVTyCmzG', 'ADMIN');