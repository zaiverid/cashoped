package com.cashoped.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cashoped.model.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE isAvailable = 1 ORDER BY isPopular DESC, price ASC")
    fun observeAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE brand = :brand AND isAvailable = 1 ORDER BY price ASC")
    fun observeByBrand(brand: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE category = :category AND isAvailable = 1 ORDER BY price ASC")
    fun observeByCategory(category: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isPopular = 1 AND isAvailable = 1 LIMIT 10")
    fun observePopular(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE isNew = 1 AND isAvailable = 1 LIMIT 10")
    fun observeNewArrivals(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<Product>)

    @Query("DELETE FROM products")
    suspend fun clear()
}
