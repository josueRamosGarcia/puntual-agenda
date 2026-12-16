package com.puntual.agenda.appointments.repository.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.puntual.agenda.appointments.entity.Appointment
import kotlinx.coroutines.flow.Flow

/** Consultas a la tabla de citas. Solo debe usarlo [RoomAppointmentRepository]. */
@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments WHERE status = 'PENDING' ORDER BY startAtMillis ASC")
    fun observePending(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE status = 'DONE' ORDER BY completedAtMillis DESC")
    fun observeDone(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    fun observeById(id: Int): Flow<Appointment?>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getById(id: Int): Appointment?

    @Query("SELECT * FROM appointments WHERE status = 'PENDING' ORDER BY startAtMillis ASC")
    suspend fun getPendingList(): List<Appointment>

    @Insert
    suspend fun insert(appointment: Appointment): Long

    @Update
    suspend fun update(appointment: Appointment)

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun deleteById(id: Int)
}
