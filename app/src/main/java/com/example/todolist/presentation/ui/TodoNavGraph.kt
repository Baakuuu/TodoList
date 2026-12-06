package com.example.todolist.presentation.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolist.presentation.ui.screen.TodoDetailScreen
import com.example.todolist.presentation.ui.screen.TodoListScreen
import com.example.todolist.presentation.viewmodel.TodoViewModel

private object TodoRoutes {
    const val LIST = "todo_list"
    const val DETAIL = "todo_detail/{todoId}"
    const val ARG_TODO_ID = "todoId"

    fun detailRoute(todoId: Int): String = "todo_detail/$todoId"
}

@Composable
fun TodoNavGraph(
    viewModel: TodoViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = TodoRoutes.LIST,
        modifier = modifier
    ) {
        composable(route = TodoRoutes.LIST) {
            TodoListScreen(
                uiState = uiState,
                onToggleTodo = viewModel::toggleTodo,
                onTodoClick = { todoId ->
                    navController.navigate(TodoRoutes.detailRoute(todoId))
                }
            )
        }

        composable(
            route = TodoRoutes.DETAIL,
            arguments = listOf(
                navArgument(TodoRoutes.ARG_TODO_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getInt(TodoRoutes.ARG_TODO_ID) ?: -1
            val selectedTodo = uiState.todos.find { it.id == todoId }

            TodoDetailScreen(
                todo = selectedTodo,
                onToggleCompleted = viewModel::toggleTodo,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}