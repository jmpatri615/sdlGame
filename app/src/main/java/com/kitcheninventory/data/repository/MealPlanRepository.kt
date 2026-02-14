package com.kitcheninventory.data.repository

import com.kitcheninventory.data.local.dao.MealPlanDao
import com.kitcheninventory.data.local.database.toDomain
import com.kitcheninventory.data.local.database.toEntity
import com.kitcheninventory.domain.model.MealPlan
import com.kitcheninventory.domain.model.WeeklyMealPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealPlanRepository @Inject constructor(
    private val mealPlanDao: MealPlanDao
) {
    fun getAllMealPlans(): Flow<List<MealPlan>> =
        mealPlanDao.getAllMealPlans().map { plans -> plans.map { it.toDomain() } }

    fun getMealPlansForWeek(startDate: LocalDate): Flow<WeeklyMealPlan> {
        val endDate = startDate.plusDays(6)
        return mealPlanDao.getMealPlansForDateRange(startDate.toString(), endDate.toString())
            .map { plans ->
                val domainPlans = plans.map { it.toDomain() }
                WeeklyMealPlan(
                    startDate = startDate,
                    endDate = endDate,
                    meals = domainPlans.groupBy { it.date }
                )
            }
    }

    fun getMealPlansForDate(date: LocalDate): Flow<List<MealPlan>> =
        mealPlanDao.getMealPlansForDate(date.toString()).map { plans -> plans.map { it.toDomain() } }

    suspend fun getMealPlanById(id: Long): MealPlan? =
        mealPlanDao.getMealPlanById(id)?.toDomain()

    suspend fun addMealPlan(mealPlan: MealPlan): Long =
        mealPlanDao.insertMealPlan(mealPlan.toEntity())

    suspend fun addMealPlans(mealPlans: List<MealPlan>) =
        mealPlanDao.insertMealPlans(mealPlans.map { it.toEntity() })

    suspend fun updateMealPlan(mealPlan: MealPlan) =
        mealPlanDao.updateMealPlan(mealPlan.toEntity())

    suspend fun toggleCompleted(mealPlan: MealPlan) =
        mealPlanDao.updateMealPlan(mealPlan.copy(isCompleted = !mealPlan.isCompleted).toEntity())

    suspend fun deleteMealPlan(mealPlan: MealPlan) =
        mealPlanDao.deleteMealPlan(mealPlan.toEntity())

    suspend fun clearWeek(startDate: LocalDate) {
        val endDate = startDate.plusDays(6)
        mealPlanDao.deleteMealPlansForDateRange(startDate.toString(), endDate.toString())
    }
}
