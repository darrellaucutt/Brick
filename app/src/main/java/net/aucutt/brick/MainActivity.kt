package net.aucutt.brick

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import net.aucutt.brick.ui.theme.BrickTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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

    var redditCheck by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .padding(all = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row (
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Reddit ")
            Checkbox(
                checked = redditCheck,
                onCheckedChange = { redditCheck = it }
            )
        }
        Button(
            onClick = {
                val brickInfo = BrickInfo( reddit = redditCheck)
                viewModel.processBrickInfo(brickInfo)
            }
        ) {
           Text("Brick it!")
        }
    }
}


@Preview 
@Composable
fun BrickOptionsPreview() {
    BrickOptions()
}