package com.example.bonapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.bonapp.ui.BonAppRoot
import com.example.bonapp.ui.BonAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BonAppTheme { BonAppRoot() } }
    }
}
