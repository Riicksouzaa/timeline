package com.airtable.interview.airtableschedule.timeline.domain

import com.airtable.interview.airtableschedule.models.Event
import java.util.Date

/**
 * Represents an event positioned within a timeline lane.
 * Contains the original event data plus calculated layout information.
 */
data class TimelineEvent(
    val event: Event,
    val laneIndex: Int,
    val startPosition: Float, // 0.0 to 1.0 relative to timeline
    val width: Float, // 0.0 to 1.0 relative to timeline
    val duration: Long // Duration in milliseconds
) {
    val id: Int get() = event.id
    val name: String get() = event.name
    val startDate: Date get() = event.startDate
    val endDate: Date get() = event.endDate
}

/**
 * Represents a lane containing timeline events.
 */
data class TimelineLane(
    val index: Int,
    val events: List<TimelineEvent>
) {
    val isEmpty: Boolean get() = events.isEmpty()
    val eventCount: Int get() = events.size
}

/**
 * Complete timeline layout with lanes and positioning information.
 */
data class TimelineLayout(
    val lanes: List<TimelineLane>,
    val timelineStart: Date,
    val timelineEnd: Date,
    val totalDuration: Long, // Total duration in milliseconds
    val totalLanes: Int
) {
    val isEmpty: Boolean get() = lanes.isEmpty()
    val hasEvents: Boolean get() = lanes.any { !it.isEmpty }

    /**
     * Gets all events across all lanes in chronological order.
     */
    fun getAllEvents(): List<TimelineEvent> {
        return lanes.flatMap { it.events }.sortedBy { it.startDate }
    }

    /**
     * Gets the maximum number of events in any single lane.
     */
    fun getMaxEventsPerLane(): Int {
        return lanes.maxOfOrNull { it.eventCount } ?: 0
    }
}
