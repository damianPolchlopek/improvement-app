package com.improvement_app.food.ui.requests.calculate;

import com.improvement_app.food.domain.enums.Unit;

/**
 * Składnik do przeliczenia. amount + unit to ilość wyświetlana (np. "2 łyżka"),
 * baseAmount + baseUnit to ta sama ilość w jednostce produktu (np. "20 ml") — z niej liczymy makro.
 * Bez baseAmount (stare dane) liczymy z amount, zakładając jednostkę produktu.
 */
public record CalculateMealIngredientRequest (
        Long productId,
        String name,
        double amount,
        Unit unit,
        Double baseAmount,
        Unit baseUnit
) {
    public double amountInProductUnit() {
        return baseAmount != null ? baseAmount : amount;
    }
}
