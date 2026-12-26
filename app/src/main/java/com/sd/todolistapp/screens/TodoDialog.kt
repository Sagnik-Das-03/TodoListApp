package com.sd.todolistapp.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.sd.todolistapp.database.TodoEntity

/** Adds a task, or edits one that is already saved. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoDialog(todo: TodoEntity, onDismiss: () -> Unit, onSave: (TodoEntity) -> Unit) {
    var title by remember { mutableStateOf(todo.title) }
    var note by remember { mutableStateOf(todo.subTitle) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val sentences = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (todo.id == 0) "New task" else "Edit task", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    title, { title = it },
                    Modifier
                        .fillMaxWidth()
                        .focusRequester(focus),
                    label = { Text("Task") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = sentences
                )
                OutlinedTextField(
                    note, { note = it },
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    label = { Text("Note (optional)") },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = sentences
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(todo.copy(title = title.trim(), subTitle = note.trim())) },
                enabled = title.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
