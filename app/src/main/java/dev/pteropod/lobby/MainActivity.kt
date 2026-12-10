package dev.pteropod.lobby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var catalogOpen by rememberSaveable { mutableStateOf(false) }
            BackHandler(enabled = catalogOpen) { catalogOpen = false }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (catalogOpen) {
                        CatalogScreen()
                    } else {
                        LobbyScreen(onOpenCatalog = { catalogOpen = true })
                    }
                }
            }
        }
    }
}

@Composable
private fun LobbyScreen(onOpenCatalog: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.lobby_title), style = MaterialTheme.typography.headlineLarge)
        Button(onClick = onOpenCatalog) {
            Text(stringResource(R.string.catalog_title))
        }
    }
}

@Composable
private fun CatalogScreen() {
    var query by rememberSaveable { mutableStateOf("") }
    val cards = listOf(
        stringResource(R.string.forest_map_title) to R.string.forest_map_description,
        stringResource(R.string.sea_map_title) to R.string.sea_map_description,
        stringResource(R.string.compass_title) to R.string.compass_description,
    ).filter { (title, _) -> title.contains(query, ignoreCase = true) }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.catalog_title),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.semantics { heading() },
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.catalog_search)) },
            singleLine = true,
            trailingIcon = if (query.isNotEmpty()) {
                {
                    TextButton(onClick = { query = "" }) {
                        Text(stringResource(R.string.catalog_clear_search))
                    }
                }
            } else {
                null
            },
        )
        if (cards.isEmpty()) {
            Text(stringResource(R.string.catalog_empty))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cards, key = { (_, description) -> description }) { (title, description) ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(description),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
