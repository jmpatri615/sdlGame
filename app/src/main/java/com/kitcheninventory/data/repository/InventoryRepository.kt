package com.kitcheninventory.data.repository

import com.kitcheninventory.data.local.dao.InventoryDao
import com.kitcheninventory.data.local.database.toDomain
import com.kitcheninventory.data.local.database.toEntity
import com.kitcheninventory.domain.model.InventoryItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryRepository @Inject constructor(
    private val inventoryDao: InventoryDao
) {
    fun getAllItems(): Flow<List<InventoryItem>> =
        inventoryDao.getAllItems().map { items -> items.map { it.toDomain() } }

    fun getItemsByLocation(location: String): Flow<List<InventoryItem>> =
        inventoryDao.getItemsByLocation(location).map { items -> items.map { it.toDomain() } }

    fun getItemsByCategory(category: String): Flow<List<InventoryItem>> =
        inventoryDao.getItemsByCategory(category).map { items -> items.map { it.toDomain() } }

    fun searchItems(query: String): Flow<List<InventoryItem>> =
        inventoryDao.searchItems(query).map { items -> items.map { it.toDomain() } }

    fun getExpiringItems(withinDays: Int = 3): Flow<List<InventoryItem>> {
        val targetDate = LocalDate.now().plusDays(withinDays.toLong()).toString()
        return inventoryDao.getExpiringItems(targetDate).map { items -> items.map { it.toDomain() } }
    }

    suspend fun getItemById(id: Long): InventoryItem? =
        inventoryDao.getItemById(id)?.toDomain()

    suspend fun addItem(item: InventoryItem): Long =
        inventoryDao.insertItem(item.toEntity())

    suspend fun addItems(items: List<InventoryItem>) =
        inventoryDao.insertItems(items.map { it.toEntity() })

    suspend fun updateItem(item: InventoryItem) =
        inventoryDao.updateItem(item.toEntity())

    suspend fun deleteItem(item: InventoryItem) =
        inventoryDao.deleteItem(item.toEntity())

    suspend fun deleteItemById(id: Long) =
        inventoryDao.deleteItemById(id)

    fun getItemCount(): Flow<Int> = inventoryDao.getItemCount()
}
