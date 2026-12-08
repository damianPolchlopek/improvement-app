// Posiłek w formacie żądania backendu (przeliczenie i zapis dnia diety).
// Makro nie jest wysyłane: backend liczy je ze składników × porcja, a posiłek
// bez składników (np. słodycze) bierze makro z przepisu × porcja.
// Makro zapisane w przepisie służy tylko do prezentacji przepisów.
export function toDailyMealPayload(meal) {
  // Zapisany posiłek dnia (edycja) ma własne id i id składników; posiłek wybrany
  // z listy przepisów jest nowy — id przepisu i jego składników to inne tabele.
  const isSavedMeal = meal.dailyMealId != null;

  return {
    id: isSavedMeal ? meal.dailyMealId : null,
    mealRecipeId: meal.mealRecipeId,
    name: meal.name,
    portionMultiplier: meal.amount > 0 ? meal.amount : 1,
    ingredients: (meal.ingredients || []).map((ingredient) => ({
      id: isSavedMeal ? ingredient.id : null,
      productId: ingredient.productId,
      name: ingredient.name,
      amount: ingredient.amount,
      unit: ingredient.unit,
      // Ilość w jednostce produktu (np. 20 ml zamiast 2 łyżek) — z niej backend liczy makro
      baseAmount: ingredient.baseAmount ?? null,
      baseUnit: ingredient.baseUnit ?? null,
    })),
  };
}

// Backend zwraca makro posiłków w kolejności z żądania.
export function mapMealMacrosByRecipeId(meals, mealResults = []) {
  return Object.fromEntries(meals.map((meal, index) => [meal.mealRecipeId, mealResults[index]]));
}

// Zmiana ilości wyświetlanej (np. łyżek) skaluje proporcjonalnie ilość bazową (g/ml/szt.),
// bo to z niej backend liczy makro.
export function withIngredientAmount(ingredient, newAmount) {
  const canScaleBase = ingredient.baseAmount != null && ingredient.amount > 0;
  return {
    ...ingredient,
    amount: newAmount,
    baseAmount: canScaleBase
      ? (ingredient.baseAmount * newAmount) / ingredient.amount
      : ingredient.baseAmount,
  };
}
