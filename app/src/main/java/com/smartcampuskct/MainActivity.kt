package com.smartcampuskct

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.smartcampuskct.ui.theme.SmartCampusKCTTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartCampusKCTTheme {
                AppNav()   // from Navigation.ktz
            }
        }
    }
}
