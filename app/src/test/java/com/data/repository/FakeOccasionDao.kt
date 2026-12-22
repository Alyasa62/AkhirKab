package com.data.repository

import com.data.local.OccasionDao
import com.data.local.OccasionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeOccasionDao : OccasionDao {

    private val rows = MutableStateFlow<List<OccasionEntity>>(emptyList())
    private var nextId = 1

    var upsertCount = 0
        private set

    val storedRows: List<OccasionEntity> get() = rows.value

    override suspend fun upsertOccasion(occasion: OccasionEntity) {
        upsertCount++
        val row = if (occasion.id == 0) occasion.copy(id = nextId++) else occasion
        rows.value = rows.value.filterNot { it.id == row.id } + row
    }

    override suspend fun deleteOccasion(occasionId: Int) {
        rows.value = rows.value.filterNot { it.id == occasionId }
    }

    override fun getAllOccasions(): Flow<List<OccasionEntity>> =
        rows.map { list -> list.sortedByDescending { it.dateMillis } }

    override suspend fun getOccasionById(occasionId: Int): OccasionEntity? =
        rows.value.firstOrNull { it.id == occasionId }
}
