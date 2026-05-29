package com.s.pirate.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.s.pirate.data.local.FeedSourceEntity
import com.s.pirate.domain.model.Article
import com.s.pirate.ui.components.ArticleCard

// null = "All" tab selected
private typealias SelectedFeedId = Long?

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onArticleClick: (Article) -> Unit,
) {
    val feedState by viewModel.feedState.collectAsState()
    val feedSources by viewModel.feedSources.collectAsState(initial = emptyList())
    val savedLinks by viewModel.savedLinks.collectAsState()

    // if null --> all else a feed works best
    var selectedId: SelectedFeedId by rememberSaveable { mutableStateOf(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable { mutableStateOf<FeedSourceEntity?>(null) }

    // start with all
    LaunchedEffect(feedSources) {
        if (feedSources.isNotEmpty() && feedState is FeedState.Idle) {
            selectedId = null
            viewModel.loadAllFeeds(feedSources)
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "PIRATE RSS",
                            style = MaterialTheme.typography.titleLarge,
                        )
                    },
                    actions = {
                        IconButton(onClick = { showAddDialog = true }) {
                            Icon(Icons.Filled.Add, contentDescription = "Add feed")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )
                HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.onSurface)
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (feedSources.isEmpty()) {
                EmptyFeedsPrompt(onAddClick = { showAddDialog = true })
            } else {

                // tabs; added all
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // ALL tab
                    FilterChip(
                        selected = selectedId == null,
                        onClick = {
                            selectedId = null
                            viewModel.loadAllFeeds(feedSources)
                        },
                        label = {
                            Text(
                                text = "ALL",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        shape = RoundedCornerShape(2.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                            selectedLabelColor = MaterialTheme.colorScheme.surface,
                        ),
                    )

                    // Individual feed tabs
                    feedSources.forEach { source ->
                        FilterChip(
                            selected = selectedId == source.id,
                            onClick = {
                                selectedId = source.id
                                viewModel.loadFeed(source)
                            },
                            label = {
                                Text(
                                    text = source.name.uppercase(),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { showDeleteDialog = source },
                                    modifier = Modifier
                                        .height(20.dp)
                                        .width(20.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Remove",
                                        modifier = Modifier
                                            .height(14.dp)
                                            .width(14.dp),
                                    )
                                }
                            },
                            shape = RoundedCornerShape(2.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                                selectedLabelColor = MaterialTheme.colorScheme.surface,
                                selectedTrailingIconColor = MaterialTheme.colorScheme.surface,
                            ),
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline,
                )

                when (val state = feedState) {
                    is FeedState.Idle -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Select a section above",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    is FeedState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    is FeedState.Success -> {
                        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                            itemsIndexed(
                                items = state.articles,
                                key = { _, article -> article.link },
                            ) { index, article ->
                                ArticleCard(
                                    article = article,
                                    isSaved = savedLinks.contains(article.link),
                                    onCardClick = { onArticleClick(article) },
                                    onSaveToggle = { viewModel.toggleSave(article) },
                                    isLead = index == 0,
                                )
                            }
                        }
                    }

                    is FeedState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(32.dp),
                            ) {
                                Text(
                                    text = "Could not load feed",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (selectedId == null) {
                                            viewModel.loadAllFeeds(feedSources)
                                        } else {
                                            feedSources.find { it.id == selectedId }
                                                ?.let { viewModel.loadFeed(it) }
                                        }
                                    },
                                    shape = RoundedCornerShape(2.dp),
                                ) {
                                    Text("RETRY", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFeedDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, url ->
                viewModel.addFeedSource(name, url)
                showAddDialog = false
            },
        )
    }

    showDeleteDialog?.let { source ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Remove Feed", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "Remove \"${source.name}\" from your feeds?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeFeedSource(source.id)

                        // switch to all when removing a feed
                        if (selectedId == source.id) {
                            selectedId = null
                            viewModel.loadAllFeeds(feedSources.filter { it.id != source.id })
                        }
                        showDeleteDialog = null
                    },
                ) {
                    Text("REMOVE", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) { Text("CANCEL") }
            },
        )
    }
}

@Composable
private fun EmptyFeedsPrompt(onAddClick: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(32.dp),
        ) {
            Icon(
                Icons.Filled.RssFeed,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = "No feeds added", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Add an RSS feed URL to start reading.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(onClick = onAddClick, shape = RoundedCornerShape(2.dp)) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("ADD FEED", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun AddFeedDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var urlError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add RSS Feed", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = false },
                    label = { Text("Feed name") },
                    placeholder = { Text("e.g. BBC News") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) ({ Text("Name cannot be empty") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it; urlError = false },
                    label = { Text("RSS URL") },
                    placeholder = { Text("https://example.com/feed.xml") },
                    singleLine = true,
                    isError = urlError,
                    supportingText = if (urlError) ({ Text("Enter a valid URL") }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    nameError = name.isBlank()
                    urlError = url.isBlank() || (!url.trim().startsWith("http://") && !url.trim().startsWith("https://"))
                    if (!nameError && !urlError) onConfirm(name.trim(), url.trim())
                },
                shape = RoundedCornerShape(2.dp),
            ) { Text("ADD") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL") }
        },
    )
}
