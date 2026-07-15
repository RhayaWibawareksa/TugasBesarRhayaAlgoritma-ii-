package com.seatradar;

import com.seatradar.model.Menu;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Controller
public class MitraController {

    private final CafeRepository cafeRepository;
    private final MenuRepository menuRepository;
    private final UserRepository userRepository;

    public MitraController(CafeRepository cafeRepository, MenuRepository menuRepository, UserRepository userRepository) {
        this.cafeRepository = cafeRepository;
        this.menuRepository = menuRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/mitra/dashboard")
    public String mitraDashboard(Model model, Principal principal) {
        String username = principal != null ? principal.getName() : "Mitra";
        List<Cafe> cafes = new ArrayList<>();

        Long cafeId = getCafeIdForUser(principal);
        if (cafeId != null) {
            cafeRepository.findById(cafeId).ifPresent(cafes::add);
        }

        model.addAttribute("username", username);
        model.addAttribute("cafes", cafes);
        return "mitra-dashboard";
    }

    @GetMapping("/mitra/dashboard/{cafeId}")
    public String viewCafeMenu(@PathVariable Long cafeId, Model model, Principal principal) {
        Long authorizedCafeId = getCafeIdForUser(principal);
        if (authorizedCafeId == null || !authorizedCafeId.equals(cafeId)) {
            return "redirect:/mitra/dashboard";
        }

        Optional<Cafe> cafeOpt = cafeRepository.findById(cafeId);
        if (cafeOpt.isEmpty()) {
            return "redirect:/mitra/dashboard";
        }

        Cafe cafe = cafeOpt.get();
        List<Menu> menus = menuRepository.findByCafe_Id(cafeId);

        model.addAttribute("username", principal != null ? principal.getName() : "Mitra");
        model.addAttribute("cafes", List.of(cafe));
        model.addAttribute("cafe", cafe);
        model.addAttribute("menus", menus);
        return "mitra-dashboard";
    }

    @PostMapping("/mitra/menu/tambah")
    public String addMenu(
            @RequestParam Long cafeId,
            @RequestParam String namaMenu,
            @RequestParam int harga,
            @RequestParam String kategori,
            @RequestParam String deskripsi,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        Long authorizedCafeId = getCafeIdForUser(principal);
        if (authorizedCafeId == null || !authorizedCafeId.equals(cafeId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Akses ditolak. Hanya kafe Anda yang dapat dikelola.");
            return "redirect:/mitra/dashboard";
        }

        Optional<Cafe> cafeOpt = cafeRepository.findById(cafeId);
        if (cafeOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Kafe tidak ditemukan.");
            return "redirect:/mitra/dashboard";
        }

        Cafe cafe = cafeOpt.get();
        Menu menu = new Menu(namaMenu, harga, kategori, deskripsi, null, cafe);
        menuRepository.save(menu);

        redirectAttributes.addFlashAttribute("successMessage", "Menu berhasil ditambahkan.");
        return "redirect:/mitra/dashboard/" + cafeId;
    }

    @PostMapping("/mitra/menu/hapus")
    public String deleteMenu(@RequestParam Long menuId, @RequestParam Long cafeId, Principal principal, RedirectAttributes redirectAttributes) {
        Long authorizedCafeId = getCafeIdForUser(principal);
        if (authorizedCafeId == null || !authorizedCafeId.equals(cafeId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Akses ditolak. Hanya kafe Anda yang dapat dikelola.");
            return "redirect:/mitra/dashboard";
        }

        Optional<Menu> menuOpt = menuRepository.findById(menuId);
        if (menuOpt.isEmpty() || !menuOpt.get().getCafe().getId().equals(cafeId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Menu tidak ditemukan atau bukan bagian dari kafe Anda.");
            return "redirect:/mitra/dashboard/" + cafeId;
        }

        menuRepository.deleteById(menuId);
        redirectAttributes.addFlashAttribute("successMessage", "Menu berhasil dihapus.");
        return "redirect:/mitra/dashboard/" + cafeId;
    }

    @PostMapping("/mitra/cafe/update-colokan")
    public String updateColokan(
            @RequestParam Long cafeId,
            @RequestParam int totalColokanTersedia,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        Long authorizedCafeId = getCafeIdForUser(principal);
        if (authorizedCafeId == null || !authorizedCafeId.equals(cafeId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Akses ditolak. Hanya kafe Anda yang dapat dikelola.");
            return "redirect:/mitra/dashboard";
        }

        Optional<Cafe> cafeOpt = cafeRepository.findById(cafeId);
        if (cafeOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Kafe tidak ditemukan.");
            return "redirect:/mitra/dashboard";
        }

        Cafe cafe = cafeOpt.get();
        cafe.setTotalColokanTersedia(totalColokanTersedia);
        cafeRepository.save(cafe);

        redirectAttributes.addFlashAttribute("successMessage", "Informasi colokan berhasil diperbarui.");
        return "redirect:/mitra/dashboard/" + cafeId;
    }

    private Long getCafeIdForUser(Principal principal) {
        if (principal == null) {
            return null;
        }
        com.seatradar.User user = userRepository.findByUsername(principal.getName());
        return user != null ? user.getCafeId() : null;
    }
}
