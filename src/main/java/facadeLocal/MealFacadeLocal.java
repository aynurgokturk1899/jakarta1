package facadeLocal;

import entity.MealSchedule;
import java.util.List;

public interface MealFacadeLocal {
    void addMeal(MealSchedule meal);
    void deleteMeal(Long mealId);
    void updateMeal(MealSchedule meal);
    List<MealSchedule> getAllPatientMeals(Long patientId);
    List<MealSchedule> getDailyMeals(Long patientId, String day);
}


