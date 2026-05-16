@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.mindmatrix.nammakelsa

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.mindmatrix.nammakelsa.data.SearchFilters
import com.mindmatrix.nammakelsa.data.SortBy
import com.mindmatrix.nammakelsa.data.WorkGallery
import com.mindmatrix.nammakelsa.data.Worker
import com.mindmatrix.nammakelsa.data.WorkerRating
import com.mindmatrix.nammakelsa.data.WorkerWithDistance
import com.mindmatrix.nammakelsa.ui.Background
import com.mindmatrix.nammakelsa.ui.Danger
import com.mindmatrix.nammakelsa.ui.Muted
import com.mindmatrix.nammakelsa.ui.NammaKelsaTheme
import com.mindmatrix.nammakelsa.ui.Primary
import com.mindmatrix.nammakelsa.ui.Secondary
import com.mindmatrix.nammakelsa.ui.Success
import com.mindmatrix.nammakelsa.utils.ImageHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NammaKelsaTheme {
                NammaKelsaApp()
            }
        }
    }
}

private enum class Screen {
    Splash, Onboarding, Main, Register, Gallery, Profile, Search, Detail, FullGallery, MapView, Settings
}

@Composable
private fun NammaKelsaApp(vm: NammaKelsaViewModel = viewModel()) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("namma_kelsa_prefs", Context.MODE_PRIVATE) }
    var screen by rememberSaveable { mutableStateOf(Screen.Splash) }
    var firstLaunch by remember { mutableStateOf(prefs.getBoolean("first_launch", true)) }
    val snackbar = remember { SnackbarHostState() }
    val message by vm.message.collectAsState()
    val activeWorker by vm.activeWorker.collectAsState()

    LaunchedEffect(message.text) {
        if (message.text.isNotBlank()) {
            snackbar.showSnackbar(message.text)
            vm.clearMessage()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).background(Background)) {
            when (screen) {
                Screen.Splash -> SplashScreen {
                    if (firstLaunch) {
                        screen = Screen.Onboarding
                    } else {
                        // If there's an active worker, go to their profile, otherwise go to main
                        screen = if (activeWorker != null) Screen.Profile else Screen.Main
                    }
                }
                Screen.Onboarding -> OnboardingScreen(
                    onWorker = {
                        prefs.edit().putBoolean("first_launch", false).apply()
                        firstLaunch = false
                        screen = Screen.Register
                    },
                    onCustomer = {
                        prefs.edit().putBoolean("first_launch", false).apply()
                        firstLaunch = false
                        screen = Screen.Search
                    },
                    onSkip = {
                        prefs.edit().putBoolean("first_launch", false).apply()
                        firstLaunch = false
                        screen = Screen.Main
                    }
                )
                Screen.Main -> MainRoleScreen(
                    onWorker = {
                        // Check if worker already has a profile
                        if (vm.activeWorker.value != null) {
                            screen = Screen.Profile
                        } else {
                            screen = Screen.Register
                        }
                    },
                    onCustomer = { screen = Screen.Search }
                )
                Screen.Register -> RegistrationScreen(
                    vm = vm,
                    onBack = { screen = Screen.Main },
                    onSaved = { screen = Screen.Gallery }
                )
                Screen.Gallery -> WorkGalleryScreen(
                    vm = vm,
                    onBack = { screen = Screen.Register },
                    onContinue = { screen = Screen.Profile }
                )
                Screen.Profile -> WorkerProfileScreen(
                    vm = vm,
                    onBack = { screen = Screen.Main },
                    onEdit = {
                        vm.activeWorker.value?.let(vm::editWorker)
                        screen = Screen.Register
                    },
                    onGallery = { screen = Screen.Gallery },
                    onSettings = { screen = Screen.Settings },
                    onFullGallery = { screen = Screen.FullGallery }
                )
                Screen.Search -> CustomerSearchScreen(
                    vm = vm,
                    onBack = { screen = Screen.Main },
                    onWorker = {
                        vm.selectWorker(it)
                        screen = Screen.Detail
                    },
                    onMap = { screen = Screen.MapView }
                )
                Screen.Detail -> WorkerDetailScreen(
                    vm = vm,
                    onBack = { screen = Screen.Search },
                    onGallery = { screen = Screen.FullGallery },
                    onMap = { screen = Screen.MapView }
                )
                Screen.FullGallery -> FullGalleryScreen(
                    vm = vm,
                    onBack = { screen = if (vm.selectedWorker.value != null) Screen.Detail else Screen.Profile }
                )
                Screen.MapView -> MapViewScreen(vm = vm, onBack = { screen = Screen.Search }) {
                    vm.selectWorker(it)
                    screen = Screen.Detail
                }
                Screen.Settings -> SettingsScreen(onBack = { screen = Screen.Profile }, onMain = { screen = Screen.Main })
            }
        }
    }
}

