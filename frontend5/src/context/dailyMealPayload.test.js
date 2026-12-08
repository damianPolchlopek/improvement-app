import { describe, it, expect } from 'vitest';
import {
  mapMealMacrosByRecipeId,
  toDailyMealPayload,
  withIngredientAmount,
} from './dailyMealPayload';

const recipeIngredient = { id: 501, productId: 3, name: 'Płatki', amount: 50, unit: 'gram' };

describe('toDailyMealPayload', () => {
  it('recipe picked from the list is a new meal: no daily ids, recipe id kept', () => {
    const recipe = {
      id: 12,
      mealRecipeId: 12,
      name: 'Owsianka',
      kcal: 999,
      amount: 2,
      ingredients: [recipeIngredient],
    };

    expect(toDailyMealPayload(recipe)).toEqual({
      id: null,
      mealRecipeId: 12,
      name: 'Owsianka',
      portionMultiplier: 2,
      ingredients: [
        {
          id: null,
          productId: 3,
          name: 'Płatki',
          amount: 50,
          unit: 'gram',
          baseAmount: null,
          baseUnit: null,
        },
      ],
    });
  });

  it('saved meal of the edited day keeps its own ids', () => {
    const saved = {
      id: 900,
      dailyMealId: 900,
      mealRecipeId: 12,
      name: 'Owsianka',
      amount: 1.5,
      ingredients: [{ ...recipeIngredient, id: 7001 }],
    };

    const payload = toDailyMealPayload(saved);
    expect(payload.id).toBe(900);
    expect(payload.mealRecipeId).toBe(12);
    expect(payload.portionMultiplier).toBe(1.5);
    expect(payload.ingredients[0].id).toBe(7001);
  });

  it('meal without ingredients (sweets) sends an empty list and no macro', () => {
    const payload = toDailyMealPayload({ id: 40, mealRecipeId: 40, name: 'Czekolada', kcal: 250 });
    expect(payload.ingredients).toEqual([]);
    expect(payload).not.toHaveProperty('kcal');
    // amount: -1 z listy przepisów nie może dać ujemnej porcji
    expect(toDailyMealPayload({ mealRecipeId: 40, amount: -1 }).portionMultiplier).toBe(1);
  });
});

describe('base amount', () => {
  const spoons = {
    productId: 5,
    name: 'Olej',
    amount: 2,
    unit: 'łyżka',
    baseAmount: 20,
    baseUnit: 'ml',
  };

  it('is sent to the backend for macro calculation', () => {
    const payload = toDailyMealPayload({ mealRecipeId: 1, amount: 1, ingredients: [spoons] });
    expect(payload.ingredients[0]).toMatchObject({ amount: 2, baseAmount: 20, baseUnit: 'ml' });
  });

  it('scales with the edited display amount', () => {
    expect(withIngredientAmount(spoons, 3)).toMatchObject({ amount: 3, baseAmount: 30 });
  });

  it('stays empty for old data without base amount', () => {
    const legacy = { productId: 5, amount: 2, unit: 'gram' };
    expect(withIngredientAmount(legacy, 4)).toMatchObject({ amount: 4, baseAmount: undefined });
  });
});

describe('mapMealMacrosByRecipeId', () => {
  it('pairs backend results with meals by request order', () => {
    const meals = [{ mealRecipeId: 1 }, { mealRecipeId: 2 }];
    expect(mapMealMacrosByRecipeId(meals, [{ kcal: 100 }, { kcal: 250 }])).toEqual({
      1: { kcal: 100 },
      2: { kcal: 250 },
    });
  });
});
