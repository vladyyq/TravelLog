package com.example.travellog

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.Looper
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.travellog.data.MemoryRecord
import com.example.travellog.data.TravelRepository
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.util.Locale

class AddMemoryActivity : AppCompatActivity() {
    private var tripId: Long = -1L
    private var photoPath: String? = null
    private lateinit var dateInput: TextInputEditText
    private lateinit var noteInput: TextInputEditText
    private lateinit var locationInput: TextInputEditText
    private lateinit var photoPreview: ImageView

    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            photoPath = result.data?.getStringExtra(CameraActivity.EXTRA_PHOTO_PATH)
            showPhoto()
        }
    }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) copySelectedPhoto(uri)
    }

    private val locationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            findCurrentLocation()
        } else {
            toast(R.string.location_permission_denied)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_memory)

        tripId = intent.getLongExtra(EXTRA_TRIP_ID, -1L)
        if (tripId <= 0L) {
            finish()
            return
        }

        findViewById<MaterialToolbar>(R.id.memory_toolbar).setNavigationOnClickListener { finish() }
        dateInput = findViewById(R.id.memory_date_input)
        noteInput = findViewById(R.id.memory_note_input)
        locationInput = findViewById(R.id.memory_location_input)
        photoPreview = findViewById(R.id.memory_photo_preview)

        dateInput.setText(LocalDate.now().toString())
        dateInput.isFocusable = false
        dateInput.setOnClickListener { showDatePicker(dateInput) }

        findViewById<MaterialButton>(R.id.take_photo_button).setOnClickListener {
            cameraLauncher.launch(Intent(this, CameraActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.choose_photo_button).setOnClickListener {
            galleryLauncher.launch(arrayOf("image/*"))
        }
        findViewById<MaterialButton>(R.id.current_location_button).setOnClickListener {
            requestCurrentLocation()
        }
        findViewById<MaterialButton>(R.id.save_memory_button).setOnClickListener {
            saveMemory()
        }
    }

    private fun showDatePicker(input: EditText) {
        val date = runCatching { LocalDate.parse(input.text.toString()) }.getOrElse { LocalDate.now() }
        DatePickerDialog(
            this,
            { _, year, month, day -> input.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)) },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth
        ).show()
    }

    private fun copySelectedPhoto(uri: Uri) {
        try {
            val file = createPhotoFile()
            contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: throw IllegalStateException("Image stream unavailable")
            photoPath = file.absolutePath
            showPhoto()
        } catch (_: Exception) {
            toast(R.string.photo_error)
        }
    }

    private fun createPhotoFile(): File {
        val directory = getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: File(filesDir, "pictures")
        if (!directory.exists()) directory.mkdirs()
        return File(directory, "IMG_${System.currentTimeMillis()}.jpg")
    }

    private fun showPhoto() {
        val path = photoPath
        if (path.isNullOrBlank()) {
            photoPreview.visibility = View.GONE
            return
        }
        val file = File(path)
        if (file.exists()) {
            photoPreview.setImageURI(Uri.fromFile(file))
            photoPreview.visibility = View.VISIBLE
        }
    }

    private fun requestCurrentLocation() {
        val fineGranted = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarseGranted = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            findCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun findCurrentLocation() {
        val manager = getSystemService(LOCATION_SERVICE) as LocationManager
        val provider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .firstOrNull { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        if (provider == null) {
            toast(R.string.location_unavailable)
            return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                manager.getCurrentLocation(provider, CancellationSignal(), mainExecutor) { location ->
                    applyLocation(location)
                }
            } else {
                manager.requestSingleUpdate(provider, object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        applyLocation(location)
                        manager.removeUpdates(this)
                    }

                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                    @Deprecated("Deprecated in Android")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                }, Looper.getMainLooper())
            }
        } catch (_: SecurityException) {
            toast(R.string.location_permission_denied)
        } catch (_: Exception) {
            toast(R.string.location_unavailable)
        }
    }

    private fun applyLocation(location: Location?) {
        if (location == null) {
            toast(R.string.location_unavailable)
            return
        }
        locationInput.setText(String.format(Locale.US, "%.6f, %.6f", location.latitude, location.longitude))
    }

    private fun saveMemory() {
        val note = noteInput.text?.toString()?.trim().orEmpty()
        val date = dateInput.text?.toString()?.trim().orEmpty()
        val location = locationInput.text?.toString()?.trim().orEmpty().ifBlank { null }
        if (note.isBlank()) {
            noteInput.error = getString(R.string.note_required)
            return
        }
        if (runCatching { LocalDate.parse(date) }.isFailure) {
            dateInput.error = getString(R.string.date_required)
            return
        }

        val memory = MemoryRecord(
            tripId = tripId,
            tripTitle = "",
            date = date,
            note = note,
            photoPath = photoPath,
            location = location
        )
        lifecycleScope.launch {
            try {
                TravelRepository(this@AddMemoryActivity).addMemory(memory)
                setResult(RESULT_OK)
                finish()
            } catch (_: Exception) {
                toast(R.string.save_error)
            }
        }
    }

    private fun toast(message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_TRIP_ID = "extra_trip_id"
    }
}
