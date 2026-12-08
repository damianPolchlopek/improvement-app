package com.improvement_app.food.infrastructure.entity.summary;

import com.improvement_app.food.domain.enums.Unit;
import com.improvement_app.food.infrastructure.entity.meals.ProductEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;

@Audited
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "daily_meal_ingredient", schema = "food")
public class DailyMealIngredientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_meal_id")
    private DailyMealEntity dailyMeal;

    private String name;
    private double amount;
    @Enumerated(EnumType.STRING)
    private Unit unit;

    // Ilość w jednostce produktu (gram / ml / sztuk) do liczenia makro; null w starych danych
    private Double baseAmount;
    @Enumerated(EnumType.STRING)
    private Unit baseUnit;

    public DailyMealIngredientEntity(Long id, String name, double amount, Unit unit,
                                     Double baseAmount, Unit baseUnit) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.unit = unit;
        this.baseAmount = baseAmount;
        this.baseUnit = baseUnit;
    }
}
