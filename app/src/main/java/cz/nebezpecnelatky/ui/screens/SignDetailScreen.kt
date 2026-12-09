package cz.nebezpecnelatky.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.nebezpecnelatky.ui.components.SignIcon
import cz.nebezpecnelatky.ui.viewmodel.SignDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignDetailScreen(code: String, onBack: () -> Unit, vm: SignDetailViewModel = viewModel()) {
    LaunchedEffect(code) { vm.load(code) }
    val sign by vm.sign.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(sign?.international?.substringBefore(" – ") ?: "Značka") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zpět")
                    }
                }
            )
        }
    ) { padding ->
        val s = sign
        if (s == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Načítání…")
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SignIcon(s.code, 160.dp)
                }
                Text(
                    s.nameCs,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Mezinárodní označení: ${s.international}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                InfoBlock("Co značka znamená", s.meaning)
                InfoBlock("Jaké nebezpečí představuje", s.hazard, accent = true)
                InfoBlock("Kde se s ní setkáme", s.whereFound)
                InfoBlock("Bezpečnostní opatření", s.precautions)
                Text(
                    "Texty o značkách jsou obecné a zatím bez odkazů na zdroje. Grafika značek je schematická " +
                        "(nejde o oficiální symboly UNECE).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                cz.nebezpecnelatky.ui.components.DisclaimerCard()
            }
        }
    }
}

@Composable
fun InfoBlock(title: String, body: String, accent: Boolean = false) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (accent) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (accent) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.secondary
            )
            Text(
                body,
                style = MaterialTheme.typography.bodyLarge,
                color = if (accent) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
