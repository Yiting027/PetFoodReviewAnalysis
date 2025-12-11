package org.petFoodReview.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ReviewEntry {
    private int id;
    private String customer;
    private String date;
    private String comment;
    private String sentiment;
}
