package org.petFoodReview.feedback;

import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import org.petFoodReview.model.ReviewEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class SentimentAnalyzer {
    private final StanfordCoreNLP pipeline;

    public SentimentAnalyzer() {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize, ssplit, pos, lemma, parse, sentiment");
        System.out.println("Initializing Stanford CoreNLP pipeline...");
        pipeline = new StanfordCoreNLP(props);
        System.out.println("Pipeline initialized successfully.");
    }

    public List<ReviewEntry> processFeedbackFile(String inputFilePath) {
        return new ArrayList<>();
    }
}
