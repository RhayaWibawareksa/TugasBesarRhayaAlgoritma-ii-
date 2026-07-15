package com.seatradar;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import java.util.ArrayList;
import java.util.Collections;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Optional;

@Controller
public class CafeController {

    private final CafeRepository cafeRepository;

    public CafeController(CafeRepository cafeRepository) {
        this.cafeRepository = cafeRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        try {
            List<Cafe> cafes = cafeRepository.findAll();
            model.addAttribute("dashboardTitle", "SeatRadar Dashboard");
            model.addAttribute("role", "guest");
            model.addAttribute("cafes", cafes);
        } catch (Exception ex) {
            model.addAttribute("dashboardTitle", "SeatRadar Dashboard");
            model.addAttribute("role", "guest");
            model.addAttribute("cafes", Collections.emptyList());
            model.addAttribute("errorMessage", "Database unavailable: " + ex.getMessage());
        }
        return "dashboard";
    }

    @GetMapping("/")
    public String landing(Model model) {
        try {
            List<Cafe> cafes = cafeRepository.findAll();
            // compute transient metadata for each cafe: dataCategories and minPrice
            for (Cafe cafe : cafes) {
                if (cafe.getMenus() != null) {
                    cafe.getMenus().size(); // initialize
                    java.util.Set<String> cats = new java.util.HashSet<>();
                    Integer min = null;
                    for (var m : cafe.getMenus()) {
                        if (m.getKategori() != null) cats.add(m.getKategori());
                        if (m.getHarga() > 0) {
                            if (min == null || m.getHarga() < min) min = m.getHarga();
                        }
                    }
                    cafe.setDataCategories(String.join(",", cats));
                    cafe.setMinPrice(min == null ? 0 : min);
                } else {
                    cafe.setDataCategories("");
                    cafe.setMinPrice(0);
                }
            }
            model.addAttribute("cafes", cafes);
        } catch (Exception ex) {
            model.addAttribute("cafes", Collections.emptyList());
            model.addAttribute("errorMessage", "Database unavailable: " + ex.getMessage());
        }
        return "index";
    }

