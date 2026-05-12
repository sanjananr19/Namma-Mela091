package com.example.namma_mela.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.namma_mela.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BookingTicket(
    val dramaTitle: String,
    val seats: List<String>,
    val totalAmount: Int,
    val bookingId: String = "TKT-${System.currentTimeMillis() % 10000}"
)

class MelaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = MelaDatabase.getDatabase(application).melaDao()

    val allDramas: StateFlow<List<Drama>> = dao.getAllDramas()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentDrama = MutableStateFlow<Drama?>(null)
    val currentDrama: StateFlow<Drama?> = _currentDrama.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val seats: StateFlow<List<Seat>> = _currentDrama
        .filterNotNull()
        .flatMapLatest { drama -> dao.getSeatsForDrama(drama.title) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSeatIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedSeatIds: StateFlow<Set<String>> = _selectedSeatIds.asStateFlow()

    private val _lastTicket = MutableStateFlow<BookingTicket?>(null)
    val lastTicket: StateFlow<BookingTicket?> = _lastTicket.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val comments: StateFlow<List<FanComment>> = _currentDrama
        .filterNotNull()
        .flatMapLatest { drama -> dao.getCommentsForDrama(drama.title) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<User>> = dao.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            dao.insertUser(User("admin@mela.com", "admin123"))
            dao.deleteAllDramas()

            val curatedDramas = listOf(
                Drama(
                    "Sri Krishna Sandhana",
                    "https://s3.ap-southeast-1.amazonaws.com/images.asianage.com/images/aa-Cover-rerp7g8h4ku6ndclr5fcoo24n7-20161129010039.Medi.jpeg",
                    "4 Hours",
                    "The epic diplomatic mission of Lord Krishna to the Kaurava court. A masterclass in dialogue and emotion.",
                    "TODAY",
                    cast = listOf(
                        CastMember("Tusshar Kapoor", "Lord Krishna", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=300&auto=format&fit=crop"),
                        CastMember("Zayed Khan", "Duryodhana", "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?q=80&w=300&auto=format&fit=crop"),
                        CastMember("Uday Chopra", "Shakuni", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?q=80&w=300&auto=format&fit=crop")
                    )
                ),
                Drama(
                    "Veera Abhimanyu",
                    "https://preview.redd.it/abhimanyu-the-warrior-who-entered-the-chakravyuh-knowing-he-v0-n773agdy7wlf1.jpeg?auto=webp&s=cae492a4746829b8aaf35a94127d557b7c8bd000",
                    "3.5 Hours",
                    "The heroic and tragic stand of young Abhimanyu in the Chakravyuha. Experience the valor of the youngest warrior.",
                    "TOMORROW",
                    cast = listOf(
                        CastMember("Harman Baweja", "Abhimanyu", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?q=80&w=300&auto=format&fit=crop"),
                        CastMember("Fardeen Khan", "Arjuna", "https://images.unsplash.com/photo-1566492031773-4f4e44671857?q=80&w=300&auto=format&fit=crop"),
                        CastMember("Dino Morea", "Karna", "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?q=80&w=300&auto=format&fit=crop")
                    )
                ),
                Drama(
                    "Bhakta Prahlada",
                    "https://i.scdn.co/image/ab67616d0000b2735bb732386445a44e9bb01a04",
                    "3 Hours",
                    "The unwavering devotion of child Prahlada and the terrifying yet divine avatar of Lord Narasimha.",
                    "DAY AFTER",
                    cast = listOf(
                        CastMember("Mimoh Chakraborty", "Prahlada", "https://images.unsplash.com/photo-1504257432389-52343af06ae3?q=80&w=300&auto=format&fit=crop"),
                        CastMember("Sahil Khan", "Hiranyakashipu", "https://i.pravatar.cc/150?u=sahil"),
                        CastMember("Ashmit Patel", "Lord Narasimha", "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?q=80&w=300&auto=format&fit=crop")
                    )
                )
            )
            
            curatedDramas.forEachIndexed { index, drama ->
                dao.insertDrama(drama)
                if (dao.getSeatCountForDrama(drama.title) == 0) {
                    val initialSeats = (1..5).flatMap { r ->
                        (1..6).map { c ->
                            val isPreBooked = when(index) {
                                0 -> r == 1 && (c == 1 || c == 2)
                                1 -> r == 2 && (c == 3 || c == 4)
                                2 -> r == 3 && (c == 5 || c == 6)
                                else -> false
                            }
                            Seat(id = "${'A' + r - 1}$c", dramaTitle = drama.title, row = r, column = c, isReserved = isPreBooked)
                        }
                    }
                    dao.insertSeats(initialSeats)
                }
            }
        }
    }

    fun selectDrama(drama: Drama) {
        _currentDrama.value = drama
        _selectedSeatIds.value = emptySet()
        _lastTicket.value = null
    }

    fun toggleSeatSelection(seat: Seat) {
        if (seat.isReserved) return
        val current = _selectedSeatIds.value
        if (current.contains(seat.id)) {
            _selectedSeatIds.value = current - seat.id
        } else {
            _selectedSeatIds.value = current + seat.id
        }
    }

    fun confirmBooking(onSuccess: () -> Unit) {
        val drama = _currentDrama.value ?: return
        val selectedIds = _selectedSeatIds.value
        if (selectedIds.isEmpty()) return

        viewModelScope.launch {
            val allSeats = dao.getSeatsForDrama(drama.title).first()
            val selectedSeatsList = allSeats.filter { selectedIds.contains(it.id) }
            
            selectedSeatsList.forEach { seat ->
                dao.updateSeat(seat.copy(isReserved = true))
            }

            _lastTicket.value = BookingTicket(
                dramaTitle = drama.title,
                seats = selectedIds.toList().sorted(),
                totalAmount = selectedIds.size * 150
            )

            _selectedSeatIds.value = emptySet()
            onSuccess()
        }
    }

    fun clearTicket() {
        _lastTicket.value = null
    }

    fun addOrUpdateDrama(drama: Drama) {
        viewModelScope.launch {
            dao.insertDrama(drama)
            if (dao.getSeatCountForDrama(drama.title) == 0) {
                val initialSeats = (1..5).flatMap { r ->
                    (1..6).map { c ->
                        Seat(id = "${'A' + r - 1}$c", dramaTitle = drama.title, row = r, column = c)
                    }
                }
                dao.insertSeats(initialSeats)
            }
        }
    }

    fun toggleSeatReservation(seat: Seat) {
        viewModelScope.launch {
            dao.updateSeat(seat.copy(isReserved = !seat.isReserved))
        }
    }

    fun clearAllSeats() {
        val drama = _currentDrama.value ?: return
        viewModelScope.launch {
            dao.clearReservationsForDrama(drama.title)
        }
    }

    fun deleteDrama(drama: Drama) {
        viewModelScope.launch { dao.deleteDrama(drama) }
    }

    fun addComment(author: String, text: String) {
        val drama = _currentDrama.value ?: return
        viewModelScope.launch {
            if (author.isNotBlank() && text.isNotBlank()) {
                dao.insertComment(FanComment(author = author, text = text, dramaTitle = drama.title))
            }
        }
    }

    suspend fun registerUser(user: User): Boolean {
        val normalizedEmail = user.email.trim().lowercase()
        val existing = dao.getUserByEmail(normalizedEmail)
        return if (existing == null) {
            dao.insertUser(user.copy(email = normalizedEmail))
            true
        } else false
    }

    suspend fun loginUser(email: String, pass: String): User? {
        val normalizedEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(normalizedEmail)
        return if (user != null && user.password == pass) user else null
    }

    suspend fun resetPassword(email: String, newPass: String): Boolean {
        val normalizedEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(normalizedEmail)
        return if (user != null) {
            dao.updateUser(user.copy(password = newPass))
            true
        } else false
    }
}
