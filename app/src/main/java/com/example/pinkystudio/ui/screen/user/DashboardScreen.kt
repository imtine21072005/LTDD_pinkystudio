package com.example.pinkystudio.ui.screen.user

import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.graphicsLayer
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.pinkystudio.R
import com.example.pinkystudio.data.model.Banner
import com.example.pinkystudio.data.model.Concept
import com.example.pinkystudio.data.model.User
import com.example.pinkystudio.data.repository.BannerRepository
import com.example.pinkystudio.data.source.firebase.FirebaseConceptSource
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.delay
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import com.example.pinkystudio.navigation.Screen
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavHostController) {
    val firebaseConceptSource = FirebaseConceptSource()
    val bannerRepository = BannerRepository()
    val db = FirebaseFirestore.getInstance()
    val auth = Firebase.auth
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentUser = FirebaseAuth.getInstance().currentUser

    var user by remember { mutableStateOf<User?>(null) }
    var concepts by remember { mutableStateOf<List<Concept>>(emptyList()) }
    var banners by remember { mutableStateOf<List<Banner>>(emptyList()) }

    var isUserLoading by remember { mutableStateOf(true) }
    var isConceptLoading by remember { mutableStateOf(true) }
    var isBannerLoading by remember { mutableStateOf(true) }
    var bannerError by remember { mutableStateOf<String?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var sortOption by remember { mutableStateOf("Mặc định") }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                auth.currentUser?.uid?.let { uid ->
                    val snapshot = db.collection("users").document(uid).get().await()
                    user = snapshot.toObject(User::class.java)
                }
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Error getting user information: ${e.message}")
            } finally {
                isUserLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                concepts = firebaseConceptSource.getAllConcepts()
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Error when getting concept list: ${e.message}")
            } finally {
                isConceptLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                banners = bannerRepository.getAllBanners()
                bannerError = null
            } catch (e: Exception) {
                bannerError = "Error when getting banner list: ${e.message}"
                snackbarHostState.showSnackbar(bannerError!!)
            } finally {
                isBannerLoading = false
            }
        }
    }

    fun retryBanners() {
        coroutineScope.launch {
            isBannerLoading = true
            bannerError = null
            try {
                banners = bannerRepository.getAllBanners()
            } catch (e: Exception) {
                bannerError = "Error when getting banner list: ${e.message}"
                snackbarHostState.showSnackbar(bannerError!!)
            } finally {
                isBannerLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isUserLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(40.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Image(
                                painter = rememberAsyncImagePainter(
                                    model = user?.avatarUrl ?: "",
                                    placeholder = painterResource(R.drawable.placeholder),
                                    error = painterResource(R.drawable.placeholder)
                                ),
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                    .clickable { navController.navigate("accountdetail") }
                            )
                            Text(
                                text = "Hi, ${user?.name ?: "Guest"}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                },
                actions = {
                    Image(
                        painter = painterResource(R.drawable.pinkystudio),
                        contentDescription = "Logo Studio",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .shadow(4.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Home, contentDescription = "dashboard") },
                    label = { Text("Home") },
                    selected = true,
                    onClick = { navController.navigate("dashboard") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Bookmark, contentDescription = "Bookings") },
                    label = { Text("Bookings") },
                    selected = false,
                    onClick = { navController.navigate("booking") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = "Favorites") },
                    label = { Text("Favorites") },
                    selected = false,
                    onClick = { navController.navigate("favorite") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Account") },
                    label = { Text("Account") },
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
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF81BFC7), Color(0xFFD0B5FF))
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                when {
                    isBannerLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    bannerError != null -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = bannerError!!,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { retryBanners() }) {
                                Text("Retry")
                            }
                        }
                    }
                    banners.isEmpty() -> {
                        Text(
                            text = "There are no banners to display.",
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    }
                    else -> {
                        val pagerState = rememberPagerState(pageCount = { banners.size })
                        val bannerAlpha by animateFloatAsState(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 500)
                        )

                        LaunchedEffect(pagerState, banners) {
                            if (banners.isNotEmpty()) {
                                while (true) {
                                    delay(3000)
                                    val nextPage = (pagerState.currentPage + 1) % banners.size
                                    pagerState.animateScrollToPage(nextPage)
                                }
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .graphicsLayer { alpha = bannerAlpha }
                        ) { page ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .shadow(4.dp)
                            ) {
                                Image(
                                    painter = rememberAsyncImagePainter(
                                        model = banners[page].imageUrl,
                                        placeholder = painterResource(R.drawable.placeholder),
                                        error = painterResource(R.drawable.placeholder)
                                    ),
                                    contentDescription = "Banner ${page + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                var sortExpanded by remember { mutableStateOf(false) }
                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search concept...") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { sortExpanded = !sortExpanded },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Arrange",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.secondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = MaterialTheme.colorScheme.secondary
                        )
                    )

                    DropdownMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .width(200.dp)
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Default") },
                            onClick = {
                                sortOption = "Default"
                                sortExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: Low to High") },
                            onClick = {
                                sortOption = "Price: Low to High"
                                sortExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: High to Low") },
                            onClick = {
                                sortOption = "Price: High to Low"
                                sortExpanded = false
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Danh sách concept
                if (isConceptLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    // Lọc và sắp xếp concept
                    val filteredConcepts = concepts.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                                it.description.contains(searchQuery, ignoreCase = true) ||
                                it.location.contains(searchQuery, ignoreCase = true)
                    }.sortedWith(
                        when (sortOption) {
                            "Price: Low to High" -> compareBy { it.price }
                            "Price: High to Low" -> compareByDescending { it.price }
                            else -> compareBy { it.title }
                        }
                    )

                    if (filteredConcepts.isEmpty()) {
                        Text(
                            text = "No concepts found.",
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(filteredConcepts) { concept ->
                                val cardAlpha by animateFloatAsState(
                                    targetValue = 1f,
                                    animationSpec = tween(durationMillis = 300)
                                )
                                ConceptCardUser(
                                    concept = concept,
                                    navController = navController,
                                    snackbarHostState = snackbarHostState,
                                    modifier = Modifier.graphicsLayer { alpha = cardAlpha }
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConceptCardUser(
    concept: Concept,
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (concept.id.isNotBlank()) {
                    try {
                        Log.d("ConceptCardUser", "Navigate to ${Screen.ConceptDetail.createRoute(concept.id)}")
                        navController.navigate(Screen.ConceptDetail.createRoute(concept.id))
                    } catch (e: Exception) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Navigation error: ${e.message}")
                        }
                        Log.e("ConceptCardUser", "Navigation error: ${e.message}", e)
                    }
                } else {
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("Invalid Concept ID")
                    }
                    Log.e("ConceptCardUser", "Invalid Concept ID: ${concept.id}")
                }
            },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(
                    model = concept.imageUrl,
                    placeholder = painterResource(R.drawable.placeholder),
                    error = painterResource(R.drawable.placeholder)
                ),
                contentDescription = concept.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column {
                Text(
                    text = concept.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = concept.location,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                StarRating(rating = concept.rating)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${concept.price} VNĐ",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun StarRating(
    rating: Double,
    maxStars: Int = 5,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (i in 1..maxStars) {
            val starValue = i.toDouble()
            val icon = when {
                rating >= starValue -> Icons.Filled.Star
                rating >= starValue - 0.5 -> Icons.Filled.StarHalf
                else -> Icons.Filled.StarBorder
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFFFD700),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}