-- Create cafes table
CREATE TABLE IF NOT EXISTS cafes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama_kafe VARCHAR(100) NOT NULL,
    status_penuh BOOLEAN DEFAULT FALSE,
    total_colokan_tersedia INT DEFAULT 0,
    lokasi VARCHAR(255),
    jam_buka TIME,
    jam_tutup TIME,
    kecepatan_wifi VARCHAR(50),
    suasana VARCHAR(100)
);

-- Insert 10 cafes (Bandung)
INSERT INTO cafes (nama_kafe, status_penuh, total_colokan_tersedia, lokasi, jam_buka, jam_tutup, kecepatan_wifi, suasana) VALUES
('Jurnal Risa Coffee Dago', false, 15, 'Jl. Ir. H. Juanda No. 22, Dago', '08:00:00', '22:00:00', '45 Mbps', 'Estetik, Sejuk, Semi-Formal'),
('Blue Doors Saparua', false, 8, 'Jl. Ambon No. 7, Citarum', '07:00:00', '21:00:00', '50 Mbps', 'Vintage-Industrial, Sangat Tenang'),
('Kyomi Space', false, 6, 'Jl. Dago Pakar Barat No. 14', '09:00:00', '22:00:00', '25 Mbps', 'Tradisional Jepang, Sunyi, Adem'),
('Wiki Koffie Braga', false, 12, 'Jl. Braga No. 90', '09:00:00', '23:00:00', '40 Mbps', 'Kolonial Tua, Santai, Ramah Kantong'),
('Umar Kopi', false, 5, 'Jl. Trunojoyo No. 4', '08:00:00', '22:00:00', '30 Mbps', 'Rumah Klasik, Homey, Nyaman'),
('Marka Coffee & Kitchen', false, 10, 'Jl. Talaga Bodas No. 32', '07:00:00', '21:00:00', '75 Mbps', 'Modern Minimalis, Meja Besar'),
('KuroKoffee', false, 9, 'Jl. Ciumbuleuit No. 130', '08:00:00', '21:00:00', '50 Mbps', 'Jepang Minimalis, Banyak Colokan'),
('Nimna Book Cafe', false, 14, 'Jl. Sukahaji No. 126', '09:00:00', '21:00:00', '30 Mbps', 'Kafe Perpustakaan, Sangat Sunyi'),
('Moist Coffee', false, 7, 'Jl. Banda No. 24', '08:00:00', '22:00:00', '40 Mbps', 'Pop-Modern, Semi-Casual, Luas'),
('Teduh Coffee', false, 4, 'Jl. Soekarno-Hatta', '08:00:00', '21:00:00', '25 Mbps', 'Hutan Pinus, Asri, Outdoor Nyaman'),
('Bali Coffee House', false, 11, 'Jl. Pantai Kuta No. 33, Bali', '08:00:00', '22:00:00', '60 Mbps', 'Pantai, Santai, Foto-worthy');

-- Create menu table and sample menu data for cafes
CREATE TABLE IF NOT EXISTS menus (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama_menu VARCHAR(150) NOT NULL,
    harga INT NOT NULL,
    kategori VARCHAR(20),
    deskripsi VARCHAR(255),
    gambar_menu_url VARCHAR(255),
    cafe_id BIGINT,
    CONSTRAINT fk_menus_cafes FOREIGN KEY (cafe_id) REFERENCES cafes(id)
);

INSERT INTO menus (nama_menu, harga, kategori, deskripsi, gambar_menu_url, cafe_id) VALUES
('Kopi Tubruk Spesial', 22000, 'DRINK', 'Kopi tradisional dengan aroma khas gula aren.', NULL, 1),
('Roti Bakar Cokelat', 28000, 'FOOD', 'Roti bakar renyah dengan lelehan cokelat premium.', NULL, 1),
('Americano', 25000, 'DRINK', 'Kopi hitam dengan rasa kuat dan tekstur halus.', NULL, 2),
('Croissant Keju', 30000, 'FOOD', 'Croissant mentega dengan isi keju leleh.', NULL, 2),
('Matcha Latte', 32000, 'DRINK', 'Minuman matcha lembut dengan susu segar.', NULL, 3),
('Onigiri Ayam', 26000, 'FOOD', 'Onigiri isi ayam pedas dengan rumput laut.', NULL, 3),
('Es Kopi Susu', 28000, 'DRINK', 'Kopi susu dingin dengan sensasi krim lembut.', NULL, 4),
('Pisang Bakar Cokelat', 24000, 'FOOD', 'Pisang bakar manis dengan sirup cokelat.', NULL, 4),
('Latte Hazelnut', 34000, 'DRINK', 'Latte lembut dengan aroma hazelnut.', NULL, 5),
('Nasi Goreng Kampung', 38000, 'FOOD', 'Nasi goreng khas rumah dengan telur mata sapi.', NULL, 5),
('Caramel Macchiato', 33000, 'DRINK', 'Espresso dengan lapisan caramel di atasnya.', NULL, 6),
('Sandwich Tuna', 36000, 'FOOD', 'Sandwich roti gandum dengan tuna gurih.', NULL, 6),
('Kopi Susu Gula Aren', 30000, 'DRINK', 'Kopi susu manis dengan gula aren tradisional.', NULL, 7),
('Kue Mochi', 22000, 'FOOD', 'Mochi lembut isi kacang merah.', NULL, 7),
('Teh Tarik', 26000, 'DRINK', 'Teh tarik hangat dengan busa susu lembut.', NULL, 8),
('Pancake Blueberry', 35000, 'FOOD', 'Pancake empuk dengan sirup blueberry.', NULL, 8),
('Affogato', 38000, 'DRINK', 'Espresso panas di atas es krim vanilla.', NULL, 9),
('Mie Goreng Pedas', 34000, 'FOOD', 'Mie goreng pedas dengan tambahan sayuran.', NULL, 9),
('Es Kopi Kelapa', 35000, 'DRINK', 'Kopi dingin dengan santan kelapa segar.', NULL, 10),
('Bakmi Ayam', 32000, 'FOOD', 'Bakmi ayam hangat dengan kuah kaldu ringan.', NULL, 10),
('Es Kopi Kelapa Bali', 32000, 'DRINK', 'Minuman kopi kelapa khas Bali yang segar.', NULL, 11),
('Paket Nasi Campur Bali', 42000, 'FOOD', 'Nasi campur Bali lengkap dengan sate lilit dan sambal matah.', NULL, 11),
('Teh Jahe Bali', 24000, 'DRINK', 'Teh jahe hangat dengan aroma rempah nusantara.', NULL, 11);
