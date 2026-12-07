package com.improvement_app.food.ui.requests.create;

import com.improvement_app.food.domain.calculate.DayCalculateResult;
import com.improvement_app.food.domain.summary.DailyMeal;
import com.improvement_app.food.domain.summary.DietSummary;
import com.improvement_app.food.ui.requests.calculate.CalculateDietRequest;
import com.improvement_app.food.ui.requests.calculate.CalculateMealRequest;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

public record CreateDietSummaryRequest(
        @NotNull(message = "Lista posiłków nie może być null")
        @NotEmpty(message = "Lista posiłków nie może być pusta")
        List<CreateDailyMealRequest> meals,

        // Opcjonalna (yyyy-MM-dd); brak = dzisiaj
        @PastOrPresent(message = "Data nie może być z przyszłości")
        LocalDate date
) {
        // Wynik przeliczenia ma posiłki w tej samej kolejności co `meals`
        public DietSummary toDietSummary(DayCalculateResult calculateResult) {
                List<DailyMeal> dailyMeals = IntStream.range(0, meals.size())
                        .mapToObj(i -> meals.get(i).toDailyMeal(calculateResult.meals().get(i)))
                        .toList();

                return new DietSummary(
                        null,
                        calculateResult.kcal(),
                        calculateResult.protein(),
                        calculateResult.carbohydrates(),
                        calculateResult.fat(),
                        date != null ? date : LocalDate.now(),
                        dailyMeals
                );
        }

        public CalculateDietRequest toCalculateDayRequest() {
                List<CalculateMealRequest> calculateMealRequests = meals.stream()
                        .map(CreateDailyMealRequest::toCalculateMealRequest)
                        .toList();

                return new CalculateDietRequest(calculateMealRequests);
        }
}
