package com.improvement_app.food.application;

import com.improvement_app.food.application.ports.in.CalculationManagementUseCase;
import com.improvement_app.food.application.ports.out.MealPersistencePort;
import com.improvement_app.food.application.ports.out.ProductPersistencePort;
import com.improvement_app.food.domain.calculate.CalculateResult;
import com.improvement_app.food.domain.calculate.DayCalculateResult;
import com.improvement_app.food.domain.recipe.MealRecipe;
import com.improvement_app.food.domain.recipe.Product;
import com.improvement_app.food.ui.requests.calculate.CalculateDietRequest;
import com.improvement_app.food.ui.requests.calculate.CalculateMealIngredientRequest;
import com.improvement_app.food.ui.requests.calculate.CalculateMealRequest;
import com.improvement_app.food.ui.requests.calculate.RecalculateMealMacroRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Liczy makro zjedzonych posiłków. Źródłem prawdy są składniki × produkty (jedna porcja),
 * a dzień sumuje porcja × makro porcji. Makro zapisane w przepisie służy tylko do prezentacji
 * przepisów. Wyjątek: posiłek bez składników (np. słodycze) ma makro wyłącznie w przepisie,
 * więc makro porcji bierzemy stamtąd.
 */
@Service
@RequiredArgsConstructor
public class CalculationMacroelementsService implements CalculationManagementUseCase {

    private final ProductPersistencePort productPersistencePort;
    private final MealPersistencePort mealPersistencePort;

    @Override
    public DayCalculateResult calculateDayMacro(CalculateDietRequest calculateDayRequest) {
        return recalculateDayMacro(calculateDayRequest.dailyMeals());
    }

    // Makro posiłku razem z porcją (cały zjedzony posiłek)
    @Override
    public CalculateResult recalculateMealMacro(RecalculateMealMacroRequest recalculateRequest) {
        return recalculateDayMacro(List.of(recalculateRequest.dailyMeal())).total();
    }

    /**
     * Posiłki dostają makro jednej porcji (tak je pokazujemy obok liczby porcji),
     * a suma dnia to Σ makro porcji × porcja.
     */
    public DayCalculateResult recalculateDayMacro(List<CalculateMealRequest> dailyMeals) {
        // Produkty i przepisy pobierane raz dla całego dnia, nie per posiłek
        Map<Long, Product> products = loadProducts(dailyMeals);
        Map<Long, MealRecipe> recipes = loadRecipesOfMealsWithoutIngredients(dailyMeals);

        List<CalculateResult> mealsPerPortion = dailyMeals.stream()
                .map(meal -> calculateSinglePortion(meal, products, recipes))
                .toList();

        CalculateResult total = CalculateResult.ZERO;
        for (int i = 0; i < dailyMeals.size(); i++) {
            total = total.plus(mealsPerPortion.get(i).times(dailyMeals.get(i).portionMultiplier()));
        }

        return DayCalculateResult.of(total, mealsPerPortion);
    }

    private CalculateResult calculateSinglePortion(CalculateMealRequest meal,
                                                   Map<Long, Product> products,
                                                   Map<Long, MealRecipe> recipes) {
        if (meal.ingredients().isEmpty()) {
            MealRecipe recipe = meal.mealRecipeId() == null ? null : recipes.get(meal.mealRecipeId());
            if (recipe == null) {
                throw new IllegalArgumentException(
                        "Meal without ingredients needs an existing recipe, mealRecipeId: " + meal.mealRecipeId());
            }
            return new CalculateResult(recipe.kcal(), recipe.protein(), recipe.carbohydrates(), recipe.fat());
        }

        double kcal = 0;
        double protein = 0;
        double carbohydrates = 0;
        double fat = 0;

        for (CalculateMealIngredientRequest ingredient : meal.ingredients()) {
            Product product = products.get(ingredient.productId());
            if (product == null) {
                throw new IllegalArgumentException("Product not found with id: " + ingredient.productId());
            }

            // Ilość w jednostce produktu (np. 20 ml), a nie wyświetlana (np. 2 łyżki)
            double factor = ingredient.amountInProductUnit() / product.amount();
            kcal += factor * product.kcal();
            protein += factor * product.protein();
            carbohydrates += factor * product.carbohydrates();
            fat += factor * product.fat();
        }

        return new CalculateResult(kcal, protein, carbohydrates, fat);
    }

    private Map<Long, Product> loadProducts(List<CalculateMealRequest> dailyMeals) {
        List<Long> productIds = dailyMeals.stream()
                .flatMap(meal -> meal.ingredients().stream())
                .map(CalculateMealIngredientRequest::productId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (productIds.isEmpty()) {
            return Map.of();
        }

        return productPersistencePort.getProducts(productIds).stream()
                .collect(Collectors.toMap(Product::id, Function.identity()));
    }

    private Map<Long, MealRecipe> loadRecipesOfMealsWithoutIngredients(List<CalculateMealRequest> dailyMeals) {
        List<Long> recipeIds = dailyMeals.stream()
                .filter(meal -> meal.ingredients().isEmpty())
                .map(CalculateMealRequest::mealRecipeId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (recipeIds.isEmpty()) {
            return Map.of();
        }

        return mealPersistencePort.findAllByIds(recipeIds).stream()
                .collect(Collectors.toMap(MealRecipe::id, Function.identity()));
    }
}
