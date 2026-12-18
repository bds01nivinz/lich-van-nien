package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        "SELECT * FROM tasks " +
            "WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay " +
            "ORDER BY isCompleted ASC, dateEpochDay ASC, hour ASC, minute ASC"
    )
    fun observeTasksInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<TaskEntity>>

    @Query(
        "SELECT * FROM tasks " +
            "WHERE isCompleted = 0 " +
            "ORDER BY dateEpochDay ASC, hour ASC, minute ASC"
    )
    fun observePendingTasks(): Flow<List<TaskEntity>>

    @Query(
        "SELECT * FROM tasks " +
            "WHERE isCompleted = 1 " +
            "ORDER BY completedAtMillis DESC, dateEpochDay DESC"
    )
    fun observeCompletedTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY dateEpochDay ASC, hour ASC, minute ASC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE isCompleted = 0")
    suspend fun getAllPendingTasksOnce(): List<TaskEntity>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksOnce(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Long): TaskEntity?

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun countTasks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Long)

    @Query(
        "UPDATE tasks SET isCompleted = :isCompleted, completedAtMillis = :completedAtMillis WHERE id = :id"
    )
    suspend fun setTaskCompleted(id: Long, isCompleted: Boolean, completedAtMillis: Long?)
}
