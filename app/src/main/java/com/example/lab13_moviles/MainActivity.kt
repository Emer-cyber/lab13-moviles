package com.example.lab13_moviles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.example.lab13_moviles.ui.screens.Exercise1Screen
import com.example.lab13_moviles.ui.screens.Exercise2Screen
import com.example.lab13_moviles.ui.screens.Exercise3Screen
import com.example.lab13_moviles.ui.screens.Exercise4Screen
import com.example.lab13_moviles.ui.screens.ExerciseFinalGameScreen
import com.example.lab13_moviles.ui.theme.Lab13movilesTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab13movilesTheme {
                var selectedTab by rememberSaveable { mutableIntStateOf(4) }
                val tabs = listOf("Ej 1", "Ej 2", "Ej 3", "Ej 4", "Final")

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Surface {
                            PrimaryTabRow(
                                selectedTabIndex = selectedTab,
                                modifier = Modifier.statusBarsPadding()
                            ) {
                                tabs.forEachIndexed { index, title ->
                                    Tab(
                                        selected = selectedTab == index,
                                        onClick = { selectedTab = index },
                                        text = { Text(title, fontSize = 13.sp, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        0 -> Exercise1Screen(modifier = Modifier.padding(innerPadding))
                        1 -> Exercise2Screen(modifier = Modifier.padding(innerPadding))
                        2 -> Exercise3Screen(modifier = Modifier.padding(innerPadding))
                        3 -> Exercise4Screen(modifier = Modifier.padding(innerPadding))
                        4 -> ExerciseFinalGameScreen(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}
