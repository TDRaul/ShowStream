package com.raul.showstream

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.raul.showstream.presentation.SeriesDetailViewModel

@Composable
fun SeriesDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    detailViewModel: SeriesDetailViewModel = viewModel()
) {
    val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Volver")
        }

        if (uiState.isLoading) {
            CircularProgressIndicator()
            Text("Cargando información")
        } else {
            val series = uiState.series

            if (series == null) {
                Text(
                    uiState.errorMessage
                        ?: "No se ha encontrado la serie."
                )
            } else {
                Text(
                    text = series.name,
                    style = MaterialTheme.typography.headlineMedium
                )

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
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )

                Text("Géneros: ${series.genres}")
                Text("Estreno: ${series.premiered ?: "No disponible"}")
                Text("Puntuación: ${series.rating?.toString() ?: "Sin puntuación"}")
                Text("Estado: ${series.status ?: "No disponible"}")
                Text("Idioma: ${series.language ?: "No disponible"}")

                // Muestro el botón cuando existe una dirección web válida.
                val officialUrl = series.officialSite
                    ?.takeIf { it.isNotBlank() }

                val uri = officialUrl?.let { Uri.parse(it) }
                val isWebUrl = uri != null &&
                        (uri.scheme == "https" || uri.scheme == "http") &&
                        !uri.host.isNullOrBlank()

                if (isWebUrl) {
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, uri)

                            try {
                                context.startActivity(intent)
                            } catch (exception: ActivityNotFoundException) {
                                Toast.makeText(
                                    context,
                                    "No hay un navegador disponible.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    ) {
                        Text("Más info (sitio oficial)")
                    }
                }

                Text(
                    text = "Descripción",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(series.summary)
            }
        }
    }
}