@Composable
private fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2_000)
        onDone()
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Primary, Color(0xFF134E4A)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            BrandMark(120.dp)
            Spacer(Modifier.height(20.dp))
            Text("Namma-Kelsa", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Dignity-First Labor Marketplace", color = Color.White.copy(alpha = 0.9f), fontStyle = FontStyle.Italic)
            Spacer(Modifier.height(48.dp))
            Text("MindMatrix VTU Internship Program", color = Color.White.copy(alpha = 0.8f))
            Text("Version 1.0.0", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun OnboardingScreen(onWorker: () -> Unit, onCustomer: () -> Unit, onSkip: () -> Unit) {
    var page by rememberSaveable { mutableStateOf(0) }
    val pages = listOf(
        Triple(Icons.Default.Build, "Welcome to Namma-Kelsa", "Connect skilled workers with customers directly."),
        Triple(Icons.Default.Person, "Create Your Digital Identity", "Showcase your skills, badges, and recent work photos."),
        Triple(Icons.Default.Search, "Find Skilled Workers Nearby", "Search by skill, availability, distance, rating, and daily rate."),
        Triple(Icons.Default.PhotoLibrary, "Get Started", "Workers build a portfolio. Customers see proof before calling.")
    )
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onSkip) { Text("Skip") }
        }
        Spacer(Modifier.weight(0.4f))
        Icon(pages[page].first, null, modifier = Modifier.size(180.dp), tint = Primary)
        Spacer(Modifier.height(24.dp))
        Text(pages[page].second, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(pages[page].third, color = Muted, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pages.indices.forEach { Dot(selected = it == page) }
        }
        Spacer(Modifier.height(24.dp))
        if (page == pages.lastIndex) {
            Button(onClick = onWorker, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("I'm a Worker") }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onCustomer, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("I'm a Customer") }
        } else {
            Button(onClick = { page++ }, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Next") }
        }
    }
}

@Composable
private fun MainRoleScreen(onWorker: () -> Unit, onCustomer: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Spacer(Modifier.height(24.dp))
            BrandMark(72.dp)
            Spacer(Modifier.height(12.dp))
            Text("Welcome to Namma-Kelsa", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("A local dignity-first marketplace for skilled work.", color = Muted)
        }
        item {
            RoleCard(Icons.Default.Build, "Register as Worker", "Create your profile, portfolio, and availability badge.", onWorker)
        }
        item {
            RoleCard(Icons.Default.Search, "Find Workers", "Search skilled labor nearby and contact directly.", onCustomer)
        }
    }
}

