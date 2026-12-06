package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.AppLanguage
import com.example.core.AppStrings
import com.example.data.model.DifficultyLevel
import com.example.data.model.SketchTutorial
import com.example.ui.components.TutorialPreviewThumb
import com.example.ui.theme.M7CardBorder
import com.example.ui.theme.M7DeepNavy
import com.example.ui.theme.M7Emerald
import com.example.ui.theme.M7EmeraldContainer
import com.example.ui.theme.M7RoyalBlue
import com.example.ui.theme.M7SkyTint

@Composable
fun M7BrandHeader(
    language: AppLanguage,
    onLanguageToggle: () -> Unit,
    subtitle: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, M7RoyalBlue, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.m7_sketch_logo),
                    contentDescription = "M7 Sketch Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "M7 Sketch",
                    style = MaterialTheme.typography.titleLarge,
                    color = M7DeepNavy,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle ?: "Draw Anything, Step by Step",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = M7SkyTint,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .border(1.dp, M7CardBorder, RoundedCornerShape(50))
                .clickable { onLanguageToggle() }
                .testTag("language_toggle_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = "Switch language",
                    tint = M7RoyalBlue,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.HINDI) "हिन्दी" else "EN",
                    color = M7RoyalBlue,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DifficultyBadge(
    difficulty: DifficultyLevel,
    language: AppLanguage
) {
    val (bg, fg) = when (difficulty) {
        DifficultyLevel.BEGINNER -> M7EmeraldContainer to M7Emerald
        DifficultyLevel.INTERMEDIATE -> M7SkyTint to M7RoyalBlue
        DifficultyLevel.ADVANCED -> Color(0xFFEDE9FE) to Color(0xFF5B21B6)
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = when (difficulty) {
                DifficultyLevel.BEGINNER -> AppStrings.text(language, "शुरुआती", "Beginner")
                DifficultyLevel.INTERMEDIATE -> AppStrings.text(language, "मध्यम", "Intermediate")
                DifficultyLevel.ADVANCED -> AppStrings.text(language, "उन्नत", "Advanced")
            },
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TutorialCard(
    tutorial: SketchTutorial,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTitle = if (language == AppLanguage.HINDI && tutorial.titleHi.isNotBlank()) {
        tutorial.titleHi
    } else {
        tutorial.titleEn
    }
    val previewSteps = tutorial.stepsFor(tutorial.difficulty)

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("tutorial_card_${tutorial.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            TutorialPreviewThumb(
                steps = previewSteps,
                previewImageBase64 = tutorial.previewImageBase64,
                accentColor = Color(tutorial.accentHex),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleMedium,
                color = M7DeepNavy,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DifficultyBadge(difficulty = tutorial.difficulty, language = language)
                Text(
                    text = "${previewSteps.size} ${AppStrings.text(language, "चरण", "steps")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = M7RoyalBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = AppStrings.text(language, "बनाना शुरू करें", "Start Drawing"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}
