package com.example.todolist.data

import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.repository.TodoRepository

class TodoRepositoryImpl(
    private val dataSource: TodoJsonDataSource
) : TodoRepository {

    override suspend fun getTodos(): List<TodoItem> {
        return dataSource.getTodos().map { it.toDomain() }
    }

    override suspend fun toggleTodo(id: Int) {
        dataSource.toggleTodo(id)
    }
}