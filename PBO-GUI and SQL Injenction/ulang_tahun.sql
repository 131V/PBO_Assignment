CREATE DATABASE IF NOT EXISTS ulang_tahun_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ulang_tahun_db;

CREATE TABLE IF NOT EXISTS ulang_tahun (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  ucapan VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO ulang_tahun (nama, ucapan) VALUES
  ('Bayu', 'Selamat ulang tahun, Bayu. Semoga bahagia terus menyertaimu.'),
  ('Nina', 'Selamat ulang tahun, Nina. Semoga kamu bisa bahagia sama pasanganmu.'),
  ('Davi', 'Selamat ulang tahun, Davi. Semoga semua urusanmu dipermudah.');