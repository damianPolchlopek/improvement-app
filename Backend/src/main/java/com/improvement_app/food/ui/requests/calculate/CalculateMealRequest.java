package com.improvement_app.food.ui.requests.calculate;

import java.util.List;

/**
 * Posiłek do przeliczenia. Makro liczone jest ze składników; posiłek bez składników
 * (np. słodycze) bierze makro z przepisu {@code mealRecipeId}.
 */
public record CalculateMealRequest (
        Long mealRecipeId,
        double portionMultiplier,
        List<CalculateMealIngredientRequest> ingredients
) {
    public CalculateMealRequest {
        ingredients = ingredients == null ? List.of() : ingredients;
    }
}
