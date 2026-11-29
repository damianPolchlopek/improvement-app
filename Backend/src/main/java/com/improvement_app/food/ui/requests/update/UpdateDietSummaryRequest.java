package com.improvement_app.food.ui.requests.update;

import com.improvement_app.food.domain.calculate.DayCalculateResult;
import com.improvement_app.food.domain.summary.DailyMeal;
import com.improvement_app.food.ui.requests.calculate.CalculateDietRequest;
import com.improvement_app.food.ui.requests.calculate.CalculateMealRequest;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.stream.IntStream;

public record UpdateDietSummaryRequest(
        @Min(value = 1, message = "Identyfikator podsumowania diety musi być większy niż 0")
        Long dietSummaryId,

        @NotNull(message = "Lista posiłków nie może być null")
        @NotEmpty(message = "Lista posiłków nie może być pusta")
        List<UpdateDailyMealRequest> meals
) {
        public CalculateDietRequest toCalculateDayRequest() {
                List<CalculateMealRequest> calculateMealRequests = meals.stream()
                        .map(UpdateDailyMealRequest::toCalculateMealRequest)
                        .toList();

                return new CalculateDietRequest(calculateMealRequests);
        }

        // Wynik przeliczenia ma posiłki w tej samej kolejności co `meals`
        public List<DailyMeal> toDailyMeals(DayCalculateResult calculateResult) {
                return IntStream.range(0, meals.size())
                        .mapToObj(i -> meals.get(i).toDailyMeal(calculateResult.meals().get(i)))
                        .toList();
        }
}
