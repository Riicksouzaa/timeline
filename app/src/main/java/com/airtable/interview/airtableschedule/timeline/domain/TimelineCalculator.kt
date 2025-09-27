package com.airtable.interview.airtableschedule.timeline.domain

import com.airtable.interview.airtableschedule.models.Event
import java.util.Date

/**
 * Interface for timeline layout calculations.
 * Allows for different layout strategies and easy testing.
 */
interface TimelineCalculator {
    /**
     * Calculates the timeline layout for the given events.
     * @param events List of events to arrange in timeline
     * @return TimelineLayout with lanes and positioning
     */
    fun calculateLayout(events: List<Event>): TimelineLayout
}

/**
 * Default implementation of timeline calculator using greedy lane assignment.
 *
 * Algorithm:
 * 1. Sort events by start date
 * 2. For each event, find the first available lane
 * 3. Calculate relative positions and widths
 * 4. Create timeline layout with lanes
 */
class DefaultTimelineCalculator : TimelineCalculator {

    override fun calculateLayout(events: List<Event>): TimelineLayout {
        if (events.isEmpty()) {
            return createEmptyLayout()
        }

        val sortedEvents = events.sortedBy { it.startDate }
        val timelineBounds = calculateTimelineBounds(sortedEvents)
        val lanes = assignEventsToLanes(sortedEvents)
        val positionedLanes = createPositionedLanes(lanes, timelineBounds)

        return TimelineLayout(
            lanes = positionedLanes,
            timelineStart = timelineBounds.start,
            timelineEnd = timelineBounds.end,
            totalDuration = timelineBounds.duration,
            totalLanes = positionedLanes.size
        )
    }

    /**
     * Creates an empty timeline layout.
     */
    private fun createEmptyLayout(): TimelineLayout {
        val now = Date()
        return TimelineLayout(
            lanes = emptyList(),
            timelineStart = now,
            timelineEnd = now,
            totalDuration = 0L,
            totalLanes = 0
        )
    }

    /**
     * Calculates the timeline bounds (start, end, duration).
     */
    private fun calculateTimelineBounds(events: List<Event>): TimelineBounds {
        val start = events.first().startDate
        val end = events.maxOf { it.endDate }
        val duration = end.time - start.time
        return TimelineBounds(start, end, duration)
    }

    /**
     * Assigns events to lanes using greedy algorithm.
     * Events are placed in the first available lane that doesn't conflict.
     * Optimized to handle edge cases and improve performance.
     */
    private fun assignEventsToLanes(events: List<Event>): List<List<Event>> {
        if (events.isEmpty()) return emptyList()

        val lanes = mutableListOf<MutableList<Event>>()

        events.forEach { event ->
            val availableLane = findAvailableLane(lanes, event)
            if (availableLane != null) {
                availableLane.add(event)
            } else {
                lanes.add(mutableListOf(event))
            }
        }

        return lanes
    }

    /**
     * Finds the first available lane for an event.
     * A lane is available if the last event in it ends before the new event starts.
     * Optimized for performance with early termination.
     */
    private fun findAvailableLane(lanes: List<MutableList<Event>>, event: Event): MutableList<Event>? {
        return lanes.firstOrNull { lane ->
            lane.isNotEmpty() && lane.last().endDate <= event.startDate
        }
    }

    /**
     * Creates positioned lanes with calculated event positions and widths.
     */
    private fun createPositionedLanes(
        lanes: List<List<Event>>,
        bounds: TimelineBounds
    ): List<TimelineLane> {
        return lanes.mapIndexed { laneIndex, laneEvents ->
            val positionedEvents = laneEvents.map { event ->
                TimelineEvent(
                    event = event,
                    laneIndex = laneIndex,
                    startPosition = calculateStartPosition(event.startDate, bounds),
                    width = calculateWidth(event, bounds),
                    duration = event.endDate.time - event.startDate.time
                )
            }

            TimelineLane(
                index = laneIndex,
                events = positionedEvents
            )
        }
    }

    /**
     * Calculates the start position of an event relative to the timeline.
     * Returns a value between 0.0 and 1.0.
     */
    private fun calculateStartPosition(eventStart: Date, bounds: TimelineBounds): Float {
        if (bounds.duration == 0L) return 0f
        val relativeStart = eventStart.time - bounds.start.time
        return (relativeStart.toFloat() / bounds.duration.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Calculates the width of an event relative to the timeline.
     * Returns a value between 0.0 and 1.0.
     * Handles edge cases like zero duration and invalid dates.
     */
    private fun calculateWidth(event: Event, bounds: TimelineBounds): Float {
        if (bounds.duration <= 0L) return 0f
        val eventDuration = event.endDate.time - event.startDate.time
        if (eventDuration <= 0L) return 0f
        return (eventDuration.toFloat() / bounds.duration.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Internal data class for timeline bounds calculation.
     */
    private data class TimelineBounds(
        val start: Date,
        val end: Date,
        val duration: Long
    )
}
