package com.cgso.balaycadiznoneventsscheduler.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cgso.balaycadiznoneventsscheduler.data.model.AppUpdateInfo
import com.cgso.balaycadiznoneventsscheduler.data.model.EventBooking
import com.cgso.balaycadiznoneventsscheduler.data.model.EventCategory
import com.cgso.balaycadiznoneventsscheduler.data.model.EventStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.PaymentStatus
import com.cgso.balaycadiznoneventsscheduler.data.model.Venue
import com.cgso.balaycadiznoneventsscheduler.data.repository.AppUpdateRepository
import com.cgso.balaycadiznoneventsscheduler.data.repository.EventRepository
import com.cgso.balaycadiznoneventsscheduler.data.repository.VenueRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class PaymentFilter(val label: String) {
    ALL("All"),
    PENDING("Unpaid & Partial"),
    UNPAID("Unpaid"),
    PARTIAL("Partial"),
    PAID("Paid"),
    EXEMPT_OR_WAIVED("Exempt / Waived")
}

enum class NotificationTone {
    INFO,
    SUCCESS,
    ERROR
}

data class AppNotification(
    val message: String,
    val tone: NotificationTone = NotificationTone.INFO
)

data class ScheduleUiState(
    val isLoading: Boolean = true,
    val events: List<EventBooking> = emptyList(),
    val venues: List<Venue> = listOf(Venue.Default),
    val selectedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = null,
    val searchQuery: String = "",
    val categoryFilter: EventCategory? = null,
    val statusFilter: EventStatus? = null,
    val paymentFilter: PaymentFilter = PaymentFilter.ALL,
    val isMutating: Boolean = false,
    val errorMessage: String? = null,
    val notification: AppNotification? = null,
    val latestRelease: AppUpdateInfo? = null
) {
    val primaryVenue: Venue
        get() = venues.firstOrNull { it.id == Venue.DEFAULT_VENUE_ID } ?: venues.firstOrNull() ?: Venue.Default

    val eventsByDate: Map<LocalDate, List<EventBooking>>
        get() {
            val map = mutableMapOf<LocalDate, MutableList<EventBooking>>()
            events.asSequence()
                .filter { it.status != EventStatus.CANCELLED }
                .forEach { event ->
                    event.coveredDates().forEach { date ->
                        map.getOrPut(date) { mutableListOf() }.add(event)
                    }
                }
            return map
        }

    val filteredScheduleEvents: List<EventBooking>
        get() = events.filter { event ->
            val matchesDate = selectedDate == null || event.coversDate(selectedDate)
            val matchesCategory = categoryFilter == null || event.category == categoryFilter
            val matchesStatus = statusFilter == null || event.status == statusFilter
            val query = searchQuery.trim().lowercase()
            val matchesQuery = query.isEmpty() ||
                event.title.lowercase().contains(query) ||
                event.organizer.lowercase().contains(query) ||
                event.contactInfo.lowercase().contains(query) ||
                event.orNumber.orEmpty().lowercase().contains(query)
            matchesDate && matchesCategory && matchesStatus && matchesQuery
        }

    val upcomingActiveCount: Int
        get() {
            val today = LocalDate.now()
            return events.count {
                it.status != EventStatus.CANCELLED && !it.startLocalDate().isBefore(today)
            }
        }

    val governmentActiveCount: Int
        get() = events.count {
            it.status != EventStatus.CANCELLED && it.category == EventCategory.GOVERNMENT
        }

    val privateActiveCount: Int
        get() = events.count {
            it.status != EventStatus.CANCELLED && it.category == EventCategory.PRIVATE
        }

    val totalCollected: Double
        get() = events
            .filter { it.status != EventStatus.CANCELLED }
            .sumOf { it.amountPaid }

    val totalOutstandingBalance: Double
        get() = events.sumOf { it.balanceDue }

    val pendingPaymentsCount: Int
        get() = events.count {
            it.status != EventStatus.CANCELLED && it.paymentStatus.requiresCollection
        }

    val filteredPaymentEvents: List<EventBooking>
        get() = events
            .filter { event ->
                when (paymentFilter) {
                    PaymentFilter.ALL -> true
                    PaymentFilter.PENDING -> event.status != EventStatus.CANCELLED && event.paymentStatus.requiresCollection
                    PaymentFilter.UNPAID -> event.status != EventStatus.CANCELLED && event.paymentStatus == PaymentStatus.UNPAID
                    PaymentFilter.PARTIAL -> event.status != EventStatus.CANCELLED && event.paymentStatus == PaymentStatus.PARTIAL
                    PaymentFilter.PAID -> event.paymentStatus == PaymentStatus.PAID
                    PaymentFilter.EXEMPT_OR_WAIVED -> event.paymentStatus == PaymentStatus.EXEMPT || event.paymentStatus == PaymentStatus.WAIVED
                }
            }
            .sortedByDescending { it.startTime.seconds }
}

