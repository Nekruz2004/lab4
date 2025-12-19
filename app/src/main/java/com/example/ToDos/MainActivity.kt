package com.example.ToDos


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.example.ToDos.navigation.todoNavigationGraph
import com.example.ToDos.ui.screens.TodoListScreen
import com.example.ToDos.ui.theme.ToDosTheme
import java.io.File


class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val filesDir = this.filesDir
        val storageFile = File(filesDir, "todo_items.json")
        val fileStorage = FileStorage(storageFile)

        fileStorage.loadFromFile()

        setContent {
            ToDosTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "todo_list"
                ) {
                    todoNavigationGraph(
                        navController = navController,
                        fileStorage = fileStorage
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ToDosTheme {
        Greeting("Android")
    }
}