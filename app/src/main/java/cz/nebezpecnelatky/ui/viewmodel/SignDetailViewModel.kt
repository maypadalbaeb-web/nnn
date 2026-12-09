package cz.nebezpecnelatky.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cz.nebezpecnelatky.data.Repository
import cz.nebezpecnelatky.data.SignEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SignDetailViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)
    private val _sign = MutableStateFlow<SignEntity?>(null)
    val sign: StateFlow<SignEntity?> = _sign

    fun load(code: String) {
        viewModelScope.launch {
            repo.ensureSeeded()
            _sign.value = repo.sign(code)
        }
    }
}
