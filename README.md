# RPG Turn-Based — Fear & Hunger Style
## Arsitektur MVC + DAO | Proyek Akhir PBO

---

## Struktur Folder

```
RPGMvc/
├── src/
│   └── rpggame/
│       ├── Main.java                        ← Entry point (Run File ini)
│       ├── model/
│       │   ├── Account.java                 ← Model akun pengguna
│       │   ├── Character.java               ← Abstract class karakter
│       │   ├── Player.java                  ← Inheritance + Polymorphism
│       │   ├── Enemy.java                   ← Inheritance + Overriding
│       │   └── Item.java                    ← Model item penyembuh
│       ├── dao/
│       │   ├── AccountDAO.java              ← Interface (Abstraction + ISP)
│       │   ├── AccountDAOImpl.java          ← Implementasi SQL (LSP)
│       │   └── DatabaseConnection.java      ← Singleton koneksi SQLite
│       ├── view/
│       │   └── GameGUI.java                 ← Seluruh UI Swing (SRP)
│       ├── controller/
│       │   └── GameController.java          ← Penengah MVC (SRP + DIP)
│       └── util/
│           └── SoundPlayer.java             ← Utility audio WAV
├── lib/
│   └── sqlite-jdbc-3.45.1.0.jar            ← *** WAJIB DIUNDUH ***
├── assets/
│   ├── player.png                           ← Sprite player (96×96 px)
│   ├── enemy.png                            ← Sprite enemy  (96×96 px)
│   ├── attack.gif                           ← Animasi efek serang
│   ├── special.gif                          ← Animasi efek spesial
│   ├── heal.gif                             ← Animasi efek heal
│   ├── hit.gif                              ← Animasi efek kena pukul
│   ├── attack.wav                           ← Suara serangan biasa
│   ├── special.wav                          ← Suara serangan spesial
│   ├── heal.wav                             ← Suara heal
│   ├── enemy_attack.wav                     ← Suara serangan musuh
│   └── victory.wav                          ← Suara kemenangan
└── schema.sql                               ← DDL referensi (opsional)
```

---

## Langkah Setup di Apache NetBeans

### 1. Download SQLite JDBC Driver (WAJIB)
Unduh file JAR dari salah satu link berikut:
- https://github.com/xerial/sqlite-jdbc/releases/latest
- Cari file: `sqlite-jdbc-x.x.x.jar`

Letakkan file JAR ke dalam folder `lib/` di root project.

### 2. Buat Project di NetBeans
1. **File → New Project → Java → Java Application → Next**
2. Beri nama project: `RPGMvc`
3. **Uncheck** "Create Main Class" → Finish

### 3. Import Source Files
1. Klik kanan **Source Packages** → **New → Java Package**
2. Buat 5 package:
   - `rpggame`
   - `rpggame.model`
   - `rpggame.dao`
   - `rpggame.view`
   - `rpggame.controller`
   - `rpggame.util`
3. Salin setiap file `.java` ke package yang sesuai

### 4. Tambahkan SQLite JAR ke Classpath
1. Klik kanan project → **Properties**
2. Pilih **Libraries → Compile → Add JAR/Folder**
3. Pilih file `sqlite-jdbc-x.x.x.jar` dari folder `lib/`
4. Klik OK

### 5. Buat Folder Assets
Buat folder `assets/` sejajar dengan folder `src/` di root project.
Taruh semua file gambar dan suara di dalamnya.

> **Catatan:** Jika tidak punya file aset, game tetap berjalan normal.
> Sprite akan tampil sebagai teks `[PLAYER]` / `[ENEMY]`.

### 6. Set Main Class & Run
1. Klik kanan project → **Properties → Run**
2. Main Class: `rpggame.Main`
3. Klik kanan `Main.java` → **Run File**

---

## Akun Demo Bawaan
| Username | Password |
|----------|----------|
| admin    | 1234     |
| hunter   | rpg2025  |

File database `rpggame.db` dibuat otomatis di root project saat aplikasi pertama kali dijalankan.

---

## Ringkasan Implementasi OOP

| Pilar OOP       | Implementasi                                                       |
|-----------------|--------------------------------------------------------------------|
| Encapsulation   | Semua atribut `private` di Account, Character, Player, Enemy, Item |
| Inheritance     | `Player extends Character`, `Enemy extends Character`              |
| Polymorphism    | Overriding: `attack()` di Player & Enemy; Overloading: `attack(target, boolean)` di Player |
| Abstraction     | `abstract class Character` + `interface AccountDAO`                |

## Ringkasan Implementasi SOLID

| Prinsip | Class/Interface                          | Penjelasan                                              |
|---------|------------------------------------------|---------------------------------------------------------|
| SRP     | GameGUI, GameController, SoundPlayer     | Setiap class punya satu tanggung jawab                  |
| OCP     | Character, Enemy                         | Tambah enemy baru tanpa ubah Character                  |
| LSP     | AccountDAOImpl implements AccountDAO     | Bisa menggantikan tipe AccountDAO di mana saja          |
| ISP     | AccountDAO                               | Interface hanya berisi method yang benar-benar dipakai  |
| DIP     | GameController ← AccountDAO (interface)  | Controller bergantung abstraksi, bukan implementasi     |
