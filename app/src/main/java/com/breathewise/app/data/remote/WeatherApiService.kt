package com.breathewise.app.data.remote

import com.breathewise.app.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getWeatherForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation,weather_code",
        @Query("hourly") hourly: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation_probability,precipitation,weather_code",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 2
    ): WeatherResponse
}
