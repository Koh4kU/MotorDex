package com.example.motordex

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumScreen(
    album: Album,
    onVolverClick: () -> Unit,
    onCocheClick: (Card) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = album.name) },
                navigationIcon = {
                    IconButton(onClick = onVolverClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver al menú"
                        )
                    }
                }
            )
        }
    ) { paddingValores ->
        // Si el álbum está vacío, muestra un mensaje descriptivo
        if (album.list.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text(text = "Tu álbum está vacío.")
            }
        } else {
            // Rejilla de 2 columnas con scroll eficiente automático
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValores),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)

            ) {
                items(album.list) { carta ->
                    // 🌟 SOLUCIÓN: Envolvemos la carta en un Box interactivo
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // 🚀 Mandamos la carta concreta hacia atrás (MainActivity)
                                onCocheClick(carta)
                            }
                    ) {
                        CartaComponent(carta = carta)
                    }
                }
            }
        }
    }
}