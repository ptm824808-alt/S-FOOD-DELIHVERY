package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.SFoodApp
import com.example.ui.SFoodAppViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Instantiate SFoodAppViewModel
    val viewModel = ViewModelProvider(this)[SFoodAppViewModel::class.java]

    setContent {
      MyApplicationTheme {
        SFoodApp(viewModel = viewModel)
      }
    }
  }
}
