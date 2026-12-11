package net.aucutt.brick

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.aucutt.brick.data.BrickerViewModel
import net.aucutt.brick.ui.theme.BrickTheme
import net.aucutt.brick.utils.isAccessibilityServiceEnabled

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!isAccessibilityServiceEnabled(this)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        setContent {
            BrickTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BrickOptions(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun BrickOptions( modifier : Modifier = Modifier,
                  viewModel: BrickerViewModel = viewModel()) {
    val brickList by viewModel.brickDetailsList.collectAsStateWithLifecycle()

    LazyColumn(modifier = modifier) {
        items(brickList, key = { it.thePackage }) { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = item.name)
                Checkbox(
                    checked = item.enabled,
                    onCheckedChange = { isChecked ->
                        viewModel.updateEnabled(item.thePackage, isChecked)
                    }
                )
            }
        }
    }

}


@Preview 
@Composable
fun BrickOptionsPreview() {
    BrickOptions()
}