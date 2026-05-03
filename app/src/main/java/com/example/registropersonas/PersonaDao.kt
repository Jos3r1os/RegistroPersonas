package com.tuapp.registropersonas

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete

@Dao
interface PersonaDao {

    @Insert
    fun insertar(persona: Persona)

    @Query("SELECT * FROM personas")
    fun obtenerTodos(): List<Persona>

    @Delete
    fun eliminar(persona: Persona)
}