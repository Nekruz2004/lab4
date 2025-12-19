package com.example.ToDos.navigation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ToDos.FileStorage
import com.example.ToDos.ui.screens.TodoEditScreen
import com.example.ToDos.ui.screens.TodoListScreen

sealed class Screen(val route: String) {
    object TodoList : Screen("todo_list")
    object TodoEdit : Screen("todo_edit") {
        const val ARG_ITEM_ID = "itemId"
        fun createRoute(itemId: String?) = "todo_edit/${itemId ?: "new"}"
    }
}


fun NavGraphBuilder.todoNavigationGraph(
    navController: NavController,
    fileStorage: FileStorage
) {
    composable(Screen.TodoList.route) {
        val todoItemsState = remember { mutableStateOf(fileStorage.items) }
        TodoListScreen(
            todoItemsState = todoItemsState,
            onItemClick = { todoItem ->
                navController.navigate(Screen.TodoEdit.createRoute(todoItem.uid))
            },
            onAddNewItem = {
                navController.navigate(Screen.TodoEdit.createRoute(null))
            },
            onDeleteItem = { uid ->
                fileStorage.remove(uid)
                fileStorage.saveToFile()
                todoItemsState.value = fileStorage.items
            },
            onChangeStatusItem = { uid ->
                fileStorage.changeItemStatus(uid)
                fileStorage.saveToFile()
                todoItemsState.value = fileStorage.items
            }
        )
    }

    composable(
        route = "${Screen.TodoEdit.route}/{${Screen.TodoEdit.ARG_ITEM_ID}}",
        arguments = listOf(
            navArgument(Screen.TodoEdit.ARG_ITEM_ID) {
                type = NavType.StringType
                nullable = true
            }
        )
    ) { backStackEntry ->
        val itemId = backStackEntry.arguments?.getString(Screen.TodoEdit.ARG_ITEM_ID)
        val isNewItem = itemId == "new"

        TodoEditScreen(
            todoItem = if (isNewItem) {
                null
            } else {
                fileStorage.items.find { it.uid == itemId }
            },
            onSaveTodo = { todoItem ->
                if (isNewItem) {
                    fileStorage.add(todoItem)
                } else {

                    fileStorage.remove(itemId!!)
                    fileStorage.add(todoItem)
                }
                fileStorage.saveToFile()
                navController.popBackStack()
            },
            onBack = {
                navController.popBackStack()
            }
        )
    }
}