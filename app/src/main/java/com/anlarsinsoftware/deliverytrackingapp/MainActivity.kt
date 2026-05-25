package com.anlarsinsoftware.deliverytrackingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.DeliveryTrackingAppTheme
import com.anlarsinsoftware.deliverytrackingapp.navigation.DeliveryTrackingNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeliveryTrackingRoot()
        }
    }
}

@Composable
private fun DeliveryTrackingRoot() {
    DeliveryTrackingAppTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            DeliveryTrackingNavHost()
        }
    }
}
