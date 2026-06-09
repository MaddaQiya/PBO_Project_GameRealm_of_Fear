-- ================================================================
--  schema.sql  —  RPG Turn-Based | Fear & Hunger Style
--  Database: SQLite (file: rpggame.db, dibuat otomatis oleh app)
--
--  Cara pakai:
--  1. Letakkan file ini di root folder project (sejajar src/)
--  2. SQLite JDBC akan membuat file rpggame.db secara otomatis
--     saat aplikasi pertama kali dijalankan.
--  3. Tabel di bawah dibuat oleh DatabaseConnection.java,
--     tapi bisa juga dijalankan manual via DB Browser for SQLite.
-- ================================================================

-- Hapus tabel lama jika ada (untuk reset)
DROP TABLE IF EXISTS accounts;

-- Tabel akun pengguna
CREATE TABLE IF NOT EXISTS accounts (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,  -- PK otomatis
    username   TEXT    NOT NULL UNIQUE,             -- Username unik
    password   TEXT    NOT NULL,                    -- Password (plain/hashed)
    high_score INTEGER NOT NULL DEFAULT 0,          -- Skor tertinggi pemain
    created_at TEXT    NOT NULL DEFAULT (datetime('now')) -- Waktu daftar
);

-- Akun demo bawaan (password: 1234 dan rpg2025)
INSERT OR IGNORE INTO accounts (username, password, high_score)
VALUES
    ('admin',  '1234',    0),
    ('hunter', 'rpg2025', 0);
