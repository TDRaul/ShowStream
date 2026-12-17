package com.raul.showstream

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.raul.showstream.presentation.SeriesViewModel
import androidx.compose.ui.semantics.Role

@Composable
fun SeriesListScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit,
    onSeriesClick: (Int) -> Unit,
    seriesViewModel: SeriesViewModel = viewModel()
) {
    val uiState by seriesViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.loggedOut) {
        if (uiState.loggedOut) {
            onLogout()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ShowStream",
                style = MaterialTheme.typography.headlineSmall
            )

            TextButton(
                onClick = { seriesViewModel.logout() },
                enabled = !uiState.isLoggingOut
            ) {
                Text(
                    if (uiState.isLoggingOut) "Cerrando..."
                    else "Cerrar sesión"
                )
            }
        }

        if (uiState.series.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .semantics {
                        liveRegion = LiveRegionMode.Polite
                    },
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator()
                    Text(
                        text = "Cargando series",
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else if (uiState.errorMessage != null) {
                    Text(uiState.errorMessage ?: "")

                    Button(
                        onClick = { seriesViewModel.refresh() },
                        enabled = !uiState.isLoggingOut
                    ) {
                        Text("Reintentar")
                    }
                } else {
                    Text("No hay series disponibles")
                }
            }
        } else {
            if (uiState.isLoading) {
                Row(
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .semantics {
                            liveRegion = LiveRegionMode.Polite
                        },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp)
                    )
                    Text("Actualizando series")
                }
            }

            uiState.errorMessage?.let { message ->
                Column(
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    }
                ) {
                    Text(message)
                    Text("Se muestra el catálogo guardado.")

                    TextButton(
                        onClick = { seriesViewModel.refresh() },
                        enabled = !uiState.isLoggingOut
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = uiState.series,
                    key = { series -> series.id }
                ) { series ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                enabled = !uiState.isLoggingOut,
                                role = Role.Button,
                                onClickLabel = "Abrir detalle"
                            ) {
                                onSeriesClick(series.id)
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = series.imageUrl,
                            contentDescription = "Póster de ${series.name}",
                            placeholder = painterResource(
                                android.R.drawable.ic_menu_gallery
                            ),
                            error = painterResource(
                                android.R.drawable.ic_menu_gallery
                            ),
                            fallback = painterResource(
                                android.R.drawable.ic_menu_gallery
                            ),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 70.dp, height = 100.dp)
                        )

                        Text(
                            text = series.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    HorizontalDivider()
                }
            }
        }
    }
}