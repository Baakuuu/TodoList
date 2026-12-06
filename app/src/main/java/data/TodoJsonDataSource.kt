package com.example.todolist.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener

class TodoJsonDataSource(
    private val context: Context,
    private val fileName: String = "todos.json"
) {
    private var cachedDtos: MutableList<TodoItemDto>? = null

    fun getTodos(): List<TodoItemDto> {
        cachedDtos?.let { return it.toList() }

        val jsonText = runCatching {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        }.getOrNull()

        val loaded = if (jsonText.isNullOrBlank()) {
            defaultTodos().toMutableList()
        } else {
            runCatching { parseTodos(jsonText) }
                .getOrElse { defaultTodos() }
                .toMutableList()
        }

        cachedDtos = loaded
        return loaded.toList()
    }

    fun toggleTodo(id: Int) {
        val current = getTodos().toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            val item = current[index]
            current[index] = item.copy(isCompleted = !item.isCompleted)
            cachedDtos = current
        }
    }

    private fun parseTodos(rawJson: String): List<TodoItemDto> {
        val parsed = JSONTokener(rawJson).nextValue()
        val array = when (parsed) {
            is JSONArray -> parsed
            is JSONObject -> JSONArray().put(parsed)
            else -> return emptyList()
        }

        val result = mutableListOf<TodoItemDto>()
        for (i in 0 until array.length()) {
            val obj: JSONObject = array.optJSONObject(i) ?: continue
            val id = obj.optInt("id", i + 1)
            val title = obj.optString("title", "").trim()
            if (title.isEmpty()) continue
            val description = obj.optString("description", "")
            val isCompleted = obj.optBoolean("isCompleted", false)
            result.add(
                TodoItemDto(
                    id = id,
                    title = title,
                    description = description,
                    isCompleted = isCompleted
                )
            )
        }
        return result
    }

    private fun defaultTodos(): List<TodoItemDto> = listOf(
        TodoItemDto(
            id = 1,
            title = "Проверить архитектуру проекта",
            description = "Убедиться, что слои data, domain и presentation разделены",
            isCompleted = true
        ),
        TodoItemDto(
            id = 2,
            title = "Настроить навигацию",
            description = "Связать список задач и экран деталей",
            isCompleted = false
        ),
        TodoItemDto(
            id = 3,
            title = "Запустить сборку в Android Studio",
            description = "Проверить работу экрана и переключение статуса",
            isCompleted = false
        )
    )
}