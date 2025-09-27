package com.airtable.interview.airtableschedule.timeline.presentation

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.airtable.interview.airtableschedule.models.Event
import com.airtable.interview.airtableschedule.timeline.domain.TimelineEvent
import com.airtable.interview.airtableschedule.timeline.domain.TimelineLane
import com.airtable.interview.airtableschedule.timeline.domain.TimelineLayout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Main timeline view that displays events in swimlanes.
 * Handles horizontal scrolling and lane layout.
 */
@Composable
fun TimelineView(
    timelineLayout: TimelineLayout,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Calculate dynamic timeline width based on content
    val timelineWidth = calculateTimelineWidth(timelineLayout)

    Column(modifier = modifier.fillMaxWidth()) {
        // Timeline header with date range and statistics
        TimelineHeader(
            timelineLayout = timelineLayout,
            modifier = Modifier.fillMaxWidth()
        )

        // Scrollable timeline content with padding to ensure last day is visible
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    state = scrollState,
                    flingBehavior = null // Disable fling for better performance
                )
        ) {
            Column(
                modifier = Modifier
                    .width(timelineWidth + 80.dp) // Extra space to prevent cutting
                    .safeContentPadding()
            ) {
                // Timeline axis with date markers
                TimelineAxis(
                    timelineLayout = timelineLayout,
                    timelineWidth = timelineWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                )

                // Timeline lanes with optimized rendering
                timelineLayout.lanes.forEach { lane ->
                    TimelineLaneView(
                        lane = lane,
                        timelineWidth = timelineWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * Calculates timeline width ensuring ALL dates have proper spacing and visibility.
 */
private fun calculateTimelineWidth(timelineLayout: TimelineLayout): androidx.compose.ui.unit.Dp {
    // Generate all dates that will be displayed
    val allDates = generateAllDates(timelineLayout.timelineStart, timelineLayout.timelineEnd)
    val numberOfDays = allDates.size + 1

    // Calculate width with generous spacing (80dp per day) for better readability
    val calculatedWidth = (numberOfDays * 80).dp
    val minWidth = 1000.dp // Increased minimum width
    val maxWidth = 4000.dp // Increased max to accommodate more dates

    return calculatedWidth.coerceIn(minWidth, maxWidth)
}

/**
 * Header showing the timeline date range and statistics.
 */
@Composable
private fun TimelineHeader(
    timelineLayout: TimelineLayout,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    label = "Period",
                    value = "${formatDate(timelineLayout.timelineStart)} - ${formatDate(timelineLayout.timelineEnd)}"
                )

                StatCard(
                    label = "Events",
                    value = "${timelineLayout.getAllEvents().size}"
                )

                StatCard(
                    label = "Lanes",
                    value = "${timelineLayout.totalLanes}"
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

/**
 * Timeline axis with date markers for better orientation.
 * Shows all dates in the period with day of week abbreviations.
 */
@Composable
private fun TimelineAxis(
    timelineLayout: TimelineLayout,
    timelineWidth: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val dates = generateAllDates(timelineLayout.timelineStart, timelineLayout.timelineEnd)
    val totalDays = dates.size

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 16.dp)
    ) {

        // Show ALL dates with day of week - distributed across full timeline width
        dates.forEachIndexed { index, dateInfo ->
            // Distribute evenly across the full timeline width
            val position = if (dates.size > 1) {
                (index.toFloat() / (dates.size - 1).toFloat()) * timelineWidth.value
            } else {
                0f
            }

            // Date and day labels positioned correctly
            Column(
                modifier = Modifier.offset(x = position.dp, y = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Date number
                Text(
                    text = formatDateNumber(dateInfo.date),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (dateInfo.isCurrentDay) FontWeight.Bold else FontWeight.Normal,
                    color = if (dateInfo.isCurrentDay)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Day of week abbreviation
                Text(
                    text = dateInfo.dayOfWeek,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

/**
 * Individual lane view containing positioned events.
 */
@Composable
private fun TimelineLaneView(
    lane: TimelineLane,
    timelineWidth: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp) // Reduced height to prevent overlap
            .padding(bottom = 8.dp)
    ) {
        // Events in this lane with optimized rendering
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Gray)
        ) {
            lane.events.forEach { timelineEvent ->
                PositionedEventView(
                    timelineEvent = timelineEvent,
                    timelineWidth = timelineWidth,
                    labelPadding = 0.dp, // No padding needed since no labels
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Individual positioned event view with enhanced styling and interactivity.
 */
@Composable
private fun PositionedEventView(
    timelineEvent: TimelineEvent,
    timelineWidth: androidx.compose.ui.unit.Dp,
    labelPadding: androidx.compose.ui.unit.Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    val availableWidth = timelineWidth - labelPadding
    val eventWidth = (timelineEvent.width * availableWidth.value).dp
    val startOffset = (timelineEvent.startPosition * availableWidth.value).dp + labelPadding

    // Animation for hover effect - optimized for performance
    val elevation by animateFloatAsState(
        targetValue = if (isExpanded) 8f else 2f,
        animationSpec = tween(150), // Reduced animation duration
        label = "elevation"
    )

    // Ensure minimum width for readability
    val minEventWidth = 60.dp
    val finalEventWidth = maxOf(eventWidth, minEventWidth)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp) // Only vertical padding, horizontal is controlled at timeline level
    ) {
        // Position the event at the correct offset
        Box(
            modifier = Modifier
                .offset(x = startOffset)
                .width(finalEventWidth)
                .height(46.dp) // Fixed height to fit within lane
        ) {
            val context = LocalContext.current

            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { isExpanded = !isExpanded }
                    .pointerInput(timelineEvent.id) {
                        detectTapGestures(
                            onTap = {
                                Toast.makeText(
                                    context,
                                    "Evento: ${timelineEvent.name}\nDuração: ${formatDuration(timelineEvent.duration)}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    },
                colors = CardDefaults.cardColors(
                    containerColor = getEventColor(timelineEvent.id)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = elevation.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = timelineEvent.name,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = if (isExpanded) 2 else 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⏱️",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatDuration(timelineEvent.duration),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Generates a consistent color for an event based on its ID.
 * Uses a more vibrant and accessible color palette.
 */
private fun getEventColor(eventId: Int): Color {
    val colors = listOf(
        Color(0xFF2196F3), // Blue
        Color(0xFF4CAF50), // Green
        Color(0xFFFF9800), // Orange
        Color(0xFFE91E63), // Pink
        Color(0xFF9C27B0), // Purple
        Color(0xFF00BCD4), // Cyan
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF607D8B), // Blue Grey
        Color(0xFF3F51B5), // Indigo
        Color(0xFF009688), // Teal
        Color(0xFFFFC107)  // Amber
    )
    return colors[eventId % colors.size]
}

/**
 * Formats a date for display in the timeline header.
 */
private fun formatDate(date: java.util.Date): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formatter.format(date)
}

/**
 * Formats a date for display in the timeline axis (shorter format).
 */
private fun formatDateShort(date: java.util.Date): String {
    val formatter = SimpleDateFormat("dd/MM", Locale.getDefault())
    return formatter.format(date)
}

/**
 * Formats duration in milliseconds to a human-readable string.
 * Handles edge cases like zero or negative duration.
 */
private fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0) return "0m"

    val days = durationMs / (1000 * 60 * 60 * 24)
    val hours = (durationMs % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)
    val minutes = (durationMs % (1000 * 60 * 60)) / (1000 * 60)

    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}

/**
 * Data class to hold date information for the timeline axis.
 */
private data class DateInfo(
    val date: java.util.Date,
    val dayOfWeek: String,
    val isCurrentDay: Boolean
)

/**
 * Generates ALL dates between start and end dates, including the last day.
 * Simplified approach to ensure no dates are missed.
 */
private fun generateAllDates(startDate: java.util.Date, endDate: java.util.Date): List<DateInfo> {
    val calendar = Calendar.getInstance()
    val dates = mutableListOf<DateInfo>()

    // Start from the beginning of the start date
    calendar.time = startDate
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)

    val currentDate = Calendar.getInstance()
    currentDate.set(Calendar.HOUR_OF_DAY, 0)
    currentDate.set(Calendar.MINUTE, 0)
    currentDate.set(Calendar.SECOND, 0)
    currentDate.set(Calendar.MILLISECOND, 0)

    // Keep adding dates until we're past the end date
    do {
        val date = calendar.time
        val dayOfWeek = getDayOfWeekAbbreviation(calendar.get(Calendar.DAY_OF_WEEK))
        val isCurrentDay = calendar.get(Calendar.YEAR) == currentDate.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == currentDate.get(Calendar.DAY_OF_YEAR)

        dates.add(DateInfo(date, dayOfWeek, isCurrentDay))
        calendar.add(Calendar.DAY_OF_MONTH, 1)

    } while (calendar.time <= endDate || dates.isEmpty())

    return dates
}

/**
 * Gets the day of week abbreviation in Portuguese.
 */
private fun getDayOfWeekAbbreviation(dayOfWeek: Int): String {
    return when (dayOfWeek) {
        Calendar.SUNDAY -> "D"
        Calendar.MONDAY -> "S"
        Calendar.TUESDAY -> "T"
        Calendar.WEDNESDAY -> "Q"
        Calendar.THURSDAY -> "Q"
        Calendar.FRIDAY -> "S"
        Calendar.SATURDAY -> "S"
        else -> "?"
    }
}

/**
 * Formats date to show day and month.
 */
private fun formatDateNumber(date: java.util.Date): String {
    val formatter = SimpleDateFormat("dd/MM", Locale.getDefault())
    return formatter.format(date)
}

/**
 * Preview parameter provider for sample timeline data.
 */
class TimelinePreviewParameterProvider : PreviewParameterProvider<TimelineLayout> {
    override val values: Sequence<TimelineLayout>
        get() = sequenceOf(createSampleTimelineLayout())

    private fun createSampleTimelineLayout(): TimelineLayout {
        val calendar = Calendar.getInstance()
        calendar.set(2024, Calendar.JANUARY, 1, 0, 0, 0)
        val startDate = calendar.time

        calendar.set(2024, Calendar.JANUARY, 15, 23, 59, 59)
        val endDate = calendar.time

        // Create sample events
        val events = listOf(
            Event(
                id = 1,
                name = "Project Kickoff",
                startDate = java.util.Date(startDate.time + 0 * 24 * 60 * 60 * 1000L),
                endDate = java.util.Date(startDate.time + 2 * 24 * 60 * 60 * 1000L)
            ),
            Event(
                id = 2,
                name = "Design Phase",
                startDate = java.util.Date(startDate.time + 1 * 24 * 60 * 60 * 1000L),
                endDate = java.util.Date(startDate.time + 4 * 24 * 60 * 60 * 1000L)
            ),
            Event(
                id = 3,
                name = "Development",
                startDate = java.util.Date(startDate.time + 3 * 24 * 60 * 60 * 1000L),
                endDate = java.util.Date(startDate.time + 8 * 24 * 60 * 60 * 1000L)
            ),
            Event(
                id = 4,
                name = "Testing",
                startDate = java.util.Date(startDate.time + 6 * 24 * 60 * 60 * 1000L),
                endDate = java.util.Date(startDate.time + 10 * 24 * 60 * 60 * 1000L)
            ),
            Event(
                id = 5,
                name = "Deployment",
                startDate = java.util.Date(startDate.time + 9 * 24 * 60 * 60 * 1000L),
                endDate = java.util.Date(startDate.time + 12 * 24 * 60 * 60 * 1000L)
            )
        )

        // Create timeline lanes
        val lanes = listOf(
            TimelineLane(
                index = 0,
                events = listOf(
                    TimelineEvent(
                        event = events[0],
                        laneIndex = 0,
                        startPosition = 0.0f,
                        width = 0.13f,
                        duration = 2 * 24 * 60 * 60 * 1000L
                    ),
                    TimelineEvent(
                        event = events[2],
                        laneIndex = 0,
                        startPosition = 0.2f,
                        width = 0.33f,
                        duration = 5 * 24 * 60 * 60 * 1000L
                    )
                )
            ),
            TimelineLane(
                index = 1,
                events = listOf(
                    TimelineEvent(
                        event = events[1],
                        laneIndex = 1,
                        startPosition = 0.07f,
                        width = 0.2f,
                        duration = 3 * 24 * 60 * 60 * 1000L
                    ),
                    TimelineEvent(
                        event = events[3],
                        laneIndex = 1,
                        startPosition = 0.4f,
                        width = 0.27f,
                        duration = 4 * 24 * 60 * 60 * 1000L
                    )
                )
            ),
            TimelineLane(
                index = 2,
                events = listOf(
                    TimelineEvent(
                        event = events[4],
                        laneIndex = 2,
                        startPosition = 0.6f,
                        width = 0.2f,
                        duration = 3 * 24 * 60 * 60 * 1000L
                    )
                )
            )
        )

        return TimelineLayout(
            lanes = lanes,
            timelineStart = startDate,
            timelineEnd = endDate,
            totalDuration = endDate.time - startDate.time,
            totalLanes = 3
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 600)
@Composable
private fun TimelineViewPreview(
    @PreviewParameter(TimelinePreviewParameterProvider::class) timelineLayout: TimelineLayout
) {
    MaterialTheme {
        TimelineView(
            timelineLayout = timelineLayout,
            modifier = Modifier.fillMaxSize()
        )
    }
}

