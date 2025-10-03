package com.example.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weather.ui.theme.Blue1
import com.example.weather.ui.theme.DarkBlue
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun WeatherScreen() {
    val viewModel: WeatherViewModel = viewModel()
    val weatherData by viewModel.weatherData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var city by remember { mutableStateOf("") }
    val apiKey = Constant().apiKey

    // Location permission state
    val locationPermissionState = rememberPermissionState(android.Manifest.permission.ACCESS_FINE_LOCATION)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        } else {
            if (city.isEmpty()) {
                val location = getLastKnownLocation(context)
                location?.let { (lat, lon) ->
                    viewModel.fetchWeatherByLocation(lat, lon, apiKey)
                }
            }
        }
    }



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF8ABBE1), Color(0xFF3FA8C0))
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Text(
                text = "🌤 Weather App",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                placeholder = { Text("Enter city name", color = Color.Gray) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(25.dp)),
                shape = RoundedCornerShape(25.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = DarkBlue,
                    focusedTextColor = DarkBlue
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (city.isNotEmpty()) {
                        viewModel.fetchWeather(city, apiKey)
                    } else {
                        if (locationPermissionState.status.isGranted) {
                            scope.launch {
                                val location = getLastKnownLocation(context)
                                location?.let { (lat, lon) ->
                                    viewModel.fetchWeatherByLocation(lat, lon, apiKey)
                                }
                            }
                        } else {
                            locationPermissionState.launchPermissionRequest()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(Blue1),
                shape = RoundedCornerShape(25.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(4.dp, RoundedCornerShape(25.dp))
            ) {
                Text(
                    "Check Weather",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.padding(top = 20.dp))
            }

            weatherData?.let { data ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WeatherCard(
                            label = "City",
                            value = data.name,
                            icon = Icons.Default.Place,
                        )
                        WeatherCard(
                            label = "Temperature",
                            value = "${data.main.temp}°C",
                            icon = Icons.Default.Star,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        WeatherCard(
                            label = "Humidity",
                            value = "${data.main.humidity}%",
                            icon = Icons.Default.Warning,
                        )
                        WeatherCard(
                            label = "Description",
                            value = data.weather[0].description,
                            icon = Icons.Default.Info,
                        )
                    }
                }
            }

        }
    }
}
