package com.smakolyky

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smakolyky.navigation.BOTTOM_NAV_ROUTES
import com.smakolyky.navigation.NavGraph
import com.smakolyky.ui.components.BottomNavBar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val localNetworkPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestLocalNetworkAccess()
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val currentRoute =
                    navController
                        .currentBackStackEntryAsState()
                        .value
                        ?.destination
                        ?.route

                Scaffold(
                    bottomBar = {
                        if (currentRoute in BOTTOM_NAV_ROUTES) BottomNavBar(navController = navController)
                    },
                ) { padding ->
                    androidx.compose.foundation.layout.Box(
                        modifier =
                            androidx.compose.ui.Modifier
                                .padding(padding),
                    ) {
                        NavGraph(navController = navController)
                    }
                }
            }
        }
    }

    private fun requestLocalNetworkAccess() {
        if (Build.VERSION.SDK_INT < 37) return
        val permission = "android.permission.ACCESS_LOCAL_NETWORK"
        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            localNetworkPermission.launch(permission)
        }
    }
}
