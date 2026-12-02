package com.example.weatherapp.UILayer.weather

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun WeatherCard(
    uiState: WeatherUiState,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Weather",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Weather")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                when (uiState) {
                    is WeatherUiState.Idle -> {
                        Text("Select a city or map location to view weather.")
                    }
                    is WeatherUiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                        Text("Fetching weather information...")
                    }
                    is WeatherUiState.Error -> {
                        Text(
                            text = uiState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    is WeatherUiState.Success -> {
                        val weather = uiState.weather
                        val main = weather.main
                        val condition = weather.weather?.firstOrNull()
                        val iconUrl = condition?.icon?.let { "https://openweathermap.org/img/wn/$it@2x.png" }

                        Text(
                            text = uiState.locationTitle + if (!weather.sys?.country.isNullOrBlank()) ", ${weather.sys?.country}" else "",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (iconUrl != null) {
                                AsyncImage(
                                    model = iconUrl,
                                    contentDescription = condition?.description,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${main?.temp?.toInt() ?: 0}°C",
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = condition?.description?.replaceFirstChar { it.uppercase() } ?: "",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(12.dp))

                        // Details grid/rows
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            WeatherDetailItem(label = "Feels Like", value = "${main?.feelsLike?.toInt() ?: 0}°C")
                            WeatherDetailItem(label = "Humidity", value = "${main?.humidity ?: 0}%")
                            WeatherDetailItem(label = "Wind", value = "${weather.wind?.speed ?: 0.0} m/s")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            WeatherDetailItem(label = "Min / Max", value = "${main?.tempMin?.toInt() ?: 0}° / ${main?.tempMax?.toInt() ?: 0}°C")
                            WeatherDetailItem(label = "Pressure", value = "${main?.pressure ?: 0} hPa")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherDetailItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
