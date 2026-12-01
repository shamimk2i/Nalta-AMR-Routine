package com.example.data

import com.example.model.RoutineEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoutineRepository(private val dao: RoutineDao) {

    val allEntries: Flow<List<RoutineEntry>> = dao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        if (dao.count() == 0) {
            val defaults = InitialRoutineSeed.buildDefaultEntries()
            dao.upsertAll(defaults.map { RoutineEntryEntity.fromDomain(it) })
        }
    }

    suspend fun getAllOnce(): List<RoutineEntry> {
        ensureSeeded()
        return dao.getAllOnce().map { it.toDomain() }
    }

    suspend fun upsert(entry: RoutineEntry) {
        dao.upsert(RoutineEntryEntity.fromDomain(entry))
    }

    suspend fun deleteById(id: String) {
        dao.deleteById(id)
    }

    suspend fun replaceAll(entries: List<RoutineEntry>) {
        dao.deleteAll()
        dao.upsertAll(entries.map { RoutineEntryEntity.fromDomain(it) })
    }

    suspend fun resetToOfficialSeed() {
        val defaults = InitialRoutineSeed.buildDefaultEntries()
        dao.deleteAll()
        dao.upsertAll(defaults.map { RoutineEntryEntity.fromDomain(it) })
    }
}
