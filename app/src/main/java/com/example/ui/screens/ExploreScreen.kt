package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.data.catalog.CuratedCatalog
import com.example.data.model.CategoryItem
import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchTutorial
import com.example.ui.theme.M7CardBorder
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.theme.M7SkyTint

@Composable
fun ExploreScreen(
    language: AppLanguage,
    onLanguageToggle: () -> Unit,
    tutorials: List<SketchTutorial>,
    remoteCategories: List<CategoryItem>,
    initialCategory: String?,
    onOpenTutorial: (SketchTutorial) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(initialCategory ?: "All")
    }
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }

    LaunchedEffect(initialCategory) {
        if (!initialCategory.isNullOrBlank()) {
            selectedCategory = initialCategory
        }
    }

    val allCategoryNames = remember(remoteCategories, tutorials) {
        val base = CuratedCatalog.defaultCategories.toMutableList()
        for (cat in remoteCategories) {
            if (cat.nameEn.isNotBlank() && cat.nameEn !in base) base.add(cat.nameEn)
        }
        for (tut in tutorials) {
            if (tut.category.isNotBlank() && tut.category !in base) base.add(tut.category)
        }
        base
    }

    val filteredTutorials = remember(tutorials, query, selectedCategory, selectedDifficulty) {
        val q = query.trim().lowercase()
        tutorials.filter { tut ->
            val matchesCat = selectedCategory == "All" || tut.category.equals(selectedCategory, ignoreCase = true)
            val matchesDiff = selectedDifficulty == null || tut.difficulty == selectedDifficulty
            val matchesQuery = q.isEmpty() ||
                tut.titleEn.lowercase().contains(q) ||
                tut.titleHi.lowercase().contains(q) ||
                tut.category.lowercase().contains(q)
            matchesCat && matchesDiff && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        M7BrandHeader(
            language = language,
            onLanguageToggle = onLanguageToggle,
            subtitle = AppStrings.text(language, "स्केच ट्यूटोरियल खोजें", "Explore Sketch Tutorials")
        )

        // Search input
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    AppStrings.text(
                        language,
                        "सेलिब्रिटी, क्रिकेट, फुटबॉल, एनीमे, जानवर खोजें...",
                        "Search celebrities, cricket, anime, animals..."
                    )
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = M7RoyalBlue)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = M7RoyalBlue,
                unfocusedBorderColor = M7CardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("explore_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allCategoryNames) { cat ->
                val isSelected = selectedCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = cat },
                    label = {
                        Text(
                            text = AppStrings.categoryLabel(language, cat),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = M7RoyalBlue,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = M7DeepNavy
                    )
                )
            }
        }

        // Difficulty filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { selectedDifficulty = null },
                    label = { Text(AppStrings.text(language, "सभी स्तर", "All Levels")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = M7SkyTint,
                        selectedLabelColor = M7RoyalBlue
                    )
                )
            }
            items(DifficultyLevel.entries) { diff ->
                FilterChip(
                    selected = selectedDifficulty == diff,
                    onClick = {
                        selectedDifficulty = if (selectedDifficulty == diff) null else diff
                    },
                    label = { Text(AppStrings.difficultyLabel(language, diff.key)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = M7SkyTint,
                        selectedLabelColor = M7RoyalBlue
                    )
                )
            }
        }

        if (filteredTutorials.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = M7RoyalBlue.copy(alpha = 0.5f),
                    modifier = Modifier.height(54.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = AppStrings.text(
                        language,
                        "कोई ट्यूटोरियल नहीं मिला। कृपया दूसरा नाम खोजें।",
                        "No tutorials matched your filter. Try another search."
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = M7DeepNavy
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredTutorials, key = { it.id }) { tutorial ->
                    TutorialCard(
                        tutorial = tutorial,
                        language = language,
                        onClick = { onOpenTutorial(tutorial) }
                    )
                }
            }
        }
    }
}
