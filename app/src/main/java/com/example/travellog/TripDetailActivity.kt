package com.example.travellog

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.travellog.ui.TravelViewModel
import com.example.travellog.ui.adapters.MemoryAdapter
import com.example.travellog.utils.AppPreferences
import com.example.travellog.utils.DateFormatters
import com.example.travellog.weather.CurrentWeather
import com.example.travellog.weather.GeoLocation
import com.example.travellog.weather.GeocodingResponse
import com.example.travellog.weather.WeatherApiFactory
import com.example.travellog.weather.WeatherResponse
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Locale

class TripDetailActivity : AppCompatActivity() {
    private val viewModel: TravelViewModel by viewModels()
    private var tripId: Long = -1L
    private var weatherDestination: String? = null
    private lateinit var emptyState: View
    private lateinit var adapter: MemoryAdapter
    private lateinit var weatherProgress: ProgressBar
    private lateinit var weatherStatus: TextView
    private lateinit var weatherResult: View
    private lateinit var weatherTemperature: TextView
    private lateinit var weatherCondition: TextView
    private lateinit var weatherDetails: TextView
    private lateinit var weatherAttribution: TextView
    private lateinit var weatherLicense: TextView
    private lateinit var weatherRefresh: MaterialButton

    private val addMemoryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) viewModel.loadTrip(tripId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trip_detail)

        tripId = intent.getLongExtra(EXTRA_TRIP_ID, -1L)
        if (tripId <= 0L) {
            finish()
            return
        }

        findViewById<MaterialToolbar>(R.id.detail_toolbar).setNavigationOnClickListener { finish() }
        weatherProgress = findViewById(R.id.weather_progress)
        weatherStatus = findViewById(R.id.weather_status)
        weatherResult = findViewById(R.id.weather_result)
        weatherTemperature = findViewById(R.id.weather_temperature)
        weatherCondition = findViewById(R.id.weather_condition)
        weatherDetails = findViewById(R.id.weather_details)
        weatherAttribution = findViewById(R.id.weather_attribution)
        weatherLicense = findViewById(R.id.weather_license)
        weatherAttribution.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://open-meteo.com/")))
        }
        weatherLicense.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://creativecommons.org/licenses/by/4.0/")))
        }
        weatherRefresh = findViewById(R.id.weather_refresh_button)

        val recyclerView = findViewById<RecyclerView>(R.id.trip_memories_list)
        emptyState = findViewById(R.id.trip_memories_empty)
        adapter = MemoryAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        viewModel.selectedTrip.observe(this) { trip ->
            if (trip != null) {
                findViewById<TextView>(R.id.detail_trip_title).text = trip.title
                findViewById<TextView>(R.id.detail_trip_destination).text = trip.destination
                findViewById<TextView>(R.id.detail_trip_dates).text =
                    DateFormatters.range(this, trip.startDate, trip.endDate)
                weatherDestination = trip.destination
                loadWeather(trip.destination)
            }
        }
        viewModel.tripMemories.observe(this) { memories ->
            adapter.submitList(memories)
            emptyState.visibility = if (memories.isEmpty()) View.VISIBLE else View.GONE
        }

        weatherRefresh.setOnClickListener {
            weatherDestination?.let { loadWeather(it) }
        }

        findViewById<ExtendedFloatingActionButton>(R.id.add_memory_button).setOnClickListener {
            addMemoryLauncher.launch(
                Intent(this, AddMemoryActivity::class.java).putExtra(AddMemoryActivity.EXTRA_TRIP_ID, tripId)
            )
        }

        viewModel.loadTrip(tripId)
    }

    private fun loadWeather(destination: String) {
        weatherRefresh.isEnabled = false
        weatherProgress.visibility = View.VISIBLE
        weatherStatus.visibility = View.VISIBLE
        weatherStatus.text = getString(R.string.weather_loading)
        weatherResult.visibility = View.GONE

        val language = if (AppPreferences.language(this) == "en") "en" else "ru"
        WeatherApiFactory.geocodingApi.searchCity(destination, language = language)
            .enqueue(object : Callback<GeocodingResponse> {
                override fun onResponse(
                    call: Call<GeocodingResponse>,
                    response: Response<GeocodingResponse>
                ) {
                    if (isFinishing || isDestroyed) return
                    val location = response.body()?.results?.firstOrNull()
                    if (!response.isSuccessful || location == null) {
                        showWeatherError(R.string.weather_city_not_found)
                    } else {
                        loadForecast(location)
                    }
                }

                override fun onFailure(call: Call<GeocodingResponse>, error: Throwable) {
                    if (isFinishing || isDestroyed) return
                    showWeatherError(R.string.weather_connection_error)
                }
            })
    }

    private fun loadForecast(location: GeoLocation) {
        WeatherApiFactory.forecastApi.getCurrentWeather(
            latitude = location.latitude,
            longitude = location.longitude
        ).enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(
                call: Call<WeatherResponse>,
                response: Response<WeatherResponse>
            ) {
                if (isFinishing || isDestroyed) return
                val current = response.body()?.current
                if (!response.isSuccessful || current == null) {
                    showWeatherError(R.string.weather_connection_error)
                } else {
                    showWeather(location, current)
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, error: Throwable) {
                if (isFinishing || isDestroyed) return
                showWeatherError(R.string.weather_connection_error)
            }
        })
    }

    private fun showWeather(location: GeoLocation, weather: CurrentWeather) {
        weatherRefresh.isEnabled = true
        weatherProgress.visibility = View.GONE
        weatherStatus.visibility = View.VISIBLE
        weatherStatus.text = getString(R.string.weather_updated, location.name)
        weatherTemperature.text = getString(
            R.string.weather_temperature,
            String.format(Locale.getDefault(), "%.0f", weather.temperature)
        )
        weatherCondition.text = weatherDescription(weather.weatherCode)
        weatherDetails.text = getString(
            R.string.weather_details,
            weather.humidity,
            String.format(Locale.getDefault(), "%.0f", weather.windSpeed),
            String.format(Locale.getDefault(), "%.0f", weather.feelsLike)
        )
        weatherResult.visibility = View.VISIBLE
    }

    private fun showWeatherError(messageId: Int) {
        weatherRefresh.isEnabled = true
        weatherProgress.visibility = View.GONE
        weatherResult.visibility = View.GONE
        weatherStatus.visibility = View.VISIBLE
        weatherStatus.text = getString(messageId)
    }

    private fun weatherDescription(code: Int): String = getString(
        when (code) {
            0 -> R.string.weather_clear
            1 -> R.string.weather_mainly_clear
            2 -> R.string.weather_partly_cloudy
            3 -> R.string.weather_overcast
            45, 48 -> R.string.weather_fog
            51, 53, 55 -> R.string.weather_drizzle
            56, 57 -> R.string.weather_freezing_drizzle
            61, 63, 65 -> R.string.weather_rain
            66, 67 -> R.string.weather_freezing_rain
            71, 73, 75 -> R.string.weather_snow
            77 -> R.string.weather_snow_grains
            80, 81, 82 -> R.string.weather_showers
            85, 86 -> R.string.weather_snow_showers
            95, 96, 99 -> R.string.weather_thunderstorm
            else -> R.string.weather_unknown
        }
    )

    companion object {
        const val EXTRA_TRIP_ID = "extra_trip_id"
    }
}
