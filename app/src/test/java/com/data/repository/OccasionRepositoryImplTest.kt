package com.data.repository

import com.domain.model.Occasion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OccasionRepositoryImplTest {

    private val dao = FakeOccasionDao()
    private val repository = OccasionRepositoryImpl(dao)

    private fun occasion(title: String) = Occasion(
        id = null,
        title = title,
        dateMillis = 1_700_000_000_000L,
        endDateMillis = null,
        emoji = "🎂"
    )

    @Test
    fun emptyListStaysEmptyAfterReading() = runBlocking {
        val first = repository.getAllOccasions().first()
        val second = repository.getAllOccasions().first()

        assertTrue(first.isEmpty())
        assertTrue(second.isEmpty())
        assertEquals(0, dao.upsertCount)
        assertTrue(dao.storedRows.isEmpty())
    }

    @Test
    fun insertThenDeleteReturnsToEmpty() = runBlocking {
        repository.upsertOccasion(occasion("Birthday"))

        val afterInsert = repository.getAllOccasions().first()
        assertEquals(1, afterInsert.size)
        assertEquals("Birthday", afterInsert.single().title)

        repository.deleteOccasion(afterInsert.single().id!!)

        val afterDelete = repository.getAllOccasions().first()
        assertTrue(afterDelete.isEmpty())
        assertEquals(1, dao.upsertCount)
        assertTrue(dao.storedRows.isEmpty())
    }
}
