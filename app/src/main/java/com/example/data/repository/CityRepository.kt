package com.example.data.repository

import com.example.data.local.dao.CityDao
import com.example.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

class CityRepository(private val cityDao: CityDao) {

    val allCities: Flow<List<CityEntity>> = cityDao.getAllCities()

    suspend fun insertCity(city: CityEntity): Long = cityDao.insertCity(city)

    suspend fun deleteCity(city: CityEntity) = cityDao.deleteCity(city)

    suspend fun deleteCityById(id: Long) = cityDao.deleteCityById(id)
}