@Composable
private fun RegistrationScreen(vm: NammaKelsaViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val context = LocalContext.current
    val form by vm.form.collectAsState()
    val skills by vm.skills.collectAsState()
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        ImageHelper.compressImage(context, uri, "profile")?.let { path ->
            vm.updateForm { it.copy(profilePhotoUri = path) }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) cameraUri?.let { uri ->
            ImageHelper.compressImage(context, uri, "profile")?.let { path ->
                vm.updateForm { it.copy(profilePhotoUri = path) }
            }
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    ScreenChrome(title = if (form.workerId == 0L) "Worker Registration" else "Edit Profile", onBack = onBack) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(8.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    ProfileImage(form.profilePhotoUri, 120.dp)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = {
                            cameraUri = ImageHelper.createCameraUri(context)
                            cameraUri?.let { cameraLauncher.launch(it) }
                        }) {
                            Icon(Icons.Default.CameraAlt, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Camera")
                        }
                        OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) {
                            Icon(Icons.Default.PhotoLibrary, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Gallery")
                        }
                    }
                }
            }
            TextFieldValue("Full Name *", form.name) { vm.updateForm { f -> f.copy(name = it) } }
            TextFieldValue("Phone Number *", form.phoneNumber, KeyboardType.Phone) { vm.updateForm { f -> f.copy(phoneNumber = it) } }
            Text("Skill Type *", fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (skills.map { it.skillName }.ifEmpty { listOf("Plumber", "Electrician", "Painter", "Carpenter", "Mason", "Tiler") }).forEach { skill ->
                    FilterChip(
                        selected = form.skillType == skill,
                        onClick = { vm.updateForm { it.copy(skillType = skill) } },
                        label = { Text(skill) },
                        leadingIcon = if (form.skillType == skill) ({ Icon(Icons.Default.Build, null, Modifier.size(16.dp)) }) else null
                    )
                }
            }
            TextFieldValue("Daily Rate (INR) *", form.dailyRate, KeyboardType.Number) { vm.updateForm { f -> f.copy(dailyRate = it) } }
            TextFieldValue("Experience", form.experience, KeyboardType.Text) { vm.updateForm { f -> f.copy(experience = it) } }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(8.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Location *", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.applyCurrentLocationToForm() }) {
                            Icon(Icons.Default.LocationOn, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Current Location")
                        }
                        OutlinedButton(onClick = {
                            // Open Google Maps search view so user can pick an address
                            val gmmIntentUri = Uri.parse("geo:0,0?q=")
                            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                setPackage("com.google.android.apps.maps")
                            }
                            try {
                                if (mapIntent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(mapIntent)
                                } else {
                                    // fallback to browser if Maps app not present
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps")))
                                }
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(context, "Unable to open maps", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }) {
                            Text("Pick on Map")
                        }
                    }
                    TextFieldValue("Address", form.address) { vm.updateForm { f -> f.copy(address = it) } }
                }
            }
            OutlinedTextField(
                value = form.description,
                onValueChange = { vm.updateForm { f -> f.copy(description = it) } },
                label = { Text("About Yourself") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { vm.saveWorker { onSaved() } }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text(if (form.workerId == 0L) "Register" else "Save Changes")
            }
        }
    }
}

