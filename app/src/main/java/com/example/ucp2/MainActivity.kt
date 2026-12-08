package com.example.ucp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2.ui.navigation.TernakNavGraph
import com.example.ucp2.ui.theme.Ucp2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as TernakKuApp).container
        setContent {
            Ucp2Theme {
                TernakNavGraph(container = container)
            }
        }
    }
}
