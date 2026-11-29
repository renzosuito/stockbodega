package com.example.stockbodega

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.stockbodega.ui.navigation.StockBodegaApp
import com.example.stockbodega.ui.theme.StockBodegaTheme

// EXPO: Es la única Activity de la app (la "puerta de entrada"). Todo lo demás son
// pantallas Compose que se cambian con el NavController, sin crear más Activities.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StockBodegaTheme {
                StockBodegaApp()
            }
        }
    }
}