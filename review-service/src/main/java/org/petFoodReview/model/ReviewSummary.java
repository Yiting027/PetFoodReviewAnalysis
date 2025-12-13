package org.petFoodReview.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewSummary {
    private int totalReview;
    private Map<String, Integer> sentimentCounts;
    private Map<String, Integer> categoryCounts;
    private List<EnhancedReview> recentReview;
}