    @GetMapping("/cafe/{id}")
    public String cafeDetail(@PathVariable("id") long id, Model model) {
        try {
            Optional<Cafe> cafeOpt = cafeRepository.findById(id);
            if (cafeOpt.isPresent()) {
                Cafe cafe = cafeOpt.get();
                // Ensure menus are initialized (Open-in-view is enabled by default)
                if (cafe.getMenus() != null) { cafe.getMenus().size(); }

                List<com.seatradar.model.Menu> foodMenus = new ArrayList<>();
                List<com.seatradar.model.Menu> drinkMenus = new ArrayList<>();
                if (cafe.getMenus() != null) {
                    for (com.seatradar.model.Menu menu : cafe.getMenus()) {
                        if (menu.getKategori() != null && menu.getKategori().equalsIgnoreCase("FOOD")) {
                            foodMenus.add(menu);
                        } else if (menu.getKategori() != null && menu.getKategori().equalsIgnoreCase("DRINK")) {
                            drinkMenus.add(menu);
                        }
                    }
                }

                // If whatsappUrl not set in DB, populate from known mapping per cafe id
                if (cafe.getWhatsappUrl() == null || cafe.getWhatsappUrl().isBlank()) {
                    String wa = switch (cafe.getId().intValue()) {
                        case 1 -> "https://wa.me/6281234567891?text=Halo%20Jurnal%20Risa%20Coffee%20Dago%2C%20saya%20melihat%20informasi%20dari%20SeatRadar%20bahwa%20kursi%20masih%20tersedia.%20Saya%20ingin%20bertanya%20apakah%20area%20semi-formal%20masih%20kosong%3F";
                        case 2 -> "https://wa.me/6281234567892?text=Halo%20Blue%20Doors%20Saparua%2C%20saya%20mengetahui%20info%20ketersediaan%20colokan%20dari%20SeatRadar.%20Apakah%20saat%20ini%20suasana%20kafe%20kondusif%20untuk%20fokus%20kerja%3F";
                        case 3 -> "https://wa.me/6281234567893?text=Halo%20Kyomi%20Space%2C%20saya%20mengecek%20SeatRadar%20dan%20tertarik%20nugas%20di%20sana%20siang%20ini.%20Apakah%20area%20indoor%20tradisional%20Jepang-nya%20masih%20tersedia%20kursi%20kosong%3F";
                        case 4 -> "https://wa.me/6281234567894?text=Halo%20Wiki%20Koffie%20Braga%2C%20saya%20mahasiswa%20pengguna%20SeatRadar.%20Mau%20tanya%20apakah%20kafe%20masih%20buka%20dan%20ada%20space%20kosong%20untuk%20nugas%20kelompok%20malam%20ini%3F";
                        case 5 -> "https://wa.me/6281234567895?text=Halo%20Umar%20Kopi%2C%20saya%20melihat%20info%20kursi%20kosong%20di%20SeatRadar.%20Apakah%20saya%20bisa%20datang%20sekarang%20bersama%202%20orang%20teman%20untuk%20kerja%20komunal%3F";
                        case 6 -> "https://wa.me/6281234567896?text=Halo%20Marka%20Coffee%2C%20saya%20remote%20worker%20pengguna%20SeatRadar.%20Apakah%20meja%20komunal%20besar%20yang%20dekat%20stopkontak%20masih%20ada%20yang%20kosong%3F";
                        case 7 -> "https://wa.me/6281234567897?text=Halo%20KuroKoffee%2C%20saya%20melihat%20info%20dari%20SeatRadar%20mengenai%20ketersediaan%20colokan.%20Apakah%20area%20indoor%20ber-AC%20masih%20banyak%20tempat%20duduk%3F";
                        case 8 -> "https://wa.me/6281234567898?text=Halo%20Nimna%20Book%20Cafe%2C%20saya%20ingin%20menyusun%20skripsi%20dan%20melihat%20info%20kafe%20di%20SeatRadar.%20Apakah%20siang%20ini%20suasana%20perpustakaan%20mini%20cukup%20sunyi%3F";
                        case 9 -> "https://wa.me/6281234567899?text=Halo%20Moist%20Coffee%2C%20saya%20melihat%20ketersediaan%20tempat%20di%20SeatRadar.%20Apakah%20saya%20bisa%20reservasi%20tempat%20atau%20langsung%20datang%20untuk%20nugas%20kelompok%3F";
                        case 10 -> "https://wa.me/6281234567900?text=Halo%20Teduh%20Coffee%2C%20saya%20melihat%20info%20keterisian%20tempat%20di%20SeatRadar.%20Apakah%20area%20terbuka%20di%20bawah%20pohon%20pinus%20masih%20menyediakan%20kursi%20kosong%3F";
                        case 11 -> "https://wa.me/6281234567901?text=Halo%20Bali%20Coffee%20House%2C%20saya%20melihat%20informasi%20SeatRadar%20dan%20ingin%20bertanya%20apakah%20area%20pantai%20dan%20stopkontak%20masih%20tersedia%20untuk%20kerja%20remote%20siang%20ini%3F";
                        default -> "https://wa.me/628123456789?text=Halo%20saya%20ingin%20bertanya";
                    };
                    cafe.setWhatsappUrl(wa);
                }
                model.addAttribute("cafe", cafe);
                model.addAttribute("foodMenus", foodMenus);
                model.addAttribute("drinkMenus", drinkMenus);
            } else {
                model.addAttribute("errorMessage", "Kafe tidak ditemukan");
            }
        } catch (Exception ex) {
            model.addAttribute("errorMessage", "Database unavailable: " + ex.getMessage());
        }
        return "detail";
    }
}