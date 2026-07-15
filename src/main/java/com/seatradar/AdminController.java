package com.seatradar;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final CafeRepository cafeRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserRepository userRepository, CafeRepository cafeRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.cafeRepository = cafeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model, Principal principal) {
        String username = principal != null ? principal.getName() : "Super Admin";
        List<User> mitraUsers = userRepository.findByRole("MITRA");
        List<Cafe> cafes = cafeRepository.findAll();
        long totalCafeCount = cafes.size();
        long activeCafeCount = cafes.stream().filter(cafe -> !cafe.isStatusPenuh()).count();
        int totalPlugsAvailable = cafes.stream()
                .mapToInt(cafe -> cafe != null ? cafe.getTotalColokanTersedia() : 0)
                .sum();
        double averagePlugs = totalCafeCount > 0 ? ((double) totalPlugsAvailable / totalCafeCount) : 0;
        List<Cafe> topCafes = cafes.stream()
                .filter(cafe -> cafe != null)
                .sorted((a, b) -> Integer.compare(b.getTotalColokanTersedia(), a.getTotalColokanTersedia()))
                .limit(3)
                .toList();

        model.addAttribute("username", username);
        model.addAttribute("totalMitra", mitraUsers.size());
        model.addAttribute("totalCafeCount", totalCafeCount);
        model.addAttribute("activeCafeCount", activeCafeCount);
        model.addAttribute("totalPlugsAvailable", totalPlugsAvailable);
        model.addAttribute("averagePlugs", String.format("%.1f", averagePlugs));
        model.addAttribute("topCafes", topCafes);
        model.addAttribute("lastLogin", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm")));
        return "admin-dashboard";
    }

    @GetMapping("/admin/mitra")
    public String manageMitra(Model model) {
        List<Cafe> cafes = cafeRepository.findAll();
        List<User> mitraUsers = userRepository.findByRole("MITRA");

        Map<Long, String> cafeNames = new HashMap<>();
        for (Cafe cafe : cafes) {
            cafeNames.put(cafe.getId(), cafe.getNamaKafe());
        }

        model.addAttribute("cafes", cafes);
        model.addAttribute("mitraUsers", mitraUsers);
        model.addAttribute("cafeNames", cafeNames);
        return "admin-mitra";
    }

    @PostMapping("/admin/mitra/tambah")
    public String addMitra(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam(value = "cafe_id", required = false) Long cafeId,
            RedirectAttributes redirectAttributes
    ) {
        if (userRepository.findByUsername(username) != null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Username sudah terdaftar. Gunakan username lain.");
            return "redirect:/admin/mitra";
        }
        if (cafeId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pilih kafe terlebih dahulu sebelum menambahkan mitra.");
            return "redirect:/admin/mitra";
        }

        User newUser = new User(username, passwordEncoder.encode(password), "MITRA");
        newUser.setCafeId(cafeId);
        userRepository.save(newUser);
        redirectAttributes.addFlashAttribute("successMessage", "Akun mitra berhasil ditambahkan.");
        return "redirect:/admin/mitra";
    }

    @PostMapping("/admin/mitra/hapus/{id}")
    public String deleteMitra(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Akun mitra berhasil dihapus.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Akun mitra tidak ditemukan.");
        }
        return "redirect:/admin/mitra";
    }

    @GetMapping("/admin/mitra/hapus/{id}")
    public String deleteMitraGet(@PathVariable("id") long id, RedirectAttributes redirectAttributes) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Akun mitra berhasil dihapus.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Akun mitra tidak ditemukan.");
        }
        return "redirect:/admin/mitra";
    }

    @PostMapping("/admin/mitra/update-password/{id}")
    public String updateMitraPassword(@PathVariable("id") long id,
                                      @RequestParam("newPassword") String newPassword,
                                      RedirectAttributes redirectAttributes) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Akun mitra tidak ditemukan.");
            return "redirect:/admin/mitra";
        }
        if (newPassword == null || newPassword.trim().length() < 6) {
            redirectAttributes.addFlashAttribute("errorMessage", "Password baru harus minimal 6 karakter.");
            return "redirect:/admin/mitra";
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Password berhasil diperbarui untuk " + user.getUsername() + ".");
        return "redirect:/admin/mitra";
    }
}
