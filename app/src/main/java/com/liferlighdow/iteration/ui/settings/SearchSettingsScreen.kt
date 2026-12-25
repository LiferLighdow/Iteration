package com.liferlighdow.iteration.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchSettingsScreen(onBack: () -> Unit, onNavigateToSearchEngine: () -> Unit) {
    val viewModel: MainViewModel = viewModel()

    val searchKeywordsEnabled by viewModel.searchKeywordsEnabled.collectAsState()
    val searchCalculatorEnabled by viewModel.searchCalculatorEnabled.collectAsState()
    val searchUnitConvEnabled by viewModel.searchUnitConvEnabled.collectAsState()
    val searchCurrencyConvEnabled by viewModel.searchCurrencyConvEnabled.collectAsState()
    val searchFilesEnabled by viewModel.searchFilesEnabled.collectAsState()
    val searchQuickSettingsEnabled by viewModel.searchQuickSettingsEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_search)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            item {
                Text(
                    stringResource(R.string.search_engine),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 32.dp, top = 16.dp, bottom = 8.dp)
                )
            }
            item {
                SettingsGroup {
                    SettingsItem(
                        headline = stringResource(R.string.search_engine),
                        supporting = stringResource(R.string.search_engine_desc),
                        icon = Icons.Default.Search,
                        iconColor = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToSearchEngine
                    )
                }
            }

            item {
                Text(
                    stringResource(R.string.search_functions_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 32.dp, top = 24.dp, bottom = 8.dp)
                )
            }
            item {
                SettingsGroup {
                    SettingSwitchItem(
                        title = stringResource(R.string.search_func_keywords),
                        icon = Icons.Default.Key,
                        checked = searchKeywordsEnabled,
                        onCheckedChange = { viewModel.setSearchKeywordsEnabled(it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingSwitchItem(
                        title = stringResource(R.string.search_func_calculator),
                        icon = Icons.Default.Calculate,
                        checked = searchCalculatorEnabled,
                        onCheckedChange = { viewModel.setSearchCalculatorEnabled(it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingSwitchItem(
                        title = stringResource(R.string.search_func_unit_conv),
                        icon = Icons.Default.Straighten,
                        checked = searchUnitConvEnabled,
                        onCheckedChange = { viewModel.setSearchUnitConvEnabled(it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingSwitchItem(
                        title = stringResource(R.string.search_func_currency_conv),
                        icon = Icons.Default.CurrencyExchange,
                        checked = searchCurrencyConvEnabled,
                        onCheckedChange = { viewModel.setSearchCurrencyConvEnabled(it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingSwitchItem(
                        title = stringResource(R.string.search_func_files),
                        icon = Icons.Default.Folder,
                        checked = searchFilesEnabled,
                        onCheckedChange = { viewModel.setSearchFilesEnabled(it) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingSwitchItem(
                        title = stringResource(R.string.search_func_quick_settings),
                        icon = Icons.Default.SettingsInputComponent,
                        checked = searchQuickSettingsEnabled,
                        onCheckedChange = { viewModel.setSearchQuickSettingsEnabled(it) }
                    )
                }
            }

            item {
                Text(
                    stringResource(R.string.search_functions_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchEngineSettingsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val currentSearchEngineUrl by viewModel.searchEngineUrl.collectAsState()
    var customUrl by remember { mutableStateOf(currentSearchEngineUrl) }

    val categories = listOf(
        stringResource(R.string.cat_popular_mainstream) to listOf(
            "Google" to "https://www.google.com/search?q=",
            "Microsoft Bing" to "https://www.bing.com/search?q=",
            "Yahoo!" to "https://search.yahoo.com/search?p="
        ),
        stringResource(R.string.cat_privacy_first) to listOf(
            "DuckDuckGo" to "https://duckduckgo.com/?q=",
            "Brave Search" to "https://search.brave.com/search?q=",
            "Startpage" to "https://www.startpage.com/do/search?q=",
            "Murena Search" to "https://murena.io/search?q=",
            "Swisscows" to "https://swisscows.com/web?query=",
            "Qwant" to "https://www.qwant.com/?q="
        ),
        stringResource(R.string.cat_ai_assistant) to listOf(
            "Google Gemini" to "https://gemini.google.com/app?q=",
            "ChatGPT" to "https://chatgpt.com/?q=",
            "Microsoft Copilot" to "https://copilot.microsoft.com/?q=",
            "Perplexity" to "https://www.perplexity.ai/search?q=",
            "Felo" to "https://felo.ai/search?q=",
            "Phind" to "https://www.phind.com/search?q=",
            "You.com" to "https://you.com/search?q=",
            "Genspark" to "https://www.genspark.ai/search?q=",
            "Andi" to "https://andisearch.com/?q="
        ),
        stringResource(R.string.cat_regional_special) to listOf(
            "Baidu" to "https://www.baidu.com/s?wd=",
            "Yandex" to "https://yandex.com/search/?text=",
            "Naver" to "https://search.naver.com/search.naver?query=",
            "Seznam" to "https://search.seznam.cz/?q=",
            "WolframAlpha" to "https://www.wolframalpha.com/input/?i=",
            "Ecosia" to "https://www.ecosia.org/search?q="
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_search)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                Text(
                    stringResource(R.string.search_engine),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
                )
                Text(
                    stringResource(R.string.search_engine_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
                )
            }

            categories.forEach { (categoryName, engines) ->
                item {
                    Text(
                        categoryName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
                    )
                    SettingsGroup {
                        engines.forEach { (name, url) ->
                            val isSelected = currentSearchEngineUrl == url
                            ListItem(
                                headlineContent = { Text(name) },
                                supportingContent = { Text(url, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingContent = {
                                    RadioButton(selected = isSelected, onClick = { viewModel.setSearchEngineUrl(url) })
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { viewModel.setSearchEngineUrl(url) }
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    stringResource(R.string.custom_search_url),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 8.dp)
                )
                SettingsGroup {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(stringResource(R.string.custom_search_url_desc), style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customUrl,
                            onValueChange = { customUrl = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(stringResource(R.string.search_url_placeholder)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            trailingIcon = {
                                if (customUrl != currentSearchEngineUrl) {
                                    IconButton(onClick = { viewModel.setSearchEngineUrl(customUrl) }) {
                                        Icon(Icons.Default.Save, contentDescription = stringResource(R.string.save), tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}
