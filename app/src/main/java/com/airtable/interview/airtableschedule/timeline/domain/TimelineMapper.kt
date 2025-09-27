package com.airtable.interview.airtableschedule.timeline.domain

import com.airtable.interview.airtableschedule.models.Event

/**
 * Maps raw events to timeline layout using the timeline calculator.
 * This abstraction allows for easy testing and different layout strategies.
 */
class TimelineMapper(
    private val calculator: TimelineCalculator = DefaultTimelineCalculator()
) {

    /**
     * Maps a list of events to a timeline layout.
     * @param events List of events to map
     * @return TimelineLayout with calculated lanes and positioning
     */
    fun mapToLayout(events: List<Event>): TimelineLayout {
        return calculator.calculateLayout(events)
    }

    /**
     * Maps a list of events to a timeline layout with custom calculator.
     * @param events List of events to map
     * @param calculator Custom timeline calculator to use
     * @return TimelineLayout with calculated lanes and positioning
     */
    fun mapToLayout(events: List<Event>, calculator: TimelineCalculator): TimelineLayout {
        return calculator.calculateLayout(events)
    }
}
