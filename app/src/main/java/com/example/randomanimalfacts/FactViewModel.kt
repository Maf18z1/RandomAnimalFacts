package com.example.randomanimalfacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed class FactUiState {
    object Initial : FactUiState()
    object Loading : FactUiState()
    data class Success(val fact: String) : FactUiState()
}

class FactViewModel : ViewModel() {

    private val _factState = MutableStateFlow<FactUiState>(FactUiState.Initial)
    val factState: StateFlow<FactUiState> = _factState.asStateFlow()

    private var currentJob: kotlinx.coroutines.Job? = null

    private val facts = listOf(
        "Сердце синего кита весит около 600 кг и является самым большим среди всех животных.",
        "Муравьи никогда не спят, но отдыхают, периодически замирая на несколько минут.",
        "Слоны — единственные млекопитающие, которые не умеют прыгать.",
        "У кошек 32 мышцы в каждом ухе, что позволяет им поворачивать уши на 180 градусов.",
        "Колибри — единственные птицы, способные летать задом наперед.",
        "Дельфины спят с одним открытым глазом, так как одно полушарие мозга всегда бодрствует.",
        "Осьминоги имеют три сердца: два качают кровь к жабрам, а одно — к остальным органам.",
        "Панды проводят около 14 часов в день за едой, поедая до 40 кг бамбука.",
        "Лошади могут спать как стоя, так и лёжа.",
        "Белые медведи имеют чёрную кожу под белым мехом, что помогает им сохранять тепло.",
        "Жирафы спят всего около 30 минут в день, и то небольшими промежутками по 5 минут.",
        "У улиток около 25 000 зубов, расположенных на языке.",
        "Вомбаты испражняются кубиками, чтобы метить территорию без риска скатывания.",
        "Креветки-богомолы могут наносить удары с силой пули 22-го калибра.",
        "Ленивцы могут задерживать дыхание дольше, чем дельфины — до 40 минут под водой."
    )

    fun getRandomFact() = flow {
        delay(Random.nextLong(1500, 3000))
        emit(facts.random())
    }

    fun loadFact() {
        currentJob?.cancel()
        _factState.update { FactUiState.Loading }
        currentJob = viewModelScope.launch {
            try {
                getRandomFact().collect { fact ->
                    _factState.update { FactUiState.Success(fact) }
                }
            } catch (e: Exception) {
                _factState.update { FactUiState.Initial }
            }
        }
    }
}