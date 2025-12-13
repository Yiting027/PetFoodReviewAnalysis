package org.petFoodReview.service;

import org.petFoodReview.helper.ReviewEntryParser;
import org.petFoodReview.model.EnhancedReview;
import org.petFoodReview.model.ReviewEntry;
import org.petFoodReview.model.ReviewSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ReviewService {
    @Autowired
    private GeminiService geminiService;

    private static final String FILE_PATH = "petfood_review_output.txt";

    List<EnhancedReview> reviewCache = null;

    public List<ReviewEntry> readReviewData() throws IOException {
        List<ReviewEntry> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            StringBuilder entryText = new StringBuilder();
            String line;
            boolean inDetailedSection = false;
            while ((line = reader.readLine()) != null) {
                if (line.contains("## Detailed Review Entries")) {
                    inDetailedSection = true;
                    continue;
                }
                if (!inDetailedSection) {
                    continue;
                }
                // Process each line
                if (line.trim().isEmpty() && entryText.length() > 0) {
                    // We've reached the end of an entry
                    ReviewEntry entry = ReviewEntryParser.parseEntry(entryText.toString());
                    if (entry != null) {
                        entries.add(entry);
                    }
                    entryText = new StringBuilder();
                } else {
                    entryText.append(line).append("\n");
                }
            }
            // Process the last entry if there is one
            if (entryText.length() > 0) {
                ReviewEntry entry = ReviewEntryParser.parseEntry(entryText.toString());
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }

        return entries;
    }

    public synchronized  List<EnhancedReview> getEnhancedReview() throws IOException {
        if (reviewCache != null) {
            return reviewCache;
        }

        List<ReviewEntry> entries = readReviewData();
        List<EnhancedReview> enhancedReviews = new ArrayList<>();

        for (ReviewEntry entry : entries) {
            EnhancedReview enhancedEntry = enhanceReview(entry);
            enhancedReviews.add(enhancedEntry);
        }
        reviewCache = enhancedReviews;
        return enhancedReviews;
    }

    private EnhancedReview enhanceReview(ReviewEntry entry) {
        EnhancedReview enhancedEntry = new EnhancedReview(entry);
        // Create a prompt for Gemini
        String prompt = String.format("""
            You are an AI assistant specialized in customer review analysis.
            Analyze the following customer review and:
            1. Categorize the review into one of these categories: Product Quality, Taste, Price/Value or Other.
            2. Provide a specific actionable insight or recommendation based on the feedback.
            
            Format your response as JSON with two fields: "category" and "actionableInsight".
            Keep your response concise but insightful.
            
            Customer Review:
            Title: %s
            Comment: %s
            Sentiment: %s
            
            Provide the category and actionable insight as JSON:
            """, entry.getTitle(), entry.getComment(), entry.getSentiment());
        try {
            // Call Gemini API and parse the response
            String response = geminiService.generateContent(prompt);
            // Parse JSON response
            // This is a simple parsing approach - for production, use a proper JSON parser
            String jsonResponse = response.trim();
            // Extract category
            Pattern categoryPattern = Pattern.compile("\"category\"\\s*:\\s*\"([^\"]+)\"");
            Matcher categoryMatcher = categoryPattern.matcher(jsonResponse);
            if (categoryMatcher.find()) {
                enhancedEntry.setCategory(categoryMatcher.group(1));
            } else {
                enhancedEntry.setCategory("Uncategorized");
            }
            // Extract actionable insight
            Pattern insightPattern = Pattern.compile("\"actionableInsight\"\\s*:\\s*\"([^\"]+)\"");
            Matcher insightMatcher = insightPattern.matcher(jsonResponse);
            if (insightMatcher.find()) {
                enhancedEntry.setActionableInsight(insightMatcher.group(1));
            } else {
                enhancedEntry.setActionableInsight("No specific action recommended.");
            }
        } catch (Exception e) {
            // Handle API errors gracefully
            enhancedEntry.setCategory("Error in processing");
            enhancedEntry.setActionableInsight("Could not generate insight due to API error: " + e.getMessage());
        }
        return enhancedEntry;
    }

    public ReviewSummary generateSummary() throws IOException {
        ReviewSummary reviewSummary = new ReviewSummary();
        List<EnhancedReview> allReview = getEnhancedReview();
        // Set total feedback count
        reviewSummary.setTotalReview(allReview.size());

        // Count sentiments
        Map<String, Integer> sentimentCounts = new HashMap<>();
        for (EnhancedReview review : allReview) {
            String sentiment = review.getSentiment();
            sentimentCounts.put(sentiment, sentimentCounts.getOrDefault(sentiment, 0) + 1);
        }
        reviewSummary.setSentimentCounts(sentimentCounts);

        // Count categories
        Map<String, Integer> categoryCounts = new HashMap<>();
        for (EnhancedReview review : allReview) {
            String category = review.getCategory();
            categoryCounts.put(category, categoryCounts.getOrDefault(category, 0) + 1);
        }
        reviewSummary.setCategoryCounts(categoryCounts);

        // Get recent review (last 5 entries)
        List<EnhancedReview> recentReview = allReview.stream()
                .sorted(Comparator.comparing(EnhancedReview::getId).reversed())
                .limit(5)
                .collect(Collectors.toList());
        reviewSummary.setRecentReview(recentReview);
        return reviewSummary;
    }
}
