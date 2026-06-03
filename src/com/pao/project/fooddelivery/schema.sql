DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS plata;
DROP TABLE IF EXISTS linie_comanda;
DROP TABLE IF EXISTS comanda;
DROP TABLE IF EXISTS meniu;
DROP TABLE IF EXISTS produs;
DROP TABLE IF EXISTS restaurant;
DROP TABLE IF EXISTS sofer;
DROP TABLE IF EXISTS client;

CREATE TABLE client (
    id      INTEGER PRIMARY KEY,
    nume    TEXT NOT NULL,
    prenume TEXT NOT NULL,
    email   TEXT,
    telefon TEXT,
    oras    TEXT,
    strada  TEXT,
    numar   INTEGER
);

CREATE TABLE sofer (
    id           INTEGER PRIMARY KEY,
    nume         TEXT NOT NULL,
    prenume      TEXT NOT NULL,
    telefon      TEXT,
    numar_masina TEXT,
    rating       REAL,
    disponibil   INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE restaurant (
    id     INTEGER PRIMARY KEY,
    nume   TEXT NOT NULL,
    oras   TEXT,
    strada TEXT,
    numar  INTEGER,
    rating REAL
);

CREATE TABLE produs (
    id        INTEGER PRIMARY KEY,
    nume      TEXT NOT NULL,
    categorie TEXT,
    pret      REAL NOT NULL
);

CREATE TABLE meniu (
    restaurant_id INTEGER NOT NULL,
    produs_id     INTEGER NOT NULL,
    PRIMARY KEY (restaurant_id, produs_id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id),
    FOREIGN KEY (produs_id)     REFERENCES produs(id)
);

CREATE TABLE comanda (
    id            INTEGER PRIMARY KEY,
    client_id     INTEGER NOT NULL,
    restaurant_id INTEGER NOT NULL,
    sofer_id      INTEGER,
    status        TEXT NOT NULL DEFAULT 'PLASATA',
    FOREIGN KEY (client_id)     REFERENCES client(id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id),
    FOREIGN KEY (sofer_id)      REFERENCES sofer(id)
);

CREATE TABLE linie_comanda (
    id         INTEGER PRIMARY KEY,
    comanda_id INTEGER NOT NULL,
    produs_id  INTEGER NOT NULL,
    cantitate  INTEGER NOT NULL,
    FOREIGN KEY (comanda_id) REFERENCES comanda(id),
    FOREIGN KEY (produs_id)  REFERENCES produs(id)
);

CREATE TABLE plata (
    id         INTEGER PRIMARY KEY,
    comanda_id INTEGER NOT NULL,
    suma       REAL NOT NULL,
    metoda     TEXT,
    confirmata INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (comanda_id) REFERENCES comanda(id)
);

CREATE TABLE review (
    id            INTEGER PRIMARY KEY,
    client_id     INTEGER NOT NULL,
    restaurant_id INTEGER NOT NULL,
    nota          INTEGER NOT NULL,
    comentariu    TEXT,
    FOREIGN KEY (client_id)     REFERENCES client(id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurant(id)
);
