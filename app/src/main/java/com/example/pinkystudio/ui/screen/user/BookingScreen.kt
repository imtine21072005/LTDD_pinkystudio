package com.example.pinkystudio.ui.screen.user

import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.pinkystudio.R
import com.example.pinkystudio.data.model.Booking
import com.example.pinkystudio.data.model.Concept
import com.example.pinkystudio.data.model.User
import com.example.pinkystudio.data.repository.BookingRepository
import com.example.pinkystudio.data.repository.ChatRepository
import com.example.pinkystudio.data.source.firebase.FirebaseConceptSource
import com.example.pinkystudio.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class BookingViewModel : ViewModel() {
    private val _bookedConcepts = mutableStateOf<List<Pair<Booking, Concept>>>(emptyList())
    val bookedConcepts: State<List<Pair<Booking, Concept>>> = _bookedConcepts

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private val db = FirebaseFirestore.getInstance()
    private val user = FirebaseAuth.getInstance().currentUser
    private val firebaseConceptSource = FirebaseConceptSource()

    init {
        loadBookings()
    }

    fun loadBookings() {
        if (user == null) {
            _errorMessage.value = "Vui lòng đăng nhập để xem danh sách Concept đã đặt."
            _bookedConcepts.value = emptyList()
            Log.w("BookingViewModel", "Người dùng chưa đăng nhập")
            return
        }

        viewModelScope.launch {
            try {
                Log.d("BookingViewModel", "Đang tải đặt chỗ cho người dùng: ${user.uid}")
                val bookingsSnapshot = db.collection("bookings")
                    .whereEqualTo("userId", user.uid)
                    .get()
                    .await()

                val bookings = bookingsSnapshot.documents.mapNotNull { doc ->
                    doc.toObject(Booking::class.java)?.copy(id = doc.id)
                }
                Log.d("BookingViewModel", "Đã lấy được ${bookings.size} đặt chỗ")

                val bookingConceptPairs = bookings.mapNotNull { booking ->
                    try {
                        val concept = booking.conceptId?.let { conceptId ->
                            firebaseConceptSource.getConceptById(conceptId)?.also {
                                Log.d("BookingViewModel", "Đã lấy Concept: $conceptId - ${it.title}")
                            }
                        }
                        if (concept != null) Pair(booking, concept) else null
                    } catch (e: Exception) {
                        Log.e("BookingViewModel", "Lỗi khi lấy Concept ${booking.conceptId}: ${e.message}", e)
                        null
                    }
                }

                _bookedConcepts.value = bookingConceptPairs
                _errorMessage.value = when {
                    bookingConceptPairs.isEmpty() && bookings.isNotEmpty() -> {
                        "Không tìm thấy Concept trong danh sách đã đặt."
                    }
                    bookings.isEmpty() -> {
                        "Bạn chưa đặt Concept nào."
                    }
                    else -> null
                }
            } catch (e: Exception) {
                _errorMessage.value = "Lỗi khi tải danh sách Concept: ${e.message}"
                Log.e("BookingViewModel", "Lỗi khi tải đặt chỗ: ${e.message}", e)
                _bookedConcepts.value = emptyList()
            }
        }
    }

    fun removeBooking(bookingId: String) {
        if (user == null) {
            _errorMessage.value = "Vui lòng đăng nhập để xóa đặt chỗ."
            Log.w("BookingViewModel", "Người dùng chưa đăng nhập")
            return
        }

        viewModelScope.launch {
            try {
                Log.d("BookingViewModel", "Đang xóa đặt chỗ: $bookingId")
                val bookingDoc = db.collection("bookings").document(bookingId).get().await()
                if (bookingDoc.exists()) {
                    val conceptId = bookingDoc.getString("conceptId")
                    db.collection("bookings").document(bookingId).delete().await()

                    if (conceptId != null) {
                        db.collection("users").document(user.uid)
                            .update("booking", FieldValue.arrayRemove(conceptId))
                            .await()
                    }
                }

                _bookedConcepts.value = _bookedConcepts.value.filter { it.first.id != bookingId }
                _errorMessage.value = null
                Log.d("BookingViewModel", "Đã xóa thành công đặt chỗ: $bookingId")
            } catch (e: Exception) {
                _errorMessage.value = "Lỗi khi xóa đặt chỗ: ${e.message}"
                Log.e("BookingViewModel", "Lỗi khi xóa đặt chỗ: ${e.message}", e)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavHostController,
    viewModel: BookingViewModel = viewModel()
) {
    val bookedConcepts by viewModel.bookedConcepts
    val errorMessage by viewModel.errorMessage
    var isLoading by remember { mutableStateOf(true) }
    val snackbarHostState = remember { SnackbarHostState() }
    val currentUser = FirebaseAuth.getInstance().currentUser

    var user by remember { mutableStateOf<User?>(null) }
    var isUserLoading by remember { mutableStateOf(true) }
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()

    LaunchedEffect(Unit) {
        try {
            auth.currentUser?.uid?.let { uid ->
                val snapshot = db.collection("users").document(uid).get().await()
                user = snapshot.toObject(User::class.java)
            }
        } catch (e: Exception) {
            Log.e("BookingScreen", "Lỗi khi lấy thông tin người dùng: ${e.message}")
        } finally {
            isUserLoading = false
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadBookings()
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Danh sách concept đã đặt") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Trang chủ") },
                    label = { Text("Trang chủ") },
                    selected = false,
                    onClick = { navController.navigate("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Bookmark, contentDescription = "Đặt chỗ") },
                    label = { Text("Đặt chỗ") },
                    selected = true,
                    onClick = { navController.navigate("booking") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = "Yêu thích") },
                    label = { Text("Yêu thích") },
                    selected = false,
                    onClick = { navController.navigate("favorite") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Tài khoản") },
                    label = { Text("Tài khoản") },
                    selected = false,
                    onClick = {
                        if (currentUser != null) {
                            navController.navigate("accountdetail")
                        } else {
                            navController.navigate("login")
                        }
                    }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF8CCAEA),
                            Color(0xFFBFADFF)
                        )
                    )
                )
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                errorMessage != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = errorMessage ?: "Lỗi không xác định",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = {
                            isLoading = true
                            viewModel.loadBookings()
                        }) {
                            Text("Thử lại")
                        }
                    }
                }
                bookedConcepts.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Bạn chưa đặt concept nào.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        items(bookedConcepts, key = { (booking, _) -> booking.id }) { (booking, concept) ->
                            val alpha by animateFloatAsState(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 300)
                            )
                            BookingConceptItem(
                                navController = navController,
                                booking = booking,
                                concept = concept,
                                onRemoveBooking = { viewModel.removeBooking(booking.id) },
                                snackbarHostState = snackbarHostState,
                                modifier = Modifier.graphicsLayer { this.alpha = alpha }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookingConceptItem(
    navController: NavHostController,
    booking: Booking,
    concept: Concept,
    onRemoveBooking: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val chatRepository = ChatRepository()
    val bookingRepository = BookingRepository()

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Xóa đặt chỗ") },
            text = { Text("Bạn có chắc muốn xóa đặt chỗ cho concept ${concept.title ?: "Không xác định"}?") },
            confirmButton = {
                TextButton(onClick = {
                    onRemoveBooking()
                    showDialog = false
                }) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, MaterialTheme.shapes.medium)
            .clickable {
                concept.id?.let { id ->
                    try {
                        Log.d("BookingConceptItem", "Điều hướng đến ${Screen.ConceptDetail.createRoute(id)}")
                        navController.navigate(Screen.ConceptDetail.createRoute(id))
                    } catch (e: Exception) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Lỗi điều hướng: ${e.message}")
                        }
                    }
                } ?: run {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("ID concept không hợp lệ")
                    }
                }
            },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(concept.imageUrl ?: "")
                        .size(100)
                        .placeholder(R.drawable.placeholder)
                        .error(R.drawable.placeholder)
                        .build()
                ),
                contentDescription = concept.title,
                modifier = Modifier
                    .size(100.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = concept.title ?: "Concept không xác định",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = concept.location ?: "Vị trí không xác định",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${booking.totalPrice.let { "%,.0f".format(it) } ?: "0"} VNĐ",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Đã đặt",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF4CAF50)
            )
            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = {
                coroutineScope.launch {
                    val currentUser = FirebaseAuth.getInstance().currentUser
                    if (currentUser != null) {
                        val chatId = booking.chatId ?: booking.id
                        if (booking.chatId == null) {
                            val newChatId = chatRepository.createChatForUserAndAdmin(
                                userId = currentUser.uid,
                                bookingId = booking.id
                            )
                            if (newChatId != null) {
                                bookingRepository.updateBookingChatId(booking.id, newChatId)
                            }
                        }
                        navController.navigate("chat_screen/$chatId")
                    } else {
                        snackbarHostState.showSnackbar("Vui lòng đăng nhập để trò chuyện")
                    }
                }
            }) {
                Icon(
                    imageVector = Icons.Filled.Message,
                    contentDescription = "Liên hệ Admin",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

            IconButton(onClick = { showDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Xóa đặt chỗ",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}