@Composable
private fun WorkGalleryScreen(vm: NammaKelsaViewModel, onBack: () -> Unit, onContinue: () -> Unit) {
    val context = LocalContext.current
    val workerId by vm.activeWorkerId.collectAsState()
    val photos by vm.activeGallery.collectAsState()
    var pendingDelete by remember { mutableStateOf<WorkGallery?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        uris.take(10 - photos.size).forEach { uri ->
            ImageHelper.compressImage(context, uri, "work")?.let { vm.addGalleryImage(workerId, it) }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) cameraUri?.let { uri ->
            ImageHelper.compressImage(context, uri, "work")?.let { vm.addGalleryImage(workerId, it) }
        }
    }

    pendingDelete?.let { photo ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete photo?") },
            text = { Text("This removes the work sample from your portfolio and local storage.") },
            confirmButton = { TextButton(onClick = { vm.deleteGalleryPhoto(photo); pendingDelete = null }) { Text("Delete", color = Danger) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    ScreenChrome(title = "Upload Recent Work", onBack = onBack) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Minimum 3 photos required. Add real photos from gallery or camera, then describe the work.", color = Muted)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(photos, key = { it.galleryId }) { photo ->
                    GalleryTile(photo = photo, onDelete = { pendingDelete = photo })
                }
                if (photos.size < 10) {
                    item {
                        AddPhotoTile {
                            imagePicker.launch("image/*")
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = {
                    cameraUri = ImageHelper.createCameraUri(context)
                    cameraUri?.let { cameraLauncher.launch(it) }
                }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.CameraAlt, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Camera")
                }
                Button(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PhotoLibrary, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }

            }
            Text("Photos: ${photos.size}/10", fontWeight = FontWeight.SemiBold)
            photos.forEach { photo ->
                OutlinedTextField(
                    value = photo.description,
                    onValueChange = { vm.updateGalleryDescription(photo, it) },
                    label = { Text("Description for photo ${photos.indexOf(photo) + 1}") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Button(
                onClick = onContinue,
                enabled = photos.size >= 3,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(if (photos.size >= 3) "Continue" else "Add ${3 - photos.size} more photo(s)")
            }
        }
    }
}

@Composable
private fun WorkerProfileScreen(
    vm: NammaKelsaViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onGallery: () -> Unit,
    onSettings: () -> Unit,
    onFullGallery: () -> Unit
) {
    val worker by vm.activeWorker.collectAsState()
    val photos by vm.activeGallery.collectAsState()
    val current = worker
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ScreenChrome(
        title = "Worker Profile",
        onBack = onBack
    ) {
        if (current == null) {
            EmptyState("No worker profile yet.", "Register as a worker to create your digital identity.")
        } else {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                ProfileImage(current.profilePhotoUri, 104.dp)
                Text(current.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                RatingLine(current.rating, current.totalRatings)
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(8.dp)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Available Today", fontWeight = FontWeight.Bold)
                            Text(if (current.isAvailableToday) "Customers can find you now" else "Hidden from available-only searches", color = Muted)
                        }
                        Switch(checked = current.isAvailableToday, onCheckedChange = { vm.setAvailability(current.workerId, it) })
                    }
                }
                InfoCard(current)
                SectionCard("About") { Text(current.description.ifBlank { "No description added yet." }) }
                SectionCard("Recent Work (${photos.size} photos)") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = photos.take(4)) { photo: WorkGallery ->
                            AsyncImage(
                                model = photo.photoUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onFullGallery)
                            )
                        }
                    }
                    TextButton(onClick = onFullGallery, enabled = photos.isNotEmpty()) { Text("View All Photos") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onEdit, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Edit, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profile")
                    }
                    OutlinedButton(onClick = onGallery, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Image, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Manage Gallery")
                    }
                }
                Button(onClick = { showDeleteConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Delete Account", color = Color.White)
                }
                OutlinedButton(onClick = {
                    vm.logout {
                        onBack()
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Logout")
                }
            }
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete Account?") },
                text = { Text("This will permanently remove your profile and all your data. This action cannot be undone.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirm = false
                        val currentWorker = vm.activeWorker.value
                        currentWorker?.let {
                            vm.deleteWorker(it.workerId) {
                                onBack()
                            }
                        }
                    }) { Text("Delete", color = Color.Red) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerSearchScreen(vm: NammaKelsaViewModel, onBack: () -> Unit, onWorker: (Long) -> Unit, onMap: () -> Unit) {
    val context = LocalContext.current
    val results by vm.searchResults.collectAsState()
    val filters by vm.filters.collectAsState()
    val query by vm.query.collectAsState()
    val skills by vm.skills.collectAsState()
    var showFilters by remember { mutableStateOf(false) }
    if (showFilters) {
        FilterSheet(filters = filters, onDismiss = { showFilters = false }) {
            vm.setFilter { it }
            showFilters = false
        }
    }
    ScreenChrome(title = "Search Workers", onBack = onBack, actions = {
        IconButton(onClick = {
            // Open Google Maps to show current location
            val gmmIntentUri = Uri.parse("geo:0,0?q=")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                setPackage("com.google.android.apps.maps")
            }
            try {
                if (mapIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(mapIntent)
                } else {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps")))
                }
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "Unable to open maps", android.widget.Toast.LENGTH_SHORT).show()
            }
        }) { Icon(Icons.Default.Map, null) }
    }) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                label = { Text("Search by skill, name, or area") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showFilters = true }) { Text("Filters") }
            }
            // Three sort toggle buttons for Rating, Distance, and Price
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.toggleRatingSort() }, modifier = Modifier.fillMaxWidth()) {
                    val label = if (filters.ratingAsc) "Rating ↑ (Low to High)" else "Rating ↓ (High to Low)"
                    Text(label)
                }
                OutlinedButton(onClick = { vm.toggleDistanceSort() }, modifier = Modifier.fillMaxWidth()) {
                    val label = if (filters.distanceAsc) "Distance ↑ (Nearby)" else "Distance ↓ (Far)"
                    Text(label)
                }
                OutlinedButton(onClick = { vm.togglePriceSort() }, modifier = Modifier.fillMaxWidth()) {
                    val label = if (filters.priceAsc) "Price ↑ (Low to High)" else "Price ↓ (High to Low)"
                    Text(label)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { SkillChip("All", filters.skillType == "All") { vm.setFilter { it.copy(skillType = "All") } } }
                items(skills.map { it.skillName }.ifEmpty { listOf("Plumber", "Electrician", "Painter", "Carpenter", "Mason") }) { skill ->
                    SkillChip(skill, filters.skillType == skill) { vm.setFilter { it.copy(skillType = skill) } }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Available now", modifier = Modifier.weight(1f))
                Switch(checked = filters.availableOnly, onCheckedChange = { checked -> vm.setFilter { it.copy(availableOnly = checked) } })
            }
            Text("Found ${results.size} workers nearby", fontWeight = FontWeight.Bold)
            if (results.isEmpty()) {
                EmptyState("No matching workers", "Try widening distance or clearing filters.")
            } else {
                results.forEach { WorkerCard(it) { onWorker(it.worker.workerId) } }
            }
        }
    }
}

