package com.seatradar;

import com.seatradar.model.Menu;
import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cafes")
public class Cafe {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_kafe", nullable = false, length = 100)
    private String namaKafe;

    @Column(name = "status_penuh", nullable = false)
    private boolean statusPenuh = false;

    @Column(name = "total_colokan_tersedia", nullable = false)
    private int totalColokanTersedia = 0;

    @Column(length = 255)
    private String lokasi;

    @Column(name = "jam_buka")
    private LocalTime jamBuka;

    @Column(name = "jam_tutup")
    private LocalTime jamTutup;

    @Column(name = "kecepatan_wifi", length = 50)
    private String kecepatanWifi;

    @Column(length = 100)
    private String suasana;

    @Column(name = "gambar_url", length = 255)
    private String gambarUrl;

    @Column(name = "whatsapp_url", length = 512)
    private String whatsappUrl;

    @OneToMany(mappedBy = "cafe", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Menu> menus = new ArrayList<>();

    @Transient
    private String dataCategories;

    @Transient
    private Integer minPrice;

    protected Cafe() {}

    public Cafe(String namaKafe, boolean statusPenuh, int totalColokanTersedia, String lokasi, LocalTime jamBuka, LocalTime jamTutup, String kecepatanWifi, String suasana) {
        this.namaKafe = namaKafe;
        this.statusPenuh = statusPenuh;
        this.totalColokanTersedia = totalColokanTersedia;
        this.lokasi = lokasi;
        this.jamBuka = jamBuka;
        this.jamTutup = jamTutup;
        this.kecepatanWifi = kecepatanWifi;
        this.suasana = suasana;
    }

    public Long getId() { return id; }
    public String getNamaKafe() { return namaKafe; }
    public boolean isStatusPenuh() { return statusPenuh; }
    public int getTotalColokanTersedia() { return totalColokanTersedia; }
    public String getLokasi() { return lokasi; }
    public LocalTime getJamBuka() { return jamBuka; }
    public LocalTime getJamTutup() { return jamTutup; }
    public String getKecepatanWifi() { return kecepatanWifi; }
    public String getSuasana() { return suasana; }

    public String getGambarUrl() { return gambarUrl; }
    public List<Menu> getMenus() { return menus; }
    public String getWhatsappUrl() { return whatsappUrl; }
    public String getDataCategories() { return dataCategories; }
    public Integer getMinPrice() { return minPrice; }

    public void setNamaKafe(String namaKafe) { this.namaKafe = namaKafe; }
    public void setStatusPenuh(boolean statusPenuh) { this.statusPenuh = statusPenuh; }
    public void setTotalColokanTersedia(int totalColokanTersedia) { this.totalColokanTersedia = totalColokanTersedia; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }
    public void setJamBuka(LocalTime jamBuka) { this.jamBuka = jamBuka; }
    public void setJamTutup(LocalTime jamTutup) { this.jamTutup = jamTutup; }
    public void setKecepatanWifi(String kecepatanWifi) { this.kecepatanWifi = kecepatanWifi; }
    public void setSuasana(String suasana) { this.suasana = suasana; }
    public void setGambarUrl(String gambarUrl) { this.gambarUrl = gambarUrl; }
    public void setMenus(List<Menu> menus) { this.menus = menus; }
    public void setWhatsappUrl(String whatsappUrl) { this.whatsappUrl = whatsappUrl; }
    public void setDataCategories(String dataCategories) { this.dataCategories = dataCategories; }
    public void setMinPrice(Integer minPrice) { this.minPrice = minPrice; }
}
