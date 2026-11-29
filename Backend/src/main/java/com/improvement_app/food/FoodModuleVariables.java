package com.improvement_app.food;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class FoodModuleVariables {
    public static final String SUFFIX = "_mutarexx";
    public static final String PRODUCTS_SHEET_NAME = "Products" + SUFFIX;
    public static final String RECIPES_SHEET_NAME = "Recipes" + SUFFIX;
    public static final String SWEETS_SHEET_NAME = "Sweets" + SUFFIX;
}