@Composable
private fun WorkerDetailScreen(vm: NammaKelsaViewModel, onBack: () -> Unit, onGallery: () -> Unit, onMap: () -> Unit) {
    val context = LocalContext.current
    val worker by vm.selectedWorker.collectAsState()
    val photos by vm.selectedGallery.collectAsState()
    val ratings by vm.ratings.collectAsState()
    val current = worker
    Scaffold(
        floatingActionButton = {
            if (current != null) {
                ExtendedFloatingActionButton(
                    onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${current.phoneNumber}"))) },
                    icon = { Icon(Icons.Default.Call, null) },
                    text = { Text("Contact Now") }
                )
            }
        },
        topBar = {
            AppBar("Worker Detail", onBack, actions = {
                IconButton(onClick = {
                    current?.let {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Namma-Kelsa profile: ${it.name}, ${it.skillType}, INR ${it.dailyRate.toInt()}/day, ${it.phoneNumber}")
                        }
                        context.startActivity(Intent.createChooser(share, "Share profile"))
                    }
                }) { Icon(Icons.Default.Share, null) }
            })
        },
        containerColor = Background
    ) { padding ->
        if (current == null) {
            EmptyState("Worker not found", "Return to search and select a profile.")
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    if (photos.isNotEmpty()) {
                        AsyncImage(
                            model = photos.first().photoUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onGallery)
                        )
                    } else {
                        ProfileImage(current.profilePhotoUri, 150.dp)
                    }
                }
                item {
                    AvailabilityBadge(current.isAvailableToday)
                    Spacer(Modifier.height(8.dp))
                    Text(current.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    RatingLine(current.rating, current.totalRatings)
                }
                item {
                    SectionCard("Contact Information") {
                        Text("+91 ${current.phoneNumber}")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${current.phoneNumber}"))) }) {
                                Icon(Icons.Default.Call, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Call Now")
                            }
                            OutlinedButton(onClick = {
                                val url = "https://wa.me/91${current.phoneNumber}"
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }) {
                                Text("WhatsApp")
                            }
                        }
                    }
                }
                item {
                    SectionCard("Service Details") {
                        Text("Skills: ${current.skillType}")
                        Text("Daily Rate: INR ${current.dailyRate.toInt()}")
                        Text("Experience: ${current.experience}")
                        Text("Address: ${current.address}")
                        OutlinedButton(onClick = {
                            val gmmIntentUri = Uri.parse("geo:${current.latitude},${current.longitude}?q=${Uri.encode(current.address)}")
                            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                            mapIntent.setPackage("com.google.android.apps.maps")
                            context.startActivity(mapIntent)
                        }) {
                            Icon(Icons.Default.Directions, null)
                            Spacer(Modifier.width(6.dp))
                            Text("View on Map")
                        }
                    }
                }
                item { SectionCard("About") { Text(current.description.ifBlank { "No description provided." }) } }
                item {
                    SectionCard("Work Portfolio (${photos.size} Photos)") {
                        PhotoPreviewGrid(photos, onGallery)
                    }
                }
                item { ReviewsSection(ratings) }
                item { Spacer(Modifier.height(88.dp)) }
            }
        }
    }
}

