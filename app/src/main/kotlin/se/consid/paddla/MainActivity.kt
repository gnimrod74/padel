package se.consid.paddla

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import se.consid.paddla.ui.PaddlaTheme
import se.consid.paddla.ui.PlaceholderScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PaddlaTheme {
                PlaceholderScreen()
            }
        }
    }
}
