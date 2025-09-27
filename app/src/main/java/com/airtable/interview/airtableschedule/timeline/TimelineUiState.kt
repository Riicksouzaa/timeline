package com.airtable.interview.airtableschedule.timeline

import com.airtable.interview.airtableschedule.models.Event
import com.airtable.interview.airtableschedule.timeline.domain.TimelineLayout

/**
 * UI state for the timeline screen.
 * Contains both raw events and calculated timeline layout.
 */
data class TimelineUiState(
    val events: List<Event> = emptyList(),
    val timelineLayout: TimelineLayout? = null
)
