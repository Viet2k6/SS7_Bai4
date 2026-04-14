package org.example.ss7_bai4.controller;

import org.example.ss7_bai4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/merchant/food")
public class FoodController {
    private static final List<Food> foods = new ArrayList<>();
    private static int counter = 1;
    private static final String UPLOAD_PATH = "C:\\Users\\ADMIN\\Downloads\\SS7_Bai4\\src\\main\\webapp\\images\\";

    @GetMapping("/add")
    public String showForm() {
        return "add-food";
    }

    @PostMapping("/add")
    public String addFood(@RequestParam("name") String name,
                          @RequestParam("category") String category,
                          @RequestParam("price") double price,
                          @RequestParam("image") MultipartFile file,
                          RedirectAttributes redirectAttributes) throws IOException {


        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Phải đính kèm ảnh!");
            return "redirect:/merchant/food/add";
        }


        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null ||
                !(originalFilename.toLowerCase().endsWith(".jpg") ||
                        originalFilename.toLowerCase().endsWith(".jpeg") ||
                        originalFilename.toLowerCase().endsWith(".png"))) {
            redirectAttributes.addFlashAttribute("error", "Sai định dạng file (Chỉ nhận .jpg, .jpeg, .png)!");
            return "redirect:/merchant/food/add";
        }


        if (price < 0) {
            redirectAttributes.addFlashAttribute("error", "Giá tiền phải >= 0!");
            return "redirect:/merchant/food/add";
        }

        File uploadDir = new File(UPLOAD_PATH);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String fileName = System.currentTimeMillis() + "_" + originalFilename;
        String physicalPath = UPLOAD_PATH + fileName;
        File dest = new File(physicalPath);
        file.transferTo(dest);

        Food food = new Food(counter++, name, category, price, fileName, physicalPath);
        foods.add(food);

        System.out.println("Vừa thêm món ăn mới: " + food);
        System.out.println("Tổng số món hiện tại: " + foods.size());

        redirectAttributes.addFlashAttribute("message", "Thêm món thành công!");
        return "redirect:/merchant/food/detail?id=" + food.getId();
    }

    @GetMapping("/detail")
    public String showDetail(@RequestParam("id") int id, Model model) {
        Food food = foods.stream()
                .filter(f -> f.getId() == id)
                .findFirst()
                .orElse(null);

        if (food == null) {
            model.addAttribute("error", "Không tìm thấy món ăn!");
            return "add-food";
        }

        model.addAttribute("food", food);
        return "food-detail";
    }
}

