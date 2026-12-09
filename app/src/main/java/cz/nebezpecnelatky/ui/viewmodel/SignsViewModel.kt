package cz.nebezpecnelatky.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cz.nebezpecnelatky.data.Repository
import cz.nebezpecnelatky.data.SignEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.Normalizer

private fun String.normalized(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

class SignsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)

    val query = MutableStateFlow("")
    val category = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch { repo.ensureSeeded() }
    }

    val signs: StateFlow<List<SignEntity>> =
        combine(repo.signs, query, category) { all, q, cat ->
            val nq = q.trim().normalized()
            all.filter { s ->
                (cat == null || s.category == cat) &&
                    (nq.isEmpty() ||
                        s.nameCs.normalized().contains(nq) ||
                        s.code.normalized().contains(nq) ||
                        s.international.normalized().contains(nq))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
