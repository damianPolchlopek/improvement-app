import { useState } from 'react';
import { IconButton, Checkbox, TableCell, TableRow, TextField } from '@mui/material';

import KeyboardArrowDownIcon from '@mui/icons-material/KeyboardArrowDown';
import KeyboardArrowUpIcon from '@mui/icons-material/KeyboardArrowUp';
import { formatInput } from '../../../utils/common';
import { MACRO_COLORS } from '../../foodView/macroColors';
import { useMealSelection } from '../../../context/MealSelectionContext';
import MealIngredientsTable from './MealIngredientsTable';
import { DESKTOP_ONLY_CELL } from './mealTableCells';

// `baseMacros` = jedna porcja przeliczona ze składników (nie makro z przepisu).
export default function MealRow({ meal, baseMacros, index }) {
  const [isIngredientsOpen, setIsIngredientsOpen] = useState(false);
  const {
    selectedMeals,
    mealMacros,
    toggleMealSelection,
    updateMealAmount,
    updateMealIngredient,
    isMealSelected,
  } = useMealSelection();

  // Dopasowanie po mealRecipeId: w edycji wybrany posiłek ma id posiłku dnia, nie przepisu
  const isItemSelected = isMealSelected(meal.mealRecipeId);
  const selectedMeal = selectedMeals.find((m) => m.mealRecipeId === meal.mealRecipeId);
  const currentAmount = selectedMeal?.amount || 1;

  // Makro jednej porcji (liczba porcji jest w kolumnie obok). Wybrany posiłek: przeliczone
  // live ze zmienionych składników; do czasu odpowiedzi — porcja z przepisu.
  const macros = (isItemSelected && mealMacros[meal.mealRecipeId]) || baseMacros;

  const handleMealToggle = () => {
    toggleMealSelection(meal, currentAmount);
  };

  const handleMealAmountChange = (e) => {
    const newAmount = parseFloat(e.target.value) || 1;

    if (isItemSelected) {
      updateMealAmount(meal.mealRecipeId, newAmount);
    } else if (newAmount > 1) {
      toggleMealSelection(meal, newAmount);
    }
  };

  // Zmiana składnika zaznacza posiłek; makro przelicza się w podsumowaniu dnia
  const handleMealIngredientChange = (meal, ingredientProductId, newAmount) => {
    if (!isItemSelected) {
      toggleMealSelection(meal, 1);
    }
    updateMealIngredient(meal.mealRecipeId, ingredientProductId, newAmount);
  };

  const toggleIngredientsOpen = (e) => {
    e.stopPropagation();
    setIsIngredientsOpen((prev) => !prev);
  };

  const handleCheckboxClick = (e) => {
    e.stopPropagation();
    handleMealToggle();
  };

  const handleAmountInputClick = (e) => {
    e.stopPropagation();
  };

  return (
    <>
      <TableRow key={index} selected={isItemSelected}>
        <TableCell sx={{ width: { sm: '50px' } }}>
          <IconButton
            aria-label="expand ingredients"
            aria-expanded={isIngredientsOpen}
            size="small"
            onClick={toggleIngredientsOpen}
          >
            {isIngredientsOpen ? <KeyboardArrowUpIcon /> : <KeyboardArrowDownIcon />}
          </IconButton>
        </TableCell>

        <TableCell>
          <Checkbox color="primary" checked={isItemSelected} onClick={handleCheckboxClick} />
        </TableCell>

        <TableCell
          onClick={handleMealToggle}
          sx={{ cursor: 'pointer', fontWeight: isItemSelected ? 500 : 400 }}
        >
          {meal.name}
        </TableCell>

        {['kcal', 'protein', 'carbohydrates', 'fat'].map((macro) => (
          <TableCell
            key={macro}
            align="right"
            onClick={handleMealToggle}
            sx={{
              cursor: 'pointer',
              color: MACRO_COLORS[macro].text,
              ...(macro !== 'kcal' && DESKTOP_ONLY_CELL),
            }}
          >
            {macros ? formatInput(macros[macro]) : '–'}
          </TableCell>
        ))}

        <TableCell align="right" onClick={handleAmountInputClick}>
          <TextField
            value={currentAmount}
            size="small"
            variant="outlined"
            onChange={handleMealAmountChange}
            onClick={handleAmountInputClick}
            slotProps={{
              htmlInput: {
                style: { width: 60 },
                type: 'number',
                min: 1,
                step: 1,
              },
            }}
          />
        </TableCell>
      </TableRow>

      <MealIngredientsTable
        isOpen={isIngredientsOpen}
        meal={meal}
        selectedMeal={selectedMeal}
        onIngredientAmountChange={handleMealIngredientChange}
      />
    </>
  );
}
