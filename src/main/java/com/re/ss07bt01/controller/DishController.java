package com.re.ss07bt01.controller;

import com.re.ss07bt01.model.Food;
import jakarta.servlet.ServletContext;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Controller
@RequestMapping("/merchant/dish")
public class DishController {
    private static final List<Food> FOODS = new ArrayList<>();
    private static final String UPLOAD_DIR = "/resources/saves";
    private static final List<String> ALLOWED_EXTENSIONS = List.of(".jpg", ".jpeg", ".png");
    private final ServletContext servletContext;

    public DishController(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    @ModelAttribute("categories")
    public List<String> categories() {
        return List.of("Khai vị", "Món chính", "Đồ uống", "Tráng miệng");
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        if (!model.containsAttribute("food")) {
            model.addAttribute("food", new Food());
        }
        return "dish-add";
    }

    @PostMapping("/add")
    public String addFood(
            @ModelAttribute("food") Food food,
            @RequestParam("image") MultipartFile file,
            Model model
    ) {
        if (file.isEmpty()) {
            model.addAttribute("error", "Bạn chưa đính kèm ảnh.");
            return "dish-add";
        }

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            model.addAttribute("error", "Tệp tải lên phải là image/*.");
            return "dish-add";
        }
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            model.addAttribute("error", "Định dạng ảnh không hợp lệ. Chỉ chấp nhận .jpg, .jpeg, .png.");
            return "dish-add";
        }

        if (food.getPrice() < 0) {
            model.addAttribute("error", "Giá món ăn phải lớn hơn hoặc bằng 0.");
            return "dish-add";
        }

        String uploadPath = servletContext.getRealPath(UPLOAD_DIR);
        if (uploadPath == null) {
            model.addAttribute("error", "Không xác định được đường dẫn lưu ảnh.");
            return "dish-add";
        }

        File uploadFolder = new File(uploadPath);
        if (!uploadFolder.exists() && !uploadFolder.mkdirs()) {
            model.addAttribute("error", "Không thể tạo thư mục lưu ảnh.");
            return "dish-add";
        }

        String savedName = UUID.randomUUID() + extension;
        File destination = new File(uploadFolder, savedName);
        try {
            file.transferTo(destination);
        } catch (IOException e) {
            model.addAttribute("error", "Không thể lưu ảnh lên hệ thống.");
            return "dish-add";
        }

        food.setImageName(savedName);
        FOODS.add(food);

        System.out.println("Mon vua them: " + food.getName()
                + ", Danh muc: " + food.getCategory()
                + ", Gia: " + food.getPrice()
                + ", Anh: " + food.getImageName());
        System.out.println("Tong so mon: " + FOODS.size());

        model.addAttribute("message", "Thêm món ăn thành công.");
        model.addAttribute("food", new Food());
        return "dish-add";
    }

    private String getExtension(String fileName) {
        if (fileName == null) {
            return "";
        }
        int index = fileName.lastIndexOf('.');
        if (index < 0) {
            return "";
        }
        return fileName.substring(index).toLowerCase(Locale.ROOT);
    }
}
