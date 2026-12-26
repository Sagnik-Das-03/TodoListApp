package com.sd.todolistapp.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sd.todolistapp.database.TodoEntity
import com.sd.todolistapp.database.addDate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val todos by viewModel.todos.collectAsState()
    var editing by remember { mutableStateOf<TodoEntity?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun delete(todo: TodoEntity) {
        viewModel.deleteTodo(todo)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar("Deleted “${todo.title}”", "Undo", duration = SnackbarDuration.Long)
            if (result == SnackbarResult.ActionPerformed) viewModel.addTodo(todo)
        }
    }

    editing?.let { todo ->
        TodoDialog(todo, onDismiss = { editing = null }) {
            if (it.id == 0) viewModel.addTodo(it) else viewModel.updateTodo(it)
            editing = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { editing = TodoEntity(title = "", subTitle = "") },
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("New task", Modifier.padding(start = 8.dp), fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp, end = 20.dp,
                top = padding.calculateTopPadding() + 24.dp, bottom = padding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "header") { Header(done = todos.count { it.done }, total = todos.size) }
            if (todos.isEmpty()) item(key = "empty") { Empty() }
            items(todos.sortedWith(compareBy({ it.done }, { -it.added })), key = { it.id }) { todo ->
                TodoItem(
                    todo,
                    onDone = { viewModel.updateTodo(todo.copy(done = it)) },
                    onEdit = { editing = todo },
                    onDelete = { delete(todo) },
                    modifier = Modifier.animateItemPlacement()
                )
            }
        }
    }
}

@Composable
private fun Header(done: Int, total: Int) {
    val progress by animateFloatAsState(if (total == 0) 0f else done / total.toFloat())
    Column(Modifier.padding(bottom = 10.dp)) {
        Text("My tasks", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        if (total == 0) return@Column
        Text(
            if (done == total) "All done" else "$done of $total done",
            Modifier.padding(top = 4.dp, bottom = 12.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun Empty() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 140.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Nothing to do", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Tap New task to add one.", Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun TodoItem(
    todo: TodoEntity,
    onDone: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val circle by animateColorAsState(if (todo.done) colors.primary else Color.Transparent)
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .clickable(onClickLabel = "Edit", onClick = onEdit)
            .padding(start = 6.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .toggleable(todo.done, role = Role.Checkbox, onValueChange = onDone)
                .semantics { contentDescription = todo.title },
            Alignment.Center
        ) {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(circle)
                    .border(2.dp, if (todo.done) colors.primary else colors.outline, CircleShape),
                Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(todo.done, enter = scaleIn(), exit = scaleOut()) {
                    Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = colors.onPrimary)
                }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 6.dp)
        ) {
            Text(
                todo.title,
                color = if (todo.done) colors.onSurfaceVariant else colors.onSurface,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = if (todo.done) TextDecoration.LineThrough else null
            )
            if (todo.subTitle.isNotEmpty()) Text(todo.subTitle, color = colors.onSurfaceVariant, fontSize = 14.sp)
            Text(todo.addDate, Modifier.padding(top = 4.dp), color = colors.onSurfaceVariant, fontSize = 12.sp)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.Delete, contentDescription = "Delete ${todo.title}", tint = colors.onSurfaceVariant)
        }
    }
}
