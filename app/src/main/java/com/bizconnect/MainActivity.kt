package com.bizconnect

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bizconnect.ui.navigation.BizConnectNavHost
import com.bizconnect.ui.theme.ProvideAppLanguage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ProvideAppLanguage { BizConnectNavHost() } }
    }
}
