package cz.nebezpecnelatky.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.nebezpecnelatky.data.SubstanceEntity
import cz.nebezpecnelatky.domain.AdrClasses
import cz.nebezpecnelatky.domain.Kemler
import cz.nebezpecnelatky.ui.components.SignIcon
import cz.nebezpecnelatky.ui.viewmodel.SearchUiState
import cz.nebezpecnelatky.ui.viewmodel.SearchViewModel
import cz.nebezpecnelatky.ui.viewmodel.SubstanceView

@Composable
fun SearchScreen(vm: SearchViewModel = viewModel()) {
    val un by vm.un.collectAsState()
    val kemler by vm.kemler.collectAsState()
    val x by vm.kemlerX.collectAsState()
    val state by vm.state.collectAsState()
    val focus = LocalFocusManager.current

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Vyhledávání látek", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = un,
            onValueChange = vm::onUnChange,
            label = { Text("UN číslo (4 číslice)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = kemler,
            onValueChange = vm::onKemlerChange,
            label = { Text("Identifikační číslo nebezpečnosti (Kemlerův kód)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); vm.search() }),
            modifier = Modifier.fillMaxWidth()
        )
        FilterChip(
            selected = x,
            onClick = { vm.onKemlerX(!x) },
            label = { Text("Před kódem je písmeno X (nebezpečná reakce s vodou)") }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { focus.clearFocus(); vm.search() },
                modifier = Modifier.weight(1f)
            ) { Text("Vyhledat") }
            OutlinedButton(
                onClick = { focus.clearFocus(); vm.clear() },
                modifier = Modifier.weight(1f)
            ) { Text("Vymazat") }
        }

        when (val s = state) {
            SearchUiState.Idle -> Text(
                "Zadejte UN číslo z oranžové tabule (dolní číslo) a identifikační číslo nebezpečnosti (horní číslo).",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            is SearchUiState.Error -> Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    s.message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
            is SearchUiState.Result -> {
                if (s.notice != null) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f))) {
                        Text(
                            "⚠ " + s.notice,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                s.items.forEach { SubstanceResult(it) }
            }
        }
    }
}

@Composable
private fun SubstanceResult(view: SubstanceView) {
    val s: SubstanceEntity = view.substance
    val cls = AdrClasses.info(s.adrClass)
    val kemler = Kemler.decode(s.kemler)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Block("Látka") {
            Text(s.nameCs, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(s.nameEn, color = MaterialTheme.colorScheme.onSurfaceVariant)
            KeyValue("UN číslo", s.unNumber.toString())
            KeyValue("Kemlerův kód", s.kemler)
            KeyValue("Třída ADR", cls.name)
        }
        Block("Hlavní druh nebezpečí", accent = true) {
            Text(cls.mainHazard)
            kemler.lines.forEach { Text("• $it") }
        }
        if (!s.info.isNullOrBlank()) {
            Block("Doplňující informace") { Text(s.info) }
        }
        Block("Bezpečnostní značky") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                view.signs.forEach { sign ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.widthIn(max = 96.dp)) {
                        SignIcon(sign.code, 80.dp)
                        Text(
                            sign.international.substringBefore(" – "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Block("Hašení") {
            if (s.extinguishing.isNullOrBlank()) {
                Text(
                    "Ověřený údaj o hašení této látky není v aplikaci k dispozici. Aplikace způsob hašení " +
                        "nedoplňuje bez ověřeného zdroje. Postupujte podle bezpečnostního listu konkrétního " +
                        "výrobku, písemných pokynů podle ADR a pokynů velitele zásahu.",
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(s.extinguishing)
            }
            if (kemler.reactsWithWater) {
                Text(
                    "Vyplývá z kódu: písmeno X = látka nebezpečně reaguje s vodou. Vodu nepoužívat bez souhlasu odborníka.",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Block("Upozornění pro zasahující osoby") {
            Text("• Informace v aplikaci jsou orientační a nenahrazují oficiální dokumentaci pro zásah (písemné pokyny ADR, bezpečnostní list).")
            Text("• Při nehodě volejte tísňovou linku 112 nebo 150 a sdělte UN číslo a kód z oranžové tabule.")
            Text("• Záznam v databázi aplikace je třeba před odborným použitím ověřit proti aktuálnímu vydání ADR.")
        }
    }
}

@Composable
private fun KeyValue(key: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(key, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
    }
}

@Composable
private fun Block(title: String, accent: Boolean = false, content: @Composable () -> Unit) {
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
            content()
        }
    }
}
