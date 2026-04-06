package com.example.lab_2.ui.theme

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = TodoDatabase.getDatabase(application).todoDao()

    val items = dao.getAllItems().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addItem(text: String) {
        viewModelScope.launch {
            dao.insert(TodoEntity(text = text))
        }
    }

    fun toggleItem(item: TodoEntity) {
        viewModelScope.launch {
            dao.update(item.copy(isDone = !item.isDone))
        }
    }

    fun editItem(item: TodoEntity, newText: String) {
        viewModelScope.launch {
            dao.update(item.copy(text = newText))
        }
    }

    fun deleteItem(item: TodoEntity) {
        viewModelScope.launch {
            dao.delete(item)
        }
    }
}