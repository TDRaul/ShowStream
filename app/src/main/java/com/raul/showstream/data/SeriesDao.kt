package com.raul.showstream.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SeriesDao {

    @Query("SELECT * FROM series ORDER BY id")
    abstract fun observeSeries(): Flow<List<SeriesEntity>>

    @Query("SELECT * FROM series WHERE id = :id LIMIT 1")
    abstract fun observeSeriesById(id: Int): Flow<SeriesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertSeries(series: List<SeriesEntity>)

    @Query("DELETE FROM series")
    abstract suspend fun clearSeries()

    @Transaction
    open suspend fun replaceSeries(series: List<SeriesEntity>) {
        // Sustituyo el catálogo completo en una única operación.
        clearSeries()
        insertSeries(series)
    }
}