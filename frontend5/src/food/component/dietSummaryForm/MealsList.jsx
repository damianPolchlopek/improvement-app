import React from 'react';
import { useQuery, keepPreviousData } from '@tanstack/react-query';
import REST from '../../../utils/REST';
import { useTranslation } from 'react-i18next';
import {
  Box,
  Collapse,
  Skeleton,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
} from '@mui/material';
import MealRow from './MealRow';
import { HAIRLINE } from '../../../tokens';
import { DESKTOP_ONLY_CELL } from './mealTableCells';
import { mapMealMacrosByRecipeId, toDailyMealPayload } from '../../../context/dailyMealPayload';

// Ciaśniejsze komórki na telefonie (domyślnie 16px z każdej strony).
const mealTableSx = { '& .MuiTableCell-root': { px: { xs: 0.75, sm: 2 } } };

const popularityTranslation = new Map([
  ['ALL', 'All'],
  ['HIGH', 'Wysoka'],
  ['LOW', 'Niska'],
]);

function translateMealPopularity(arg) {
  return popularityTranslation.get(arg) ?? 'ALL';
}

export default function MealsList({ isOpen, mealCategory, mealPopularity, searchTerm = '' }) {
  const { t } = useTranslation();

  const {
    data: mealList = [],
    isLoading,
    isError,
  } = useQuery({
    queryKey: ['mealList', mealCategory, mealPopularity, searchTerm],
    queryFn: () =>
      REST.getMealList(
        mealCategory,
        'ALL',
        searchTerm,
        translateMealPopularity(mealPopularity),
        'category',
        true
      ),

    enabled: !!mealCategory && !!mealPopularity && isOpen,
    placeholderData: keepPreviousData,
    staleTime: 1000 * 60 * 5, // 5 minutes
    gcTime: 1000 * 60 * 10, // cache data for 10 minutes
  });

  // Makro jednej porcji przeliczone ze składników (jak przy zapisie dnia),
  // a nie makro zapisane w przepisie — to służy tylko widokowi przepisów.
  const { data: baseMacros = {} } = useQuery({
    queryKey: ['meal-list-macros', mealList.map((meal) => meal.mealRecipeId)],
    queryFn: async () => {
      const dailyMeals = mealList.map((meal) => toDailyMealPayload({ ...meal, amount: 1 }));
      const result = await REST.calculateDiet({ dailyMeals });
      return mapMealMacrosByRecipeId(dailyMeals, result?.meals);
    },
    enabled: isOpen && mealList.length > 0,
    staleTime: 1000 * 60 * 5,
    gcTime: 1000 * 60 * 10,
  });

  if (isLoading) {
    return (
      <TableRow>
        <TableCell colSpan={2} sx={{ px: 2 }}>
          {[0, 1, 2].map((i) => (
            <Skeleton key={i} height={36} />
          ))}
        </TableCell>
      </TableRow>
    );
  }

  if (isError) {
    return (
      <TableRow>
        <TableCell colSpan={2} align="center">
          {t('food.errorLoadingMeals')}
        </TableCell>
      </TableRow>
    );
  }

  return (
    <TableRow>
      <TableCell sx={{ paddingBottom: 0, paddingTop: 0 }} colSpan={2}>
        <Collapse in={isOpen} timeout="auto" unmountOnExit>
          <Box
            sx={{
              mx: { xs: 0, md: 2 },
              mb: 2,
              borderRadius: 2,
              border: HAIRLINE,
              bgcolor: 'surface.inset',
              overflowX: 'auto',
            }}
          >
            <Table size="small" sx={mealTableSx}>
              <TableHead>
                <TableRow>
                  <TableCell padding="checkbox"></TableCell>
                  <TableCell padding="checkbox"></TableCell>
                  <TableCell>{t('food.name')}</TableCell>
                  <TableCell align="right">{t('food.kcal')}</TableCell>
                  <TableCell align="right" sx={DESKTOP_ONLY_CELL}>
                    {t('food.protein')}
                  </TableCell>
                  <TableCell align="right" sx={DESKTOP_ONLY_CELL}>
                    {t('food.carbs')}
                  </TableCell>
                  <TableCell align="right" sx={DESKTOP_ONLY_CELL}>
                    {t('food.fat')}
                  </TableCell>
                  <TableCell align="right">{t('food.amount')}</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {mealList.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={8} align="center">
                      {t('food.noMealsFound')}
                    </TableCell>
                  </TableRow>
                ) : (
                  mealList.map((meal, index) => (
                    <MealRow
                      key={meal.id || index}
                      meal={{ ...meal, mealCategory }}
                      baseMacros={baseMacros[meal.mealRecipeId]}
                      index={index}
                    />
                  ))
                )}
              </TableBody>
            </Table>
          </Box>
        </Collapse>
      </TableCell>
    </TableRow>
  );
}
