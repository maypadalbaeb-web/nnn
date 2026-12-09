package cz.nebezpecnelatky.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cz.nebezpecnelatky.data.LookupResult
import cz.nebezpecnelatky.data.Repository
import cz.nebezpecnelatky.data.SignEntity
import cz.nebezpecnelatky.data.SubstanceEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SubstanceView(
    val substance: SubstanceEntity,
    val signs: List<SignEntity>,
    val ghsSigns: List<SignEntity>
)

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data class Error(val message: String) : SearchUiState
    data class Result(
        val items: List<SubstanceView>,
        val notice: String?
    ) : SearchUiState
}

class SearchViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)

    /** Datum poslední aktualizace lokální databáze. */
    val datasetDate: String get() = repo.datasetDate

    val un = MutableStateFlow("")
    val kemler = MutableStateFlow("")
    val kemlerX = MutableStateFlow(false)
    private val _state = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val state: StateFlow<SearchUiState> = _state

    fun onUnChange(v: String) { un.value = v.filter(Char::isDigit).take(4) }
    fun onKemlerChange(v: String) { kemler.value = v.filter(Char::isDigit).take(3) }
    fun onKemlerX(v: Boolean) { kemlerX.value = v }

    fun clear() {
        un.value = ""
        kemler.value = ""
        kemlerX.value = false
        _state.value = SearchUiState.Idle
    }

    fun search() {
        val unText = un.value
        if (unText.length != 4) {
            _state.value = SearchUiState.Error("UN číslo musí mít přesně 4 číslice (např. 1203).")
            return
        }
        val kemlerDigits = kemler.value
        val kemlerFull = (if (kemlerX.value) "X" else "") + kemlerDigits
        if (kemlerDigits.isEmpty() && kemlerX.value) {
            _state.value = SearchUiState.Error("Zadejte číslice Kemlerova kódu spolu s písmenem X, např. X423.")
            return
        }
        if (kemlerDigits.isNotEmpty() && kemlerDigits.length < 2) {
            _state.value = SearchUiState.Error("Kemlerův kód má 2 až 3 číslice (např. 33, 268, 336).")
            return
        }

        viewModelScope.launch {
            val un = unText.toInt()
            when (val r = repo.lookup(un, kemlerFull.ifEmpty { null })) {
                is LookupResult.UnknownUn -> _state.value = SearchUiState.Error(
                    "UN ${r.un} není v databázi aplikace. Databáze není úplným výčtem všech látek v ADR – " +
                        "ověřte číslo v ADR nebo v bezpečnostním listu."
                )
                is LookupResult.KemlerMismatch -> _state.value = SearchUiState.Error(
                    "Kombinace UN ${r.un} a kódu $kemlerFull neodpovídá žádné látce v databázi. " +
                        "Pro toto UN číslo je v databázi uveden kód: ${r.knownKemlers.joinToString(", ")}."
                )
                is LookupResult.Found -> {
                    val views = r.items.map { s ->
                        val codes = s.labels.split(',').filter { it.isNotBlank() }.map { "ADR-$it" }
                        val ghs = s.ghsCodes?.split(',')?.map { it.trim() }?.filter { it.isNotBlank() }.orEmpty()
                        SubstanceView(
                            s,
                            repo.signsByCodes(codes).sortedBy { codes.indexOf(it.code) },
                            repo.signsByCodes(ghs).sortedBy { ghs.indexOf(it.code) }
                        )
                    }
                    val notice = buildList {
                        if (!r.kemlerWasChecked) add("Kemlerův kód nebyl zadán – nebyla ověřena shoda s UN číslem.")
                        if (views.size > 1) add(
                            "Pro zadané údaje existuje více možných výsledků. Rozhodující je údaj na oranžové tabuli " +
                                "nebo v přepravním dokladu."
                        )
                    }.joinToString("\n").ifEmpty { null }
                    _state.value = SearchUiState.Result(views, notice)
                }
            }
        }
    }
}
