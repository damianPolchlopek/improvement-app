package com.improvement_app.food.ui.requests.update;

import com.improvement_app.food.domain.calculate.CalculateResult;
import com.improvement_app.food.domain.summary.DailyMeal;
import com.improvement_app.food.ui.requests.calculate.CalculateMealIngredientRequest;
import com.improvement_app.food.ui.requests.calculate.CalculateMealRequest;

import java.util.List;

// Bez pól makro: backend przelicza makro jednej porcji (składniki × produkty).
// `id` = id istniejącego posiłku dnia; null dla posiłku dodanego w trakcie edycji.
public record UpdateDailyMealRequest(
        Long id,
        Long mealRecipeId,
        String name,
        double portionMultiplier,
        List<UpdateDailyMealIngredientRequest> ingredients
) {
    public UpdateDailyMealRequest {
        ingredients = ingredients == null ? List.of() : ingredients;
    }

    public DailyMeal toDailyMeal(CalculateResult macro) {
        return new DailyMeal(
                this.id,
                this.mealRecipeId,
                this.name,
                macro.kcal(),
                macro.protein(),
                macro.carbohydrates(),
                macro.fat(),
                this.portionMultiplier,
                this.ingredients.stream()
                        .map(UpdateDailyMealIngredientRequest::toDailyMealIngredient)
                        .toList()
        );
    }

    public CalculateMealRequest toCalculateMealRequest() {
        List<CalculateMealIngredientRequest> collect = this.ingredients.stream()
                .map(UpdateDailyMealIngredientRequest::toCalculateMealIngredientRequest)
                .toList();

        return new CalculateMealRequest(
                mealRecipeId,
                portionMultiplier,
                collect
        );
    }
}
