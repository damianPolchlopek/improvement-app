import { createContext, useState, useContext, useCallback } from 'react';
import { useDietCalculation } from './useDietCalculation';
import { withIngredientAmount } from './dailyMealPayload';

// Create the context
const MealSelectionContext = createContext();

const EMPTY_SUMMARY = { kcal: 0, protein: 0, carbohydrates: 0, fat: 0 };
const NO_MEAL_MACROS = {};

// initialSelected = zapisane posiłki edytowanego dnia: porcja jest w `portionMultiplier`,
// a `id` to id posiłku dnia (potrzebne przy zapisie edycji).
export function MealSelectionProvider({ children, initialSelected = [] }) {
  const [selectedMeals, setSelectedMeals] = useState(
    initialSelected.map((meal) => ({
      ...meal,
      dailyMealId: meal.id,
      amount: meal.portionMultiplier || meal.amount || 1,
    }))
  );

  // Podsumowanie liczone przez react-query (klucz = wybrane posiłki), więc
  // wynik zawsze odpowiada aktualnemu wyborowi — bez ręcznego setState z odpowiedzi.
  const { data: dietSummary } = useDietCalculation(selectedMeals);

  // Gdy brak posiłków, pokazujemy zera od razu (bez czekania na debounce)
  const hasMeals = selectedMeals.length > 0;
  const summary = hasMeals ? (dietSummary ?? EMPTY_SUMMARY) : EMPTY_SUMMARY;
  // Makro wybranych posiłków (porcja + zmienione składniki) wg mealRecipeId
  const mealMacros = (hasMeals && dietSummary?.mealsByRecipeId) || NO_MEAL_MACROS;

  // Check if a meal is selected by ID
  const isMealSelected = useCallback(
    (mealId) => {
      return selectedMeals.some((meal) => meal.mealRecipeId === mealId);
    },
    [selectedMeals]
  );

  // Toggle meal selection with amount
  const toggleMealSelection = useCallback((meal, amount = 1) => {
    setSelectedMeals((prev) => {
      const existingIndex = prev.findIndex((item) => item.mealRecipeId === meal.mealRecipeId);

      // If meal exists, remove it
      if (existingIndex >= 0) {
        return prev.filter((_, index) => index !== existingIndex);
      }
      // Otherwise add it with amount
      else {
        return [
          ...prev,
          {
            ...meal,
            amount: parseInt(amount, 10) || 1,
          },
        ];
      }
    });
  }, []);

  // Update meal amount for already selected meal
  const updateMealAmount = useCallback((mealId, newAmount) => {
    const parsedAmount = parseFloat(newAmount) || 1;

    setSelectedMeals((prev) =>
      prev.map((meal) => (meal.mealRecipeId === mealId ? { ...meal, amount: parsedAmount } : meal))
    );
  }, []);

  const updateMealIngredient = useCallback((mealId, productId, newMealIngredientAmount) => {
    setSelectedMeals((prev) =>
      prev.map((meal) =>
        meal.mealRecipeId === mealId
          ? {
              ...meal,
              ingredients: meal.ingredients.map((ingredient) =>
                ingredient.productId === productId
                  ? withIngredientAmount(ingredient, newMealIngredientAmount)
                  : ingredient
              ),
            }
          : meal
      )
    );
  }, []);

  // Reset all selections
  const clearSelections = useCallback(() => {
    setSelectedMeals([]);
  }, []);

  // Context value
  const value = {
    selectedMeals,
    setSelectedMeals,
    dietSummary: summary,
    mealMacros,
    isMealSelected,
    toggleMealSelection,
    updateMealAmount,
    updateMealIngredient,
    clearSelections,
  };

  return <MealSelectionContext.Provider value={value}>{children}</MealSelectionContext.Provider>;
}

// Custom hook to use meal selection context
export function useMealSelection() {
  const context = useContext(MealSelectionContext);
  if (!context) {
    throw new Error('useMealSelection must be used within a MealSelectionProvider');
  }

  return context;
}
