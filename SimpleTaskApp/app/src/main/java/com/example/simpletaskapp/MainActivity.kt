package com.example.simpletaskapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Task(val id: Long, val title: String, val done: Boolean = false)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TaskApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("tasks", 0) }

    fun loadTasks(): List<Task> {
        val result = mutableListOf<Task>()
        val json = prefs.getString("items", "[]") ?: "[]"
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                result.add(Task(item.getLong("id"), item.getString("title"), item.getBoolean("done")))
            }
        } catch (_: Exception) { }
        return result
    }

    var tasks by remember { mutableStateOf(loadTasks()) }
    var newTask by remember { mutableStateOf("") }

    fun saveTasks(updated: List<Task>) {
        tasks = updated
        val array = JSONArray()
        updated.forEach {
            array.put(JSONObject().put("id", it.id).put("title", it.title).put("done", it.done))
        }
        prefs.edit().putString("items", array.toString()).apply()
    }

    val completed = tasks.count { it.done }

    MaterialTheme(colorScheme = lightColorScheme()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("My Tasks", fontWeight = FontWeight.Bold)
                            Text(
                                "$completed of ${tasks.size} completed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newTask,
                        onValueChange = { newTask = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Add a task...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = {
                            val title = newTask.trim()
                            if (title.isNotEmpty()) {
                                saveTasks(tasks + Task(System.currentTimeMillis(), title))
                                newTask = ""
                            }
                        },
                        enabled = newTask.isNotBlank()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add task")
                    }
                }

                Spacer(Modifier.height(18.dp))

                if (tasks.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Nothing on your list yet", style = MaterialTheme.typography.titleMedium)
                            Text("Add a task above to get started.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(tasks, key = { it.id }) { task ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = task.done,
                                        onCheckedChange = { checked ->
                                            saveTasks(tasks.map {
                                                if (it.id == task.id) it.copy(done = checked) else it
                                            })
                                        }
                                    )
                                    Text(
                                        task.title,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (task.done)
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    IconButton(onClick = {
                                        saveTasks(tasks.filterNot { it.id == task.id })
                                    }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete task",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
