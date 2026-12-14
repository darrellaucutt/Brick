package net.aucutt.brick

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.aucutt.brick.data.BrickerViewModel
import net.aucutt.brick.ui.theme.BrickTheme
import net.aucutt.brick.utils.INTENT_TAG
import net.aucutt.brick.utils.LOG_TAG
import net.aucutt.brick.utils.isAccessibilityServiceEnabled

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (!isAccessibilityServiceEnabled(this)) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        if( intent.getBooleanExtra(INTENT_TAG, false)) {
            Log.d(LOG_TAG, "Launched as a blocker!")
        }
        setContent {
            BrickTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BrickOptionsScreen(
                        modifier = Modifier.padding(innerPadding),
                        launchedAsBlocker = intent.getBooleanExtra(INTENT_TAG, false)
                    )
                }
            }
        }
    }
}

@Composable
fun BrickOptionsScreen(
    modifier: Modifier = Modifier,
    viewModel: BrickerViewModel = viewModel(),
    launchedAsBlocker : Boolean = false
) {

    val brickList by viewModel.brickDetailsList.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.padding(all = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = "I am going to brick your apps",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight(300),
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    viewModel.purgeAndRebuildDatabase()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Refresh installed apps"
                )
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(brickList, key = { it.thePackage }) { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Checkbox(
                        checked = item.enabled,
                        onCheckedChange = { isChecked ->
                            viewModel.updateEnabled(item.thePackage, isChecked)
                        }
                    )
                }
                HorizontalDivider(thickness = 2.dp)
            }
        }
        if (launchedAsBlocker) {
            Log.d(LOG_TAG, " launched as a blocker")
            ShowDialog()
        } else {
            Log.d(LOG_TAG, " Launched from the launcher")
        }
    }

}

@Composable
fun ShowDialog() {
    AlertDialog(
        onDismissRequest = {  },
        title = { Text("Hello") },
        text = {
            Image(
                painter = painterResource(R.drawable.santa_brick),
                contentDescription = "Description of the image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Fit
            )
        },
        confirmButton = {
            TextButton(onClick = {  }) {
                Text("OK")
            }
        }
    )
}
@Preview 
@Composable
fun BrickOptionsScreenPreview() {
    BrickOptionsScreen()
}
