package com.example.fridge.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.fridge.model.Food;
import com.example.fridge.repository.FoodRepository;

@Controller
@RequestMapping("/foods")
public class FoodController {

    @Autowired
    private FoodRepository foodRepository;

    private static LocalDateTime lastUpdatedAt = LocalDateTime.now();

    @GetMapping
    public String listFoods(Model model) {
        // 🔮 データベースから期限順に取得
        List<Food> foodList = foodRepository.findAllByOrderByExpirationDateAsc();
        
        // 初回起動時のみサンプルデータを登録する（空の場合のみ）
        if (foodList.isEmpty()) {
            foodRepository.save(new Food(null, "牛乳", 1, "個", LocalDate.of(2026, 6, 5)));
            foodRepository.save(new Food(null, "卵", 6, "個", LocalDate.of(2026, 6, 10)));
            foodRepository.save(new Food(null, "鶏胸肉", 300, "g", LocalDate.of(2026, 5, 30)));
            foodList = foodRepository.findAllByOrderByExpirationDateAsc();
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        model.addAttribute("foodList", foodList);
        model.addAttribute("food", new Food());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("lastUpdate", lastUpdatedAt.format(formatter));
        return "index";
    }

    @PostMapping("/add")
    public String addFood(@ModelAttribute Food food) {
        foodRepository.save(food); // 🔮 DBへ保存（永続化）
        lastUpdatedAt = LocalDateTime.now();
        return "redirect:/foods";
    }

    @PostMapping("/consume/{id}")
    public String consumeFood(@PathVariable Long id, @RequestParam("consumeQty") Integer consumeQty) {
        foodRepository.findById(id).ifPresent(food -> {
            int newQty = food.getQuantity() - consumeQty;
            if (newQty <= 0) {
                foodRepository.delete(food); // 🔮 0以下ならDBから削除
            } else {
                food.setQuantity(newQty);
                foodRepository.save(food); // 🔮 数量を更新して保存
            }
            lastUpdatedAt = LocalDateTime.now();
        });
        return "redirect:/foods";
    }
}

