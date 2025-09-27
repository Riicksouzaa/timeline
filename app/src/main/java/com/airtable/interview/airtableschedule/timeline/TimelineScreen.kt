package com.airtable.interview.airtableschedule.timeline

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airtable.interview.airtableschedule.timeline.presentation.TimelineScreen as PresentationTimelineScreen

/**
 * A screen that displays a timeline of events in swimlanes format.
 * This is the main entry point for the timeline screen.
 */
@Composable
fun TimelineScreen(
    viewModel: TimelineViewModel = viewModel()
) {
    PresentationTimelineScreen(
        viewModel = viewModel
    )
}
