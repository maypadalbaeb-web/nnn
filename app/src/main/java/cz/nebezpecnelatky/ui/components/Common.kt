package cz.nebezpecnelatky.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cz.nebezpecnelatky.data.SubstanceEntity

const val DISCLAIMER_TEXT =
    "Aplikace slouží pouze jako informační a vzdělávací pomůcka. Informace nenahrazují oficiální postupy zásahu " +
        "ani pokyny odborných složek. V případě skutečné mimořádné události volejte 112, dodržujte pokyny hasičů " +
        "a nepokoušejte se samostatně zasahovat proti nebezpečným látkám bez odpovídajícího výcviku a vybavení."

const val NO_DATA_TEXT = "Informace nejsou dostupné nebo vyžadují ověření."

@Composable
fun DisclaimerCard(modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "Důležité upozornění",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                DISCLAIMER_TEXT,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}

/**
 * Fotografie látky z přibalených assets (vyžaduje uvedení autora a licence).
 * Pokud fotografie není k dispozici, zobrazí se neutrální náhradní pole – nikdy fotografie jiné látky.
 */
@Composable
fun SubstancePhoto(s: SubstanceEntity) {
    val context = LocalContext.current
    val bitmap = remember(s.photoAsset) {
        s.photoAsset?.let { path ->
            runCatching { context.assets.open(path).use { BitmapFactory.decodeStream(it) } }.getOrNull()
        }
    }
    var big by remember { mutableStateOf(false) }

    if (bitmap == null) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(96.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Fotografie této látky není k dispozici.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = s.nameCs,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable { big = true }
            )
            Text(
                listOfNotNull(s.photoCredit, s.photoLicense).joinToString(" • ").ifEmpty { "Autor neuveden" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (big) {
            AlertDialog(
                onDismissRequest = { big = false },
                confirmButton = { TextButton(onClick = { big = false }) { Text("Zavřít") } },
                text = {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = s.nameCs,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            )
        }
    }
}
