package com.seatradar.model;

import com.seatradar.Cafe;
import jakarta.persistence.*;

@Entity
@Table(name = "menus")
public class Menu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_menu", length = 150, nullable = false)
    private String namaMenu;

    @Column(name = "harga", nullable = false)
    private int harga;

    @Column(name = "kategori", length = 20)
    private String kategori;

    @Column(length = 255)
    private String deskripsi;

    @Column(name = "gambar_menu_url", length = 255)
    private String gambarMenuUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cafe_id")
    private Cafe cafe;

    protected Menu() {}

    public Menu(String namaMenu, int harga, String kategori, String deskripsi, String gambarMenuUrl, Cafe cafe) {
        this.namaMenu = namaMenu;
        this.harga = harga;
        this.kategori = kategori;
        this.deskripsi = deskripsi;
        this.gambarMenuUrl = gambarMenuUrl;
        this.cafe = cafe;
    }

    public Long getId() { return id; }
    public String getNamaMenu() { return namaMenu; }
    public int getHarga() { return harga; }
    public String getKategori() { return kategori; }
    public String getDeskripsi() { return deskripsi; }
    public String getGambarMenuUrl() { return gambarMenuUrl; }
    public Cafe getCafe() { return cafe; }

    public void setNamaMenu(String namaMenu) { this.namaMenu = namaMenu; }
    public void setHarga(int harga) { this.harga = harga; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    public void setGambarMenuUrl(String gambarMenuUrl) { this.gambarMenuUrl = gambarMenuUrl; }
    public void setCafe(Cafe cafe) { this.cafe = cafe; }
}
