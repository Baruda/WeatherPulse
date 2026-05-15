package com.francis.weatherpulse

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Paint
import android.location.Location as AndroidLocation
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

fun getBackgroundImageUrl(weatherData: WeatherData?): String {
    val defaultImage = "https://images.unsplash.com/photo-1530908295418-a12e326966ba"

    return when (weatherData?.weather?.firstOrNull()?.main) {
        "Clear" -> "https://images.unsplash.com/photo-1506748686214-e9df14d4d9d0"
        "Clouds" -> "https://images.unsplash.com/photo-1501630834273-4b5604d2ee31"
        "Rain" -> "https://images.unsplash.com/photo-1515694346937-94d85e41e622"
        "Thunderstorm" -> "https://images.unsplash.com/photo-1509316975850-ff9c5deb0cd9"
        else -> defaultImage
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = viewModel()
) {
    // Standard collectAsState helps the IDE resolve symbols more reliably during indexing glitches
    val weatherData by viewModel.weatherData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val imageUrl = getBackgroundImageUrl(weatherData)

    LaunchedEffect(Unit) {
        if (weatherData == null) { 
            viewModel.fetchWeatherData("Port Harcourt")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Background Image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopSection(viewModel = viewModel)
            Spacer(modifier = Modifier.height(32.dp))
            WeatherContent(
                weatherData = weatherData,
                isLoading = isLoading,
                error = error
            )
        }
    }
}

@Composable
private fun TopSection(viewModel: WeatherViewModel) {
    val context = LocalContext.current
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                getCurrentLocation(
                    context = context,
                    onLocationFetched = { lat, lon ->
                        viewModel.fetchWeatherDataByCoordinates(lat, lon)
                    },
                    onLocationError = { errorMessage ->
                        viewModel.setLocationError(errorMessage)
                    }
                )
            } else {
                viewModel.setLocationError("Location permission denied.")
            }
        }
    )

    TopSearchBar(
        onSearch = { newLoc -> viewModel.fetchWeatherData(newLoc) },
        onMyLocationClick = { locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
    )
}

@Composable
private fun TopSearchBar(
    onSearch: (String) -> Unit,
    onMyLocationClick: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Search location...", color = Color.White.copy(alpha = 0.7f)) },
            modifier = Modifier.weight(1f),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (text.isNotBlank()) {
                    onSearch(text)
                    focusManager.clearFocus()
                }
            })
        )
        IconButton(onClick = onMyLocationClick) {
            Icon(Icons.Default.LocationOn, contentDescription = "Get current location", tint = Color.White)
        }
        Button(
            onClick = {
                if (text.isNotBlank()) {
                    onSearch(text)
                    focusManager.clearFocus()
                }
            }
        ) {
            Text("Search")
        }
    }
}

@Composable
private fun WeatherContent(
    weatherData: WeatherData?,
    isLoading: Boolean,
    error: String?
) {
    when {
        isLoading -> {
            CircularProgressIndicator(color = Color.White)
        }
        error != null -> {
            Text(
                text = "Error: $error",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        }
        weatherData != null -> {
            WeatherDetailsColumn(data = weatherData)
        }
        else -> {
            Text("No weather data available.", color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun WeatherDetailsColumn(data: WeatherData) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CurrentWeatherInfo(data = data)
        Spacer(modifier = Modifier.height(32.dp))
        WeatherExtraDetails(data = data)
        Spacer(modifier = Modifier.height(32.dp))
        SunriseSunsetInfo(data = data)
    }
}

@SuppressLint("MissingPermission")
private fun getCurrentLocation(
    context: Context,
    onLocationFetched: (Double, Double) -> Unit,
    onLocationError: (String) -> Unit
) {
    LocationServices.getFusedLocationProviderClient(context.applicationContext)
        .lastLocation
        .addOnSuccessListener { location: AndroidLocation? ->
            if (location != null) {
                onLocationFetched(location.latitude, location.longitude)
            } else {
                onLocationError("Could not get location. Ensure GPS is enabled.")
            }
        }
        .addOnFailureListener { e ->
            onLocationError("Failed to get location: ${e.message}")
        }
}

@Composable
private fun CurrentWeatherInfo(data: WeatherData) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val iconCode = data.weather?.firstOrNull()?.icon ?: "01d"
        AsyncImage(
            model = "https://openweathermap.org/img/wn/$iconCode@4x.png",
            contentDescription = "Weather icon",
            modifier = Modifier.size(140.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(data.name ?: "Unknown", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("${data.main?.temp?.toInt() ?: "--"}°", fontSize = 80.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun WeatherExtraDetails(data: WeatherData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        val formattedTime = remember {
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        }
        WeatherDetailItem("TIME", formattedTime)
        WeatherDetailItem("HUMIDITY", "${data.main?.humidity ?: 0}%")
    }
}

@Composable
private fun WeatherDetailItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
private fun SunriseSunsetInfo(data: WeatherData) {
    val sunrise = data.sys?.sunrise ?: 0L
    val sunset = data.sys?.sunset ?: 0L
    if (sunrise <= 0 || sunset <= 0) return

    val sunriseStr = remember(sunrise) { formatTime(sunrise) }
    val sunsetStr = remember(sunset) { formatTime(sunset) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("SUNRISE & SUNSET", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(12.dp))
        SunriseSunsetChart(sunrise, sunset)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text("Sunrise", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                Text(sunriseStr, color = Color.White, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Sunset", fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                Text(sunsetStr, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatTime(seconds: Long): String {
    if (seconds <= 0) return "--:--"
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return sdf.format(Date(seconds * 1000))
}

@Composable
private fun SunriseSunsetChart(sunrise: Long, sunset: Long) {
    val density = LocalDensity.current
    Canvas(
        modifier = Modifier.fillMaxWidth().height(100.dp).padding(horizontal = 24.dp)
    ) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.7f
        val curveHeight = h * 0.4f

        val path = Path().apply {
            moveTo(0f, horizonY)
            cubicTo(w * 0.25f, horizonY - curveHeight, w * 0.75f, horizonY - curveHeight, w, horizonY)
        }

        drawPath(
            path = path, 
            color = Color.White.copy(alpha = 0.5f), 
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )
        
        drawLine(Color.White.copy(alpha = 0.3f), Offset(0f, horizonY), Offset(w, horizonY), 1.dp.toPx())

        val now = System.currentTimeMillis() / 1000L
        val dayLen = max(1L, sunset - sunrise)
        val progress = ((now - sunrise).toFloat() / dayLen.toFloat()).coerceIn(0f, 1f)

        val pm = PathMeasure()
        pm.setPath(path, false)
        val sunPos = pm.getPosition(pm.length * progress)

        drawCircle(Color(0xFFFFEB3B), 10.dp.toPx(), sunPos)
        drawCircle(Color(0xFFFFEB3B).copy(alpha = 0.3f), 18.dp.toPx(), sunPos)
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherScreenPreview() {
    WeatherScreen()
}
