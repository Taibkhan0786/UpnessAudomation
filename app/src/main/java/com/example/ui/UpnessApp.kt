package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MovieCreation
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.Business
import com.example.data.BusinessPresets
import com.example.data.UiState
import com.example.data.UpnessRepository
import com.example.ui.auth.performSignOut
import com.example.ui.components.AiStatusBanner
import com.example.ui.components.UpnessCard
import com.example.ui.screens.AudienceScreen
import com.example.ui.screens.AutopilotScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.LeadsScreen
import com.example.ui.screens.MarketingScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PrescriptionsScreen
import com.example.ui.screens.ResearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WhatsAppScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.state.UpnessViewModel
import com.example.ui.theme.LocalBusinessPalette
import com.example.ui.theme.UpnessTheme

private data class NavTab(val route: String, val icon: ImageVector, val label: String)

@Composable
fun UpnessApp(
    uid: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: UpnessViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                UpnessViewModel(uid = uid, repo = UpnessRepository(context.applicationContext))
            }
        }
    )

    val businessesState by vm.businessesState.collectAsStateWithLifecycle()
    val selectedBizId by vm.selectedBusinessId.collectAsStateWithLifecycle()
    val aiState by vm.aiTaskState.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()
    val isCreating by vm.isCreatingBusiness.collectAsStateWithLifecycle()
    val prefillIdea by vm.prefillIdea.collectAsStateWithLifecycle()
    val prefillTopic by vm.prefillTopic.collectAsStateWithLifecycle()

    val leads by vm.leads.collectAsStateWithLifecycle()
    val appointments by vm.appointments.collectAsStateWithLifecycle()
    val orders by vm.orders.collectAsStateWithLifecycle()
    val prescriptions by vm.prescriptions.collectAsStateWithLifecycle()
    val notes by vm.notes.collectAsStateWithLifecycle()
    val contentItems by vm.contentItems.collectAsStateWithLifecycle()
    val researchReports by vm.researchReports.collectAsStateWithLifecycle()
    val audienceSnapshots by vm.audienceSnapshots.collectAsStateWithLifecycle()
    val autopilotRuns by vm.autopilotRuns.collectAsStateWithLifecycle()

    var addingNewBusiness by remember { mutableStateOf(false) }
    var currentRoute by remember { mutableStateOf("overview") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toast) {
        if (!toast.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toast!!)
            vm.clearToast()
        }
    }

    when (val state = businessesState) {
        is UiState.Loading -> UpnessTheme {
            Box(
                modifier = Modifier.fillMaxSize().background(LocalBusinessPalette.current.paper),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator()
                    Text("Loading your Upness.ai workspaces...")
                }
            }
        }
        is UiState.Error -> UpnessTheme {
            Box(
                modifier = Modifier.fillMaxSize().background(LocalBusinessPalette.current.paper).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                UpnessCard {
                    Text("Could not load workspaces", style = MaterialTheme.typography.titleMedium)
                    Text(state.message, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        is UiState.Success -> {
            val businesses = state.data
            if (businesses.isEmpty() || addingNewBusiness) {
                BackHandler(enabled = addingNewBusiness && businesses.isNotEmpty()) {
                    addingNewBusiness = false
                }
                OnboardingScreen(
                    isCreating = isCreating,
                    showCancel = businesses.isNotEmpty(),
                    onCancel = { addingNewBusiness = false },
                    onCreate = { n, ty, c, w, l, d, runAi ->
                        vm.createBusinessWithAi(n, ty, c, w, l, d, runAi) {
                            addingNewBusiness = false
                            currentRoute = "overview"
                        }
                    }
                )
            } else {
                val activeBiz = businesses.firstOrNull { it.id == selectedBizId } ?: businesses.first()
                val preset = BusinessPresets.byKey(activeBiz.type)

                UpnessTheme(preset = preset) {
                    val p = LocalBusinessPalette.current
                    val primaryTabs = remember(preset.key) {
                        listOf(
                            NavTab("overview", Icons.Default.Home, "Overview"),
                            NavTab("leads", Icons.Default.Group, preset.leadsLabel.take(10)),
                            NavTab("bookings", Icons.Default.CalendarMonth, if (preset.isMedical) "Appts" else "Bookings"),
                            NavTab("marketing", Icons.Default.MovieCreation, "Reels"),
                            NavTab("hub", Icons.Default.GridView, "More")
                        )
                    }
                    val subRoutes = remember {
                        setOf("orders", "prescriptions", "notes", "whatsapp", "social", "research", "audience", "autopilot", "settings")
                    }
                    val isSubRoute = currentRoute in subRoutes

                    BackHandler(enabled = currentRoute != "overview") {
                        currentRoute = if (isSubRoute) "hub" else "overview"
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(p.paper)) {
                        val expanded = maxWidth >= 840.dp
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (expanded) {
                                NavigationRail(
                                    containerColor = p.rail,
                                    contentColor = p.railText,
                                    modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.statusBars)
                                ) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "${preset.emoji} Upness",
                                        style = MaterialTheme.typography.titleMedium.copy(color = p.railInk, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                    primaryTabs.forEach { tab ->
                                        NavigationRailItem(
                                            selected = currentRoute == tab.route,
                                            onClick = { currentRoute = tab.route },
                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                            label = { Text(tab.label) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = p.onAccent,
                                                selectedTextColor = p.railInk,
                                                indicatorColor = p.accent,
                                                unselectedIconColor = p.railText,
                                                unselectedTextColor = p.railText
                                            )
                                        )
                                    }
                                }
                            }

                            Scaffold(
                                containerColor = p.paper,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                topBar = {
                                    WorkspaceTopBar(
                                        activeBiz = activeBiz,
                                        businesses = businesses,
                                        showBack = isSubRoute,
                                        onBack = { currentRoute = "hub" },
                                        onSelectBusiness = {
                                            vm.selectBusiness(it)
                                            currentRoute = "overview"
                                        },
                                        onAddBusiness = { addingNewBusiness = true },
                                        onOpenSettings = { currentRoute = "settings" }
                                    )
                                },
                                bottomBar = {
                                    if (!expanded) {
                                        NavigationBar(
                                            containerColor = p.card,
                                            contentColor = p.ink,
                                            windowInsets = WindowInsets.navigationBars
                                        ) {
                                            primaryTabs.forEach { tab ->
                                                val selected = currentRoute == tab.route || (tab.route == "hub" && isSubRoute)
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { currentRoute = tab.route },
                                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                                    label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = p.accent,
                                                        selectedTextColor = p.accent,
                                                        indicatorColor = p.tint,
                                                        unselectedIconColor = p.mute,
                                                        unselectedTextColor = p.mute
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                        .widthIn(max = 960.dp)
                                ) {
                                    AiStatusBanner(
                                        state = aiState,
                                        onDismiss = vm::clearAiState,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                    )

                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        when (currentRoute) {
                                            "overview" -> OverviewScreen(
                                                business = activeBiz,
                                                leads = leads,
                                                appointments = appointments,
                                                orders = orders,
                                                contentItems = contentItems,
                                                aiState = aiState,
                                                onRunAutopilot = vm::runAutopilotNow,
                                                onReanalyze = vm::reanalyzeCurrentBusiness,
                                                onNavigate = { currentRoute = it },
                                                onPlaybookClick = { task ->
                                                    if (!task.prefillIdea.isNullOrBlank()) vm.setPrefillIdea(task.prefillIdea)
                                                    if (!task.prefillTopic.isNullOrBlank()) vm.setPrefillTopic(task.prefillTopic)
                                                    currentRoute = task.destination
                                                }
                                            )
                                            "leads" -> LeadsScreen(
                                                leads = leads,
                                                aiState = aiState,
                                                onAdd = vm::addLead,
                                                onStatusChange = vm::updateLeadStatus,
                                                onScoreAi = vm::scoreLeadWithAi,
                                                onDelete = vm::deleteLead
                                            )
                                            "bookings" -> BookingsScreen(
                                                business = activeBiz,
                                                appointments = appointments,
                                                onAdd = vm::addAppointment,
                                                onStatusChange = vm::updateAppointmentStatus,
                                                onDelete = vm::deleteAppointment
                                            )
                                            "marketing" -> MarketingScreen(
                                                contentItems = contentItems,
                                                prefillIdea = prefillIdea,
                                                onConsumePrefill = { vm.setPrefillIdea("") },
                                                aiState = aiState,
                                                onGenerate = vm::generateScripts,
                                                onStatusChange = vm::updateContentStatus,
                                                onDelete = vm::deleteContent
                                            )
                                            "orders" -> OrdersScreen(
                                                business = activeBiz,
                                                orders = orders,
                                                onAdd = vm::addOrder,
                                                onUpdate = vm::updateOrderStatus,
                                                onDelete = vm::deleteOrder
                                            )
                                            "prescriptions" -> PrescriptionsScreen(
                                                business = activeBiz,
                                                prescriptions = prescriptions,
                                                onAdd = vm::addPrescription,
                                                onDelete = vm::deletePrescription
                                            )
                                            "notes" -> NotesScreen(
                                                notes = notes,
                                                onAdd = vm::addNote,
                                                onTogglePin = vm::toggleNotePin,
                                                onDelete = vm::deleteNote
                                            )
                                            "whatsapp" -> WhatsAppScreen(
                                                business = activeBiz,
                                                onSaveHandles = vm::updateSocialHandles
                                            )
                                            "social" -> SocialScreen(
                                                business = activeBiz,
                                                onSaveHandles = vm::updateSocialHandles
                                            )
                                            "research" -> ResearchScreen(
                                                reports = researchReports,
                                                prefillTopic = prefillTopic,
                                                onConsumePrefill = { vm.setPrefillTopic("") },
                                                aiState = aiState,
                                                onRunResearch = vm::runResearch,
                                                onUseIdeaForReel = { idea ->
                                                    vm.setPrefillIdea(idea)
                                                    currentRoute = "marketing"
                                                },
                                                onDelete = vm::deleteResearch
                                            )
                                            "audience" -> AudienceScreen(
                                                business = activeBiz,
                                                snapshots = audienceSnapshots,
                                                aiState = aiState,
                                                onLogFollowers = vm::logFollowers,
                                                onGenerateGrowthPlan = vm::generateGrowthPlan
                                            )
                                            "autopilot" -> AutopilotScreen(
                                                business = activeBiz,
                                                runs = autopilotRuns,
                                                aiState = aiState,
                                                onToggle = vm::toggleAutopilot,
                                                onRunNow = vm::runAutopilotNow
                                            )
                                            "settings" -> SettingsScreen(
                                                business = activeBiz,
                                                userEmail = userEmail,
                                                aiState = aiState,
                                                onSave = vm::updateBusinessSettings,
                                                onReanalyze = vm::reanalyzeCurrentBusiness,
                                                onAddNewBusiness = { addingNewBusiness = true },
                                                onDeleteBusiness = {
                                                    vm.deleteCurrentBusiness { currentRoute = "overview" }
                                                },
                                                onSignOut = {
                                                    performSignOut(credentialManager, scope)
                                                }
                                            )
                                            else -> HubScreen(
                                                isMedical = preset.isMedical,
                                                ordersLabel = preset.ordersLabel,
                                                audienceLabel = preset.audienceLabel,
                                                onOpen = { currentRoute = it }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkspaceTopBar(
    activeBiz: Business,
    businesses: List<Business>,
    showBack: Boolean,
    onBack: () -> Unit,
    onSelectBusiness: (String) -> Unit,
    onAddBusiness: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val p = LocalBusinessPalette.current
    val preset = BusinessPresets.byKey(activeBiz.type)
    var menuOpen by remember { mutableStateOf(false) }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = p.card,
            titleContentColor = p.ink
        ),
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = p.ink)
                }
            }
        },
        title = {
            Box {
                Row(
                    modifier = Modifier
                        .clickable { menuOpen = true }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(preset.emoji, fontSize = 20.sp)
                    Text(
                        text = activeBiz.name,
                        style = MaterialTheme.typography.titleMedium.copy(color = p.ink, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Switch business", tint = p.mute, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    businesses.forEach { b ->
                        val bp = BusinessPresets.byKey(b.type)
                        DropdownMenuItem(
                            text = { Text("${bp.emoji} ${b.name}") },
                            onClick = { menuOpen = false; onSelectBusiness(b.id) }
                        )
                    }
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Add new business") },
                        leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
                        onClick = { menuOpen = false; onAddBusiness() }
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = p.ink)
            }
        }
    )
}

@Composable
private fun HubScreen(
    isMedical: Boolean,
    ordersLabel: String,
    audienceLabel: String,
    onOpen: (String) -> Unit
) {
    val p = LocalBusinessPalette.current
    val items = buildList {
        add(Triple("orders", Icons.Default.ReceiptLong, ordersLabel to "Bills, orders & UPI links"))
        if (isMedical) add(Triple("prescriptions", Icons.Default.Medication, "Prescriptions" to "Digital Rx & WhatsApp send"))
        add(Triple("research", Icons.Default.Explore, "Market Research" to "AI trends, ideas & keywords"))
        add(Triple("audience", Icons.Default.TrendingUp, audienceLabel to "Growth chart & 7-day plan"))
        add(Triple("notes", Icons.Default.Description, "Customer Notes" to "Pinned notes & preferences"))
        add(Triple("whatsapp", Icons.Default.Chat, "WhatsApp Hub" to "1-tap templates & number"))
        add(Triple("social", Icons.Default.Share, "Social Accounts" to "Instagram & Facebook stats"))
        add(Triple("autopilot", Icons.Default.RocketLaunch, "Autopilot" to "One-tap AI cycle & logs"))
        add(Triple("settings", Icons.Default.Settings, "Settings" to "Theme, profile & account"))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("All Tools", style = MaterialTheme.typography.headlineMedium.copy(color = p.ink))
        items.forEach { (route, icon, meta) ->
            Surface(
                shape = RoundedCornerShape(p.cardRadius),
                color = p.card,
                onClick = { onOpen(route) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).background(p.tint, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = p.accent, modifier = Modifier.size(22.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(meta.first, style = MaterialTheme.typography.titleMedium.copy(color = p.ink))
                        Text(meta.second, style = MaterialTheme.typography.bodySmall.copy(color = p.mute))
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
