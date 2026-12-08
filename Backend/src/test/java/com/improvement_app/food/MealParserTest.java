package com.improvement_app.food;

import com.improvement_app.food.domain.enums.Unit;
import com.improvement_app.food.infrastructure.entity.meals.MealIngredientEntity;
import com.improvement_app.food.infrastructure.entity.meals.MealRecipeEntity;
import com.improvement_app.food.infrastructure.entity.meals.ProductEntity;
import com.improvement_app.food.infrastructure.googledrivefileparser.parsers.MealParser;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MealParserTest {

    private final MealParser parser = new MealParser();

    private final Map<Long, ProductEntity> products = Map.of(
            2007L, product(2007L, Unit.gram),
            3002L, product(3002L, Unit.ml),
            1002L, product(1002L, Unit.sztuk));

    @TempDir
    Path tempDir;

    @Test
    void readsBaseAmountAndUnitFromColumnsEAndF() throws IOException {
        File file = mealFile(sheet -> {
            header(sheet, 0, "# Główne składniki");
            ingredient(sheet, 1, 2007, "Płatki jaglane", 60, "g", null, null);
            ingredient(sheet, 2, 3002, "Olej", 2, "łyżka", 20.0, "ml");
            ingredient(sheet, 3, 1002, "Jajka", 2, "sztuk", null, null);
            Row withFormula = ingredient(sheet, 4, 3002, "Olej (formuła)", 1, "łyżeczka", null, "ml");
            withFormula.createCell(4).setCellFormula("C5*5");
        });

        MealRecipeEntity meal = parser.parseMealFile(file, products);
        List<MealIngredientEntity> ingredients = meal.getIngredients();

        assertThat(ingredients).hasSize(4);
        // g bez E–F: kopiowane z ilości wyświetlanej
        assertBase(ingredients.get(0), 60, Unit.gram);
        // łyżki: ilość bazowa z kolumn E–F
        assertThat(ingredients.get(1).getAmount()).isEqualTo(2);
        assertThat(ingredients.get(1).getUnit()).isEqualTo(Unit.łyżka);
        assertBase(ingredients.get(1), 20, Unit.ml);
        // sztuki = jednostka produktu: kopiowane z ilości wyświetlanej
        assertBase(ingredients.get(2), 2, Unit.sztuk);
        // formuła w kolumnie E: zapisany wynik
        assertBase(ingredients.get(3), 5, Unit.ml);
    }

    @Test
    void recipeWithUnknownProductIsRejected() throws IOException {
        File file = mealFile(sheet -> ingredient(sheet, 0, 9999, "Nieznany", 10, "g", null, null));

        assertThatThrownBy(() -> parser.parseMealFile(file, products))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("9999");
    }

    private static void assertBase(MealIngredientEntity ingredient, double baseAmount, Unit baseUnit) {
        assertThat(ingredient.getBaseAmount()).isEqualTo(baseAmount);
        assertThat(ingredient.getBaseUnit()).isEqualTo(baseUnit);
    }

    private File mealFile(java.util.function.Consumer<XSSFSheet> ingredientsWriter) throws IOException {
        File file = tempDir.resolve("meal.xlsx").toFile();
        try (XSSFWorkbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(file)) {
            XSSFSheet macro = wb.createSheet("Makro");
            Object[][] macroRows = {
                    {"nazwa", "Placek"}, {"kcal", 512.0}, {"białko", 23.9}, {"węglowodany", 65.2},
                    {"tłuszcz", 17.0}, {"Ilość porcji", 2.0}, {"url", "-"}, {"Typ", "Owsianka"},
                    {"Kategoria", "Śniadanie"}, {"id", 7.0}, {"Popularność", "Wysoka"}};
            for (int i = 0; i < macroRows.length; i++) {
                Row row = macro.createRow(i);
                row.createCell(0).setCellValue((String) macroRows[i][0]);
                if (macroRows[i][1] instanceof Double d) {
                    row.createCell(1).setCellValue(d);
                } else {
                    row.createCell(1).setCellValue((String) macroRows[i][1]);
                }
            }
            ingredientsWriter.accept(wb.createSheet("Składniki"));
            wb.createSheet("Przepis").createRow(0).createCell(0).setCellValue("Usmażyć");
            // Jak eksport z Google Sheets: formuły mają zapisany wynik
            wb.getCreationHelper().createFormulaEvaluator().evaluateAll();
            wb.write(out);
        }
        return file;
    }

    private static void header(XSSFSheet sheet, int rowIndex, String text) {
        sheet.createRow(rowIndex).createCell(1).setCellValue(text);
    }

    private static Row ingredient(XSSFSheet sheet, int rowIndex, long productId, String name, double amount,
                                  String unit, Double baseAmount, String baseUnit) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(productId);
        row.createCell(1).setCellValue(name);
        row.createCell(2).setCellValue(amount);
        row.createCell(3).setCellValue(unit);
        if (baseAmount != null) {
            row.createCell(4).setCellValue(baseAmount);
        }
        if (baseUnit != null) {
            row.createCell(5).setCellValue(baseUnit);
        }
        return row;
    }

    private static ProductEntity product(Long id, Unit unit) {
        ProductEntity product = new ProductEntity();
        product.setId(id);
        product.setName("p" + id);
        product.setAmount(unit == Unit.sztuk ? 1 : 100);
        product.setUnit(unit);
        return product;
    }
}
