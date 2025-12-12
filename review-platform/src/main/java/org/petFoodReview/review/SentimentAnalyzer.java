package org.petFoodReview.review;

import edu.stanford.nlp.pipeline.CoreDocument;
import edu.stanford.nlp.pipeline.CoreSentence;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import org.petFoodReview.helper.ReviewEntryParser;
import org.petFoodReview.model.ReviewEntry;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class SentimentAnalyzer {
    private final StanfordCoreNLP pipeline;

    public SentimentAnalyzer() {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize, ssplit, pos, lemma, parse, sentiment");
        System.out.println("Initializing Stanford CoreNLP pipeline...");
        pipeline = new StanfordCoreNLP(props);
        System.out.println("Pipeline initialized successfully.");
    }

    public List<ReviewEntry> processReviewFile(String inputFilePath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(inputFilePath)));
        List<ReviewEntry> reviewEntries = new ArrayList<>();

        String[] rawEntries = content.split("(?=Review #)");
        System.out.println("Found " + rawEntries.length + " entities reviews.");

        for (int i = 0; i < rawEntries.length; i++) {
            String rawEntry = rawEntries[i].trim();
            // Skip empty entries
            if (rawEntry.isEmpty() || !rawEntry.startsWith("Review #")) {
                continue;
            }
            ReviewEntry reviewEntry = ReviewEntryParser.parseEntry(rawEntry);
            if (reviewEntry != null) {
                // Analyze sentiment
                System.out.println("Analyzing sentiment for entry #" + reviewEntry.getId());
                String sentiment = analyzeSentiment(reviewEntry.getTitle(), reviewEntry.getComment());
                reviewEntry.setSentiment(sentiment);
                reviewEntries.add(reviewEntry);
            } else {
                System.err.println("Failed to parse entry at position " + i);
            }
        }

        return reviewEntries;
    }

    public String analyzeSentiment(String title, String comment) {
        // Create a document from the comment
        CoreDocument doc = new CoreDocument(comment);
        // Annotate the document
        pipeline.annotate(doc);
        // Get the sentiment scores for each sentence
        List<CoreSentence> sentences = doc.sentences();
        if (sentences.isEmpty()) {
            return "NEUTRAL";
        }
        // Calculate the average sentiment
        Map<String, Integer> sentimentCounts = new HashMap<>();
        for (CoreSentence sentence : sentences) {
            String sentiment = sentence.sentiment();
            sentimentCounts.put(sentiment, sentimentCounts.getOrDefault(sentiment, 0) + 1);
        }

        // Create a document from title
        CoreDocument tDoc = new CoreDocument(title);
        pipeline.annotate(tDoc);
        List<CoreSentence> titleSens = tDoc.sentences();
        if (!titleSens.isEmpty()) {
            for (CoreSentence tSen : titleSens) {
                String sentiment = tSen.sentiment();
                sentimentCounts.put(sentiment, sentimentCounts.getOrDefault(sentiment, 0) + 1);
            }
        }

        // Determine the most common sentiment
        return sentimentCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("NEUTRAL");
    }

    public void writeResults(List<ReviewEntry> reviewEntries, String outputFilePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
            // Write header
            writer.write("# Sentiment Analysis Results\n\n");
            // Write summary statistics
            writer.write("## Summary Statistics\n\n");
            // Count sentiments
            Map<String, Long> sentimentCounts = reviewEntries.stream()
                    .collect(Collectors.groupingBy(ReviewEntry::getSentiment, Collectors.counting()));
            writer.write("Total Review Entries: " + reviewEntries.size() + "\n");
            writer.write("Sentiment Distribution:\n");
            for (Map.Entry<String, Long> entry : sentimentCounts.entrySet()) {
                double percentage = (double) entry.getValue() / reviewEntries.size() * 100;
                writer.write(String.format("- %s: %d (%.1f%%)\n", entry.getKey(), entry.getValue(), percentage));
            }

            // Write detailed entries
            writer.write("## Detailed Review Entries\n\n");
            for (ReviewEntry entry : reviewEntries) {
                writer.write("Review #" + entry.getId() + "\n");
                writer.write("Title: " + entry.getTitle() + "\n");
                writer.write("Comment: " + entry.getComment() + "\n");
                writer.write("Sentiment: " + entry.getSentiment() + "\n\n");
            }
        } catch (IOException e) {
            System.err.println("Failed to create output file: " + e.getMessage());
        }
    }
}
