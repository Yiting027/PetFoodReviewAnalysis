package org.petFoodReview;

import org.petFoodReview.review.SentimentAnalyzer;
import org.petFoodReview.model.ReviewEntry;

import java.io.IOException;
import java.util.List;

public class ReviewSentimentAnalyzer {
    public static void main(String[] args) {
        System.out.println("Hello and welcome!");

        SentimentAnalyzer analyzer = new SentimentAnalyzer();
        String inputFilePath = "petfood_review.txt";
        String outputFilePath = "petfood_review_output.txt";

        try {
            System.out.println("Starting sentiment analysis...");
            System.out.println("Reading from: " + inputFilePath);

            List<ReviewEntry> reviewEntries = analyzer.processReviewFile(inputFilePath);
            System.out.println("Processed " + reviewEntries.size() + " reviews.");

            analyzer.writeResults(reviewEntries, outputFilePath);

            System.out.println("Sentiment analysis completed successfully. Result write to " + outputFilePath);
        } catch (IOException e) {
            System.err.println("Failed to process: " + e.getMessage());
            e.printStackTrace();
        }
    }
}