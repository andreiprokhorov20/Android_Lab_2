package com.example.lab_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab_2.ui.theme.Lab_2Theme
import com.example.lab_2.ui.theme.TodoEntity
import com.example.lab_2.ui.theme.TodoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab_2Theme {
                TodoApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(todoViewModel: TodoViewModel = viewModel()) {

    val items by todoViewModel.items.collectAsState()
    var inputText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Список задач на день (удачи:)") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ещё одна задача...") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (inputText.isNotBlank()) {
                        todoViewModel.addItem(inputText)
                        inputText = ""
                    }
                }) {
                    Text("Добавить (уверен?)")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(items, key = { it.id }) { item ->
                    TodoItemRow(
                        item = item,
                        onToggle = { todoViewModel.toggleItem(item) },
                        onDelete = { todoViewModel.deleteItem(item) },
                        onEdit = { newText -> todoViewModel.editItem(item, newText) }
                    )
                }
            }
        }
    }
}

@Composable
fun TodoItemRow(
    item: TodoEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onEdit: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editText by remember { mutableStateOf(item.text) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Редактировать задачу") },
            text = {
                TextField(
                    value = editText,
                    onValueChange = { editText = it }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editText.isNotBlank()) {
                        onEdit(editText)
                    }
                    showDialog = false
                }) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isDone,
            onCheckedChange = { onToggle() }
        )
        Text(
            text = item.text,
            modifier = Modifier
                .weight(1f)
                .clickable { showDialog = true },
            color = if (item.isDone) Color.Gray else Color.Unspecified,
            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
        )
        TextButton(onClick = onDelete) {
            Text("Удалить", color = Color.Red)
        }
    }
}