@Composable
private fun FullGalleryScreen(vm: NammaKelsaViewModel, onBack: () -> Unit) {
    val selectedPhotos by vm.selectedGallery.collectAsState()
    val activePhotos by vm.activeGallery.collectAsState()
    val photos = if (selectedPhotos.isNotEmpty()) selectedPhotos else activePhotos
    val index by vm.galleryIndex.collectAsState()
    val safeIndex = index.coerceIn(0, (photos.size - 1).coerceAtLeast(0))
    ScreenChrome(title = if (photos.isEmpty()) "Gallery" else "${safeIndex + 1}/${photos.size}", onBack = onBack) {
        if (photos.isEmpty()) {
            EmptyState("No photos yet", "Add work samples to build trust with customers.")
        } else {
            Column(Modifier.fillMaxSize().background(Color.Black).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = photos[safeIndex].photoUri,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().weight(1f)
                )
                Text(photos[safeIndex].description.ifBlank { "Verified work sample" }, color = Color.White, modifier = Modifier.padding(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(photos.indices.toList()) { i ->
                        AsyncImage(
                            model = photos[i].photoUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(2.dp, if (i == safeIndex) Secondary else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { vm.galleryIndex.value = i }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapViewScreen(vm: NammaKelsaViewModel, onBack: () -> Unit, onWorker: (Long) -> Unit) {
    val results by vm.searchResults.collectAsState()
    ScreenChrome(title = "Map View", onBack = onBack) {
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Brush.verticalGradient(listOf(Color(0xFFDFF7EF), Color(0xFFBFE4FF))))
            ) {
                Text("Nearby Worker Map", modifier = Modifier.align(Alignment.TopCenter).padding(20.dp), fontWeight = FontWeight.Bold)
                results.take(8).forEachIndexed { index, item ->
                    val x = (28 + (index * 19) % 58).dp
                    val y = (80 + (index * 47) % 260).dp
                    Column(Modifier.padding(start = x, top = y).clickable { onWorker(item.worker.workerId) }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.LocationOn, null, tint = if (item.worker.isAvailableToday) Success else Muted, modifier = Modifier.size(38.dp))
                        Text(item.worker.skillType.take(10), style = MaterialTheme.typography.labelSmall)
                    }
                }
                Icon(Icons.Default.Person, null, tint = Primary, modifier = Modifier.align(Alignment.Center).size(44.dp).background(Color.White, CircleShape).padding(6.dp))
            }
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp), colors = CardDefaults.cardColors(Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Workers Nearby (${results.size})", fontWeight = FontWeight.Bold)
                    results.take(4).forEach { item ->
                        Row(Modifier.fillMaxWidth().clickable { onWorker(item.worker.workerId) }, verticalAlignment = Alignment.CenterVertically) {
                            Text(item.worker.name, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            Text("${"%.1f".format(item.distanceKm)} km", color = Muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(onBack: () -> Unit, onMain: () -> Unit) {
    var push by rememberSaveable { mutableStateOf(true) }
    var email by rememberSaveable { mutableStateOf(false) }
    var phone by rememberSaveable { mutableStateOf(true) }
    var location by rememberSaveable { mutableStateOf(true) }
    ScreenChrome(title = "Settings", onBack = onBack) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SettingsSection("Account", listOf("Edit Profile", "Change Phone Number", "Delete Account"))
            ToggleRow("Push Notifications", push) { push = it }
            ToggleRow("Email Notifications", email) { email = it }
            ToggleRow("Show Phone Number", phone) { phone = it }
            ToggleRow("Show Location", location) { location = it }
            SettingsSection("App Settings", listOf("Language: English", "Theme: Auto", "Clear Cache"))
            SettingsSection("About", listOf("App Version 1.0.0", "Terms of Service", "Privacy Policy", "Licenses"))
            OutlinedButton(onClick = onMain, modifier = Modifier.fillMaxWidth()) { Text("Logout") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSheet(filters: SearchFilters, onDismiss: () -> Unit, onApply: (SearchFilters) -> Unit) {
    var draft by remember { mutableStateOf(filters) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Filters", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Distance: Within ${draft.maxDistanceKm.toInt()} km")
            Slider(
                value = draft.maxDistanceKm.toFloat(),
                onValueChange = { draft = draft.copy(maxDistanceKm = it.toDouble()) },
                valueRange = 2f..25f
            )
            TextFieldValue("Min Rate", if (draft.minRate == 0.0) "" else draft.minRate.toInt().toString(), KeyboardType.Number) {
                draft = draft.copy(minRate = it.toDoubleOrNull() ?: 0.0)
            }
            TextFieldValue("Max Rate", if (draft.maxRate == 0.0) "" else draft.maxRate.toInt().toString(), KeyboardType.Number) {
                draft = draft.copy(maxRate = it.toDoubleOrNull() ?: 0.0)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = draft.availableOnly, onCheckedChange = { draft = draft.copy(availableOnly = it) })
                Text("Available Today Only")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { draft = SearchFilters() }, modifier = Modifier.weight(1f)) { Text("Clear All") }
                Button(onClick = { onApply(draft) }, modifier = Modifier.weight(1f)) { Text("Apply") }
            }
            Spacer(Modifier.height(16.dp))
        }
    }


}

@Composable
private fun ScreenChrome(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    Scaffold(topBar = { AppBar(title, onBack, actions) }, containerColor = Background) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { content() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    CenterAlignedTopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) } },
        actions = { actions() },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Background)
    )
}

@Composable
private fun TextFieldValue(label: String, value: String, keyboardType: KeyboardType = KeyboardType.Text, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        singleLine = keyboardType != KeyboardType.Text || !label.contains("Address")
    )
}

@Composable
private fun BrandMark(size: androidx.compose.ui.unit.Dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(18.dp)).background(Color.White), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.Build, null, tint = Primary, modifier = Modifier.size(size * 0.56f))
    }
}

@Composable
private fun Dot(selected: Boolean) {
    Box(Modifier.size(if (selected) 22.dp else 9.dp, 9.dp).clip(CircleShape).background(if (selected) Primary else Color(0xFFD1D5DB)))
}

@Composable
private fun RoleCard(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Primary, modifier = Modifier.size(56.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, color = Muted)
            }
        }
    }
}

@Composable
private fun ProfileImage(path: String, size: androidx.compose.ui.unit.Dp) {
    if (path.isBlank()) {
        Box(Modifier.size(size).clip(CircleShape).background(Color(0xFFE2E8F0)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, null, tint = Muted, modifier = Modifier.size(size * 0.45f))
        }
    } else {
        AsyncImage(
            model = path,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape).border(3.dp, Color.White, CircleShape)
        )
    }
}

@Composable
private fun GalleryTile(photo: WorkGallery, onDelete: () -> Unit) {
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))) {
        AsyncImage(photo.photoUri, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        IconButton(onClick = onDelete, modifier = Modifier.align(Alignment.TopEnd).background(Color.Black.copy(alpha = 0.55f), CircleShape).size(32.dp)) {
            Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun AddPhotoTile(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Primary, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Add, null, tint = Primary)
            Text("Add", color = Primary)
        }
    }
}

@Composable
private fun InfoCard(worker: Worker) {
    SectionCard("Profile Details") {
        Text("+91 ${worker.phoneNumber}")
        Text("${worker.skillType} badge")
        Text("INR ${worker.dailyRate.toInt()}/day")
        Text(worker.address)
        Text("${worker.experience} experience")
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun RatingLine(rating: Float, total: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Default.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(18.dp))
        Text(if (total == 0) "New profile" else "%.1f (%d ratings)".format(rating, total), color = Muted)
    }
}

@Composable
private fun AvailabilityBadge(available: Boolean) {
    AssistChip(
        onClick = {},
        label = { Text(if (available) "AVAILABLE TODAY" else "NOT AVAILABLE TODAY") },
        leadingIcon = { Box(Modifier.size(8.dp).clip(CircleShape).background(if (available) Success else Danger)) }
    )
}

@Composable
private fun SkillChip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(text) })
}

@Composable
private fun WorkerCard(item: WorkerWithDistance, onClick: () -> Unit) {
    val worker = item.worker
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProfileImage(worker.profilePhotoUri, 64.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(worker.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                RatingLine(worker.rating, worker.totalRatings)
                Text("${worker.skillType} • INR ${worker.dailyRate.toInt()}/day")
                Text("${"%.1f".format(item.distanceKm)} km • ${if (worker.isAvailableToday) "Available" else "Unavailable"}", color = if (worker.isAvailableToday) Success else Muted)
            }
        }
    }
}

@Composable
private fun PhotoPreviewGrid(photos: List<WorkGallery>, onClick: () -> Unit) {
    if (photos.isEmpty()) {
        Text("No portfolio photos yet.", color = Muted)
        return
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        photos.take(6).forEach {
            AsyncImage(
                model = it.photoUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(88.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick)
            )
        }
    }
    TextButton(onClick = onClick) { Text("View Full Gallery") }
}

@Composable
private fun ReviewsSection(ratings: List<WorkerRating>) {
    SectionCard("Ratings & Reviews (${ratings.size})") {
        if (ratings.isEmpty()) {
            Text("Reviews will appear after customers rate this worker.", color = Muted)
        } else {
            ratings.take(3).forEach {
                Text("${"★".repeat(it.rating.toInt())} ${it.customerName}", fontWeight = FontWeight.SemiBold)
                Text(it.review)
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, body: String) {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Default.Search, null, modifier = Modifier.size(56.dp), tint = Muted)
        Text(title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(body, color = Muted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingsSection(title: String, rows: List<String>) {
    SectionCard(title) {
        rows.forEach { Text(it, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Card(colors = CardDefaults.cardColors(Color.White), shape = RoundedCornerShape(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

private fun nextSort(sortBy: SortBy): SortBy {
    val all = SortBy.values()
    return all[(all.indexOf(sortBy) + 1) % all.size]
}
