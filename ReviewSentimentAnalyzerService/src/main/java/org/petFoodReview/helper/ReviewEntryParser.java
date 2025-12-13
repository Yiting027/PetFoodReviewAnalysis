package org.petFoodReview.helper;

import org.petFoodReview.model.ReviewEntry;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReviewEntryParser {
    private static final Pattern REVIEW_NUMBER_PATTERN = Pattern.compile("Review #(\\d+).*");
    private static final Pattern TITLE_PATTERN = Pattern.compile("Title:\\s*(.+)");
    private static final Pattern COMMENT_PATTERN = Pattern.compile("Comment:\\s*(.+)");
    private static final Pattern SENTIMENT_PATTERN = Pattern.compile("Sentiment:\\s*(.+)");

    public static ReviewEntry parseEntry(String entryText) {
        ReviewEntry reviewEntry = new ReviewEntry();

        try {
            String[] lines = entryText.split("\n");
            for (String line : lines) {
                line = line.trim();

                if (line.startsWith("Review #")) {
                    Matcher numberMatcher = REVIEW_NUMBER_PATTERN.matcher(line);
                    if (numberMatcher.find()) {
                        reviewEntry.setId(Integer.parseInt(numberMatcher.group(1)));
                    }
                }

                if (line.startsWith("Title:")) {
                    Matcher titleMatcher = TITLE_PATTERN.matcher(line);
                    if (titleMatcher.find()) {
                        reviewEntry.setTitle(titleMatcher.group(1).trim());
                    }
                }

                if (line.startsWith("Comment:")) {
                    Matcher commentMatcher = COMMENT_PATTERN.matcher(line);
                    if (commentMatcher.find()) {
                        reviewEntry.setComment(commentMatcher.group(1).trim());
                    }
                }

                if (line.startsWith("Sentiment:")) {
                    Matcher sentimentMatcher = SENTIMENT_PATTERN.matcher(line);
                    if (sentimentMatcher.find()) {
                        reviewEntry.setSentiment(sentimentMatcher.group(1).trim());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing review entry: " + e.getMessage());
        }
        return reviewEntry;
    }
}