class ScheduleViewModel(
    private val eventRepository: EventRepository,
    private val venueRepository: VenueRepository,
    private val appUpdateRepository: AppUpdateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private var eventsJob: Job? = null

    init {
        subscribeToEvents(autoRetryOnPermissionDenied = true)

        viewModelScope.launch {
            venueRepository.observeVenues().collect { venues ->
                _uiState.update { it.copy(venues = venues) }
            }
        }

        viewModelScope.launch {
            appUpdateRepository.observeLatestRelease().collect { release ->
                _uiState.update { it.copy(latestRelease = release) }
            }
        }
    }

    fun retryLoadEvents() {
        subscribeToEvents(autoRetryOnPermissionDenied = false)
    }

    private fun subscribeToEvents(autoRetryOnPermissionDenied: Boolean) {
        eventsJob?.cancel()
        eventsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            var retriedPermission = !autoRetryOnPermissionDenied

            while (true) {
                var shouldRetry = false
                eventRepository.observeEvents().collect { result ->
                    result.onSuccess { events ->
                        retriedPermission = true
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                events = events,
                                errorMessage = null
                            )
                        }
                    }.onFailure { error ->
                        val isPermissionDenied = (error as? FirebaseFirestoreException)?.code ==
                            FirebaseFirestoreException.Code.PERMISSION_DENIED
                        if (isPermissionDenied && !retriedPermission) {
                            retriedPermission = true
                            shouldRetry = true
                        } else {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    errorMessage = if (isPermissionDenied) {
                                        "Permission denied reading schedules. Make sure your account is active in office_members and Firestore rules are published."
                                    } else {
                                        error.localizedMessage ?: "Failed to load events."
                                    }
                                )
                            }
                        }
                    }
                }
                if (!shouldRetry) break
                delay(900L)
            }
        }
    }

    fun getEventById(eventId: String): EventBooking? =
        _uiState.value.events.firstOrNull { it.id == eventId }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onSelectCategoryFilter(category: EventCategory?) {
        _uiState.update { it.copy(categoryFilter = category) }
    }

    fun onSelectStatusFilter(status: EventStatus?) {
        _uiState.update { it.copy(statusFilter = status) }
    }

    fun onSelectPaymentFilter(filter: PaymentFilter) {
        _uiState.update { it.copy(paymentFilter = filter) }
    }

    fun onSelectDate(date: LocalDate?) {
        _uiState.update { current ->
            val toggled = if (current.selectedDate == date) null else date
            current.copy(
                selectedDate = toggled,
                selectedMonth = toggled?.let { YearMonth.from(it) } ?: current.selectedMonth
            )
        }
    }

    fun onChangeMonth(deltaMonths: Long) {
        _uiState.update { it.copy(selectedMonth = it.selectedMonth.plusMonths(deltaMonths)) }
    }

    fun onResetToToday() {
        _uiState.update {
            it.copy(
                selectedMonth = YearMonth.now(),
                selectedDate = null
            )
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(notification = null) }
    }

    fun findConflictingEvents(
        venueId: String,
        start: Timestamp,
        end: Timestamp,
        excludeEventId: String? = null
    ): List<EventBooking> {
        return _uiState.value.events.filter { existing ->
            existing.id != excludeEventId &&
                existing.venueId == venueId &&
                existing.overlapsWith(start, end)
        }
    }

    fun saveEvent(
        event: EventBooking,
        currentUserUid: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            val result = if (event.id.isBlank()) {
                eventRepository.createEvent(event, currentUserUid)
            } else {
                eventRepository.updateEvent(event).map { event.id }
            }
            result.onSuccess { savedId ->
                _uiState.update {
                    it.copy(
                        isMutating = false,
                        notification = AppNotification(
                            message = if (event.id.isBlank()) "Event scheduled successfully." else "Event updated successfully.",
                            tone = NotificationTone.SUCCESS
                        )
                    )
                }
                onSuccess(savedId)
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isMutating = false,
                        notification = AppNotification(
                            message = error.message ?: "Failed to save event.",
                            tone = NotificationTone.ERROR
                        )
                    )
                }
            }
        }
    }

    fun updateEventStatus(event: EventBooking, newStatus: EventStatus) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            eventRepository.updateEventStatus(event, newStatus)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = "Status updated to ${newStatus.label}.",
                                tone = NotificationTone.SUCCESS
                            )
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = error.message ?: "Failed to update status.",
                                tone = NotificationTone.ERROR
                            )
                        )
                    }
                }
        }
    }

    fun recordPayment(
        event: EventBooking,
        amountDue: Double,
        amountPaid: Double,
        paymentStatus: PaymentStatus,
        orNumber: String?,
        paymentDate: Timestamp?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            eventRepository.recordPayment(
                existingEvent = event,
                amountDue = amountDue,
                amountPaid = amountPaid,
                paymentStatus = paymentStatus,
                orNumber = orNumber,
                paymentDate = paymentDate
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isMutating = false,
                        notification = AppNotification(
                            message = "Payment details recorded.",
                            tone = NotificationTone.SUCCESS
                        )
                    )
                }
                onSuccess()
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isMutating = false,
                        notification = AppNotification(
                            message = error.message ?: "Failed to update payment.",
                            tone = NotificationTone.ERROR
                        )
                    )
                }
            }
        }
    }

    fun deleteEvent(eventId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            eventRepository.deleteEvent(eventId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = "Event deleted.",
                                tone = NotificationTone.SUCCESS
                            )
                        )
                    }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = error.message ?: "Failed to delete event.",
                                tone = NotificationTone.ERROR
                            )
                        )
                    }
                }
        }
    }

    fun saveVenue(venue: Venue, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            venueRepository.saveVenue(venue)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = "Venue settings saved.",
                                tone = NotificationTone.SUCCESS
                            )
                        )
                    }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = error.message ?: "Failed to save venue settings.",
                                tone = NotificationTone.ERROR
                            )
                        )
                    }
                }
        }
    }

    fun publishAppUpdate(updateInfo: AppUpdateInfo, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            appUpdateRepository.publishRelease(updateInfo)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = "Published update v${updateInfo.latestVersionName} to CGSO team.",
                                tone = NotificationTone.SUCCESS
                            )
                        )
                    }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notification = AppNotification(
                                message = error.message ?: "Failed to publish update.",
                                tone = NotificationTone.ERROR
                            )
                        )
                    }
                }
        }
    }

    class Factory(
        private val eventRepository: EventRepository,
        private val venueRepository: VenueRepository,
        private val appUpdateRepository: AppUpdateRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ScheduleViewModel(eventRepository, venueRepository, appUpdateRepository) as T
        }
    }
}
