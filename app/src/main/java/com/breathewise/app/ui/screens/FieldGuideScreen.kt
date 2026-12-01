package com.breathewise.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.breathewise.app.R
import com.breathewise.app.data.model.GuideDataSource
import com.breathewise.app.ui.components.BreatheCard
import com.breathewise.app.ui.components.ResponsiveContentContainer
import com.breathewise.app.ui.theme.BreatheWiseTheme

@Composable
fun FieldGuideScreen(modifier: Modifier = Modifier) {
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    val topics = GuideDataSource.topics
    BackHandler(enabled = selected >= 0) { selected = -1 }
    ResponsiveContentContainer(modifier) { _ ->
        if (selected !in topics.indices) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(156.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                itemsIndexed(topics, key = { _, topic -> topic.id }) { index, topic ->
                    Card(onClick = { selected = index }) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(painterResource(topic.image), contentDescription = null, modifier = Modifier.size(64.dp))
                            Text(stringResource(topic.title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(topic.summary), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        } else {
            val topic = topics[selected]
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    TextButton(onClick = { selected = -1 }) { Text(stringResource(R.string.all_topics)) }
                    BreatheCard {
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Image(painterResource(topic.image), stringResource(topic.title), modifier = Modifier.height(130.dp))
                            Text(stringResource(topic.title), style = MaterialTheme.typography.headlineSmall)
                            Text(stringResource(topic.body), style = MaterialTheme.typography.bodyLarge)
                            Text(stringResource(R.string.topic_count, selected + 1, topics.size), style = MaterialTheme.typography.labelMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(
                                    onClick = { selected = (selected - 1 + topics.size) % topics.size },
                                    modifier = Modifier.weight(1f)
                                ) { Text(stringResource(R.string.previous)) }
                                Button(
                                    onClick = { selected = (selected + 1) % topics.size },
                                    modifier = Modifier.weight(1f)
                                ) { Text(stringResource(R.string.next)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun FieldGuidePreview() = BreatheWiseTheme { FieldGuideScreen() }
