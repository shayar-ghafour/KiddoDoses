package com.gibrsoz.kiddodose.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun StarButton(
    favorited: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onToggle, modifier = modifier) {
        Icon(
            imageVector = if (favorited) Icons.Filled.Star else Icons.Outlined.StarBorder,
            contentDescription = if (favorited) "Remove from favorites" else "Add to favorites",
            tint = if (favorited) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.outline
        )
    }
}