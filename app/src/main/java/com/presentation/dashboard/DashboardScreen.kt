package com.presentation.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.domain.model.Occasion
import com.presentation.component.CenteredMessage
import com.presentation.component.CustomDatePickerDialog
import com.presentation.component.StylizedAgeText
import com.presentation.theme.AkhirKabTheme
import com.presentation.theme.ThemeToggleButton
import com.presentation.theme.spacing

@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    navigateToCalculatorScreen: (Int?) -> Unit,
    state: DashboardUiState,
    onAction: (DashboardAction) -> Unit = { }
) {
    val systemDarkTheme = isSystemInDarkTheme()
    var isDarkTheme by remember { mutableStateOf(systemDarkTheme) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.userMessage) {
        state.userMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onAction(DashboardAction.UserMessageShown)
        }
    }

    AkhirKabTheme(darkTheme = isDarkTheme) {
        CustomDatePickerDialog(
            isOpen = state.isDatePickerDialogOpen,
            onDismissRequest = { onAction(DashboardAction.DismissDatePicker) },
            onConfirmButtonClick = { selectedDateMillis ->
                onAction(DashboardAction.DateSelected(date = selectedDateMillis))
            }
        )

        Scaffold(
            topBar = {
                DashboardTopBar(
                    onAddIconClick = { navigateToCalculatorScreen(null) },
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { isDarkTheme = it }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
            when {
                state.isLoading -> {
                    Box(modifier = contentModifier, contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    return@Scaffold
                }
                state.loadError != null -> {
                    CenteredMessage(
                        modifier = contentModifier,
                        title = "Something went wrong",
                        body = state.loadError
                    )
                    return@Scaffold
                }
                state.isEmpty -> {
                    CenteredMessage(
                        modifier = contentModifier,
                        title = "No occasions yet",
                        body = "Tap + to add your first one."
                    )
                    return@Scaffold
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 400.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(MaterialTheme.spacing.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
            ) {
                items(state.cards) { card ->
                    OccasionCard(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        card = card,
                        onCalendarIconClick = { onAction(DashboardAction.ShowDatePicker(card.occasion)) },
                        onClick = { navigateToCalculatorScreen(card.occasion.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardTopBar(
    modifier: Modifier = Modifier,
    onAddIconClick: () -> Unit,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    TopAppBar(
        windowInsets = WindowInsets(0),
        modifier = modifier,
        title = { Text(text = "Dashboard", style = MaterialTheme.typography.headlineSmall) },
        actions = {
            ThemeToggleButton(
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange
            )
            IconButton(
                onClick = onAddIconClick
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add"
                )
            }
        },
    )
}


@Composable
private fun OccasionCard(
    modifier: Modifier = Modifier,
    card: OccasionCardUi,
    onCalendarIconClick: () -> Unit,
    onClick: () -> Unit
) {
    val occasion = card.occasion
    Card(
        modifier = modifier.clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = MaterialTheme.spacing.medium,
                    top = MaterialTheme.spacing.small
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = occasion.emoji,
                fontSize = MaterialTheme.typography.headlineLarge.fontSize,
            )
            Spacer(modifier = Modifier.size(MaterialTheme.spacing.medium))
            Column {
                Text(
                    text = occasion.title,
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = MaterialTheme.spacing.small)
                )

                Text(
                    text = card.dateText ?: "No Date",
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = onCalendarIconClick
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Add"
                )
            }
        }
        StylizedAgeText(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .align(Alignment.CenterHorizontally),

            years = card.years,
            months = card.months,
            days = card.days,

            )
        FilledIconButton(
            modifier = Modifier
                .padding(MaterialTheme.spacing.small)
                .align(Alignment.End)
                .size(25.dp),
            onClick = onClick,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

        ) {
            Icon(
                modifier = Modifier.padding(MaterialTheme.spacing.extraSmall),
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Show Details"
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun PreviewDashboardScreen() {
    val dummyCards = List(20) {
        OccasionCardUi(
            occasion = Occasion(
                id = 1,
                title = "Occasion $it",
                emoji = "🎉",
                dateMillis = 0L,
                endDateMillis = 0L,
            ),
            dateText = "Jan 1, 1970",
            years = 55,
            months = 0,
            days = 0
        )
    }

    DashboardScreen(
        state = DashboardUiState(cards = dummyCards),
        modifier = Modifier.fillMaxSize(),
        navigateToCalculatorScreen = {},
        onAction = {}
    )
}



@Preview(showBackground = true)
@Composable
private fun PreviewDashboardScreenEmpty() {
    DashboardScreen(
        state = DashboardUiState(isEmpty = true),
        modifier = Modifier.fillMaxSize(),
        navigateToCalculatorScreen = {},
        onAction = {}
    )
}
