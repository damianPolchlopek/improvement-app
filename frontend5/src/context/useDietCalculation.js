import { useEffect, useState } from 'react';
import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { useSnackbar } from '../component/snackbar/SnackbarProvider';
import { useTranslation } from 'react-i18next';
import REST from '../utils/REST';
import { mapMealMacrosByRecipeId, toDailyMealPayload } from './dailyMealPayload';

const DEBOUNCE_MS = 300;

/**
 * Makro dnia i każdego wybranego posiłku, przeliczane live przez backend.
 * Payload jest jednocześnie kluczem zapytania, więc wynik zawsze odpowiada
 * konkretnemu zestawowi posiłków (stara odpowiedź nie nadpisze nowszej).
 * Debounce: szybka zmiana porcji nie odpytuje backendu na każdy znak.
 * keepPreviousData: w trakcie przeliczania widać poprzedni wynik zamiast zer.
 */
export function useDietCalculation(selectedMeals) {
  const { showSnackbar } = useSnackbar();
  const { t } = useTranslation();

  const [debouncedMeals, setDebouncedMeals] = useState(selectedMeals);

  useEffect(() => {
    const id = setTimeout(() => setDebouncedMeals(selectedMeals), DEBOUNCE_MS);
    return () => clearTimeout(id);
  }, [selectedMeals]);

  const dailyMeals = debouncedMeals.map(toDailyMealPayload);

  const query = useQuery({
    queryKey: ['diet-calculation', dailyMeals],
    // Komunikat w queryFn (nie w efekcie): dokładnie jeden snackbar na nieudany request
    queryFn: () =>
      REST.calculateDiet({ dailyMeals })
        .then((result) => ({
          ...result,
          mealsByRecipeId: mapMealMacrosByRecipeId(dailyMeals, result.meals),
        }))
        .catch((error) => {
          showSnackbar(t('food.failedCalculateDiet'), 'error');
          throw error;
        }),
    enabled: dailyMeals.length > 0,
    placeholderData: keepPreviousData,
    staleTime: Infinity,
    retry: false,
  });

  return query;
}
