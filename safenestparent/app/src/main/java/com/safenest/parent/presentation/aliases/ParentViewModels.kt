package com.safenest.parent.presentation.aliases

import com.safenest.parent.presentation.activity.ActivityViewModel
import com.safenest.parent.presentation.alerts.AlertsViewModel
import com.safenest.parent.presentation.home.HomeViewModel
import com.safenest.parent.presentation.location.LocationViewModel

/**
 * Typealiases mapping standard ViewModel names requested by Parent App PM specs
 * to their concrete presentation implementation classes.
 */
typealias DashboardViewModel = HomeViewModel
typealias ChildDetailViewModel = ActivityViewModel
typealias MapViewModel = LocationViewModel
typealias AlertViewModel = AlertsViewModel
