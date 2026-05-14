package com.example.fridge.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.fridge.model.Food;

@Controller
@RequestMapping("/foods")
public class FoodController {

    private static final List<Food> foodList = new ArrayList<>();
    private static long idCounter = 1;

    static {
        foodList.add(new Food(idCounter++, "牛乳", 1, LocalDate.of(2026, 5, 20)));
        foodList.add(new Food(idCounter++, "卵", 6, LocalDate.of(2026, 5, 25)));
        foodList.add(new Food(idCounter++, "鶏胸肉", 2, LocalDate.of(2026, 5, 18)));
    }

    @GetMapping
    public String listFoods(Model model) {
        foodList.sort(Comparator.comparing(Food::getExpirationDate));
        model.addAttribute("foodList", foodList);
        model.addAttribute("food", new Food());
        return "index";
    }

    @PostMapping("/add")
    public String addFood(@ModelAttribute Food food) {
        food.setId(idCounter++);
        foodList.add(food);
        return "redirect:/foods";
    }

    // 削除（消費）処理を追加
    @PostMapping("/delete/{id}")
    public String deleteFood(@PathVariable Long id) {
        foodList.removeIf(food -> food.getId().equals(id));
        return "redirect:/foods";
    }
}


