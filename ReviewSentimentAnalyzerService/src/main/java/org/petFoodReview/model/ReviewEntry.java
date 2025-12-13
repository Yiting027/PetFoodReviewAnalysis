package org.petFoodReview.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewEntry {
    private int id;
    private String title;
    private String comment;
    private String sentiment;
}
