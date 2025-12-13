package org.petFoodReview.controller;

import org.petFoodReview.model.EnhancedReview;
import org.petFoodReview.model.ReviewSummary;
import org.petFoodReview.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.util.List;

@Controller
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping("/")
    public String dashboard(Model model) {
        try {
            ReviewSummary summary = reviewService.generateSummary();
            model.addAttribute("summary", summary);
            return "dashboard";
        } catch (IOException e) {
            model.addAttribute("error", "Failed to load review summary: " + e.getMessage());
            return "error";
        }
    }

    @GetMapping("/getReview")
    @ResponseBody
    public ResponseEntity<List<EnhancedReview>> getReview() {
       try {
           List<EnhancedReview> review = reviewService.getEnhancedReview();
           return ResponseEntity.ok(review);
       } catch (IOException e) {
           return ResponseEntity.internalServerError().build();
       }
    }
}
