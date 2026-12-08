package com.improvement_app.food;

import com.improvement_app.food.application.CalculationMacroelementsService;
import com.improvement_app.food.application.ports.out.MealPersistencePort;
import com.improvement_app.food.application.ports.out.ProductPersistencePort;
import com.improvement_app.food.domain.calculate.DayCalculateResult;
import com.improvement_app.food.domain.enums.Unit;
import com.improvement_app.food.domain.recipe.MealRecipe;
import com.improvement_app.food.domain.recipe.Product;
import com.improvement_app.food.ui.requests.calculate.CalculateMealIngredientRequest;
import com.improvement_app.food.ui.requests.calculate.CalculateMealRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CalculationMacroelementsServiceTest {

    private final ProductPersistencePort productPort = mock(ProductPersistencePort.class);
    private final MealPersistencePort mealPort = mock(MealPersistencePort.class);
    private final CalculationMacroelementsService service =
            new CalculationMacroelementsService(productPort, mealPort);

    // 100 g: 200 kcal, 10 B, 20 W, 5 T
    private final Product oats = new Product(1L, "Płatki", 200, 10, 20, 5, 100, Unit.gram, null);

    // Przepis z makro różnym od składników — nie może wpływać na wynik
    private final MealRecipe porridge = recipe(10L, 999);
    // Słodycze: makro tylko w przepisie, brak składników
    private final MealRecipe chocolate = recipe(20L, 250);

    @Test
    void mealWithIngredientsHasSinglePortionMacroAndDayCountsPortions() {
        when(productPort.getProducts(anyList())).thenReturn(List.of(oats));

        DayCalculateResult result = service.recalculateDayMacro(List.of(
                new CalculateMealRequest(10L, 2, List.of(ingredient(1L, 50)))));

        // Porcja: 50 g → 100 kcal (makro z przepisu 999 ignorowane); dzień: 2 porcje → 200 kcal
        assertThat(result.meals().getFirst().kcal()).isCloseTo(100, within(1e-9));
        assertThat(result.meals().getFirst().protein()).isCloseTo(5, within(1e-9));
        assertThat(result.kcal()).isCloseTo(200, within(1e-9));
    }

    @Test
    void mealWithoutIngredientsTakesRecipeMacroPerPortion() {
        when(mealPort.findAllByIds(List.of(20L))).thenReturn(List.of(chocolate));

        DayCalculateResult result = service.recalculateDayMacro(List.of(
                new CalculateMealRequest(20L, 3, List.of())));

        assertThat(result.meals().getFirst().kcal()).isCloseTo(250, within(1e-9));
        assertThat(result.kcal()).isCloseTo(750, within(1e-9));
    }

    @Test
    void dayTotalIsSumOfPortionMacroTimesPortions() {
        when(productPort.getProducts(anyList())).thenReturn(List.of(oats));
        when(mealPort.findAllByIds(List.of(20L))).thenReturn(List.of(chocolate));

        DayCalculateResult result = service.recalculateDayMacro(List.of(
                new CalculateMealRequest(10L, 1, List.of(ingredient(1L, 100))),
                new CalculateMealRequest(20L, 2, null)));

        assertThat(result.meals()).hasSize(2);
        assertThat(result.meals().get(0).kcal()).isCloseTo(200, within(1e-9));
        assertThat(result.meals().get(1).kcal()).isCloseTo(250, within(1e-9));
        // 200 × 1 + 250 × 2
        assertThat(result.kcal()).isCloseTo(700, within(1e-9));
    }

    @Test
    void ingredientInSpoonsIsCalculatedFromBaseAmount() {
        when(productPort.getProducts(anyList())).thenReturn(List.of(oats));

        // 2 łyżki = 20 g: makro liczone z 20 g, a nie z „2” jak z gramów
        DayCalculateResult result = service.recalculateDayMacro(List.of(
                new CalculateMealRequest(10L, 1, List.of(
                        new CalculateMealIngredientRequest(1L, "x", 2, Unit.łyżka, 20.0, Unit.gram)))));

        assertThat(result.meals().getFirst().kcal()).isCloseTo(40, within(1e-9));
        assertThat(result.meals().getFirst().fat()).isCloseTo(1, within(1e-9));
    }

    @Test
    void unknownProductIsRejected() {
        when(productPort.getProducts(anyList())).thenReturn(List.of());

        assertThatThrownBy(() -> service.recalculateDayMacro(List.of(
                new CalculateMealRequest(10L, 1, List.of(ingredient(404L, 100))))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void mealWithoutIngredientsAndRecipeIsRejected() {
        assertThatThrownBy(() -> service.recalculateDayMacro(List.of(
                new CalculateMealRequest(null, 1, List.of()))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static CalculateMealIngredientRequest ingredient(Long productId, double amount) {
        return new CalculateMealIngredientRequest(productId, "x", amount, Unit.gram, null, null);
    }

    private static MealRecipe recipe(Long id, double kcal) {
        return new MealRecipe(id, "r" + id, kcal, 10, 20, 5, 1, "-",
                null, null, null, List.of(), List.of());
    }
}
