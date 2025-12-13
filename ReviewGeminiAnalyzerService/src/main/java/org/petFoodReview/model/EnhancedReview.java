package org.petFoodReview.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EnhancedReview extends ReviewEntry{
    private String category;
    private String actionableInsight;

    public EnhancedReview(ReviewEntry entry) {
        super(entry.getId(), entry.getTitle(), entry.getComment(), entry.getSentiment());
    }
}
