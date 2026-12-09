package org.mariacf.tempusremedium.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.mariacf.tempusremedium.core.data.MedicationRepository
import org.mariacf.tempusremedium.core.model.Medication
import org.mariacf.tempusremedium.core.model.Settings
import org.mariacf.tempusremedium.core.model.ThemeMode
import org.mariacf.tempusremedium.core.schedule.activeCourses
import org.mariacf.tempusremedium.core.schedule.adherence
import org.mariacf.tempusremedium.core.schedule.calendarOffer
import org.mariacf.tempusremedium.core.schedule.lowStock
import org.mariacf.tempusremedium.core.schedule.planFor
import org.mariacf.tempusremedium.core.schedule.stockAlerts
import org.mariacf.tempusremedium.ui.components.CalendarConfirmBanner
import org.mariacf.tempusremedium.ui.components.CalendarOfferBanner
import org.mariacf.tempusremedium.ui.components.InstallBanner
import org.mariacf.tempusremedium.ui.components.NotificationsRationaleDialog
import org.mariacf.tempusremedium.ui.components.PermissionsMissingBanner
import org.mariacf.tempusremedium.ui.components.brandBackground
import org.mariacf.tempusremedium.ui.resources.Res
import org.mariacf.tempusremedium.ui.resources.nav_history
import org.mariacf.tempusremedium.ui.resources.nav_medications
import org.mariacf.tempusremedium.ui.resources.nav_settings
import org.mariacf.tempusremedium.ui.resources.nav_symptoms
import org.mariacf.tempusremedium.ui.resources.nav_today
import org.mariacf.tempusremedium.ui.screens.ArchiveScreen
import org.mariacf.tempusremedium.ui.screens.CourseEditor
import org.mariacf.tempusremedium.ui.screens.EmergencyNumbersScreen
import org.mariacf.tempusremedium.ui.screens.HistoryScreen
import org.mariacf.tempusremedium.ui.screens.LaunchRequest
import org.mariacf.tempusremedium.ui.screens.MedicationEditor
import org.mariacf.tempusremedium.ui.screens.MedicationTransferSection
import org.mariacf.tempusremedium.ui.screens.MedicationsScreen
import org.mariacf.tempusremedium.ui.screens.SettingsScreen
import org.mariacf.tempusremedium.ui.screens.SymptomEditor
import org.mariacf.tempusremedium.ui.screens.SymptomsScreen
import org.mariacf.tempusremedium.ui.screens.TodayScreen
import org.mariacf.tempusremedium.ui.screens.WidgetBanner
import org.mariacf.tempusremedium.ui.screens.WidgetGuideScreen
import org.mariacf.tempusremedium.ui.theme.TempusTheme

enum class Tab(
    val title: StringResource,
    val icon: ImageVector,
) {
    TODAY(Res.string.nav_today, Icons.Filled.DateRange),
    MEDICATIONS(Res.string.nav_medications, Icons.AutoMirrored.Filled.List),
    SYMPTOMS(Res.string.nav_symptoms, Icons.Filled.Face),
    HISTORY(Res.string.nav_history, Icons.Filled.CheckCircle),
    SETTINGS(Res.string.nav_settings, Icons.Filled.Settings),
}

/** Home and lock screen widgets, on platforms that have them. */
interface WidgetSupport {
    /** Whether a widget of this app is placed on a home or lock screen. */
    fun isPlaced(): Boolean

    /** Whether the launcher can add a widget for the user ([pin]). */
    fun canPin(): Boolean

    fun pin()
}

/**
 * Handing the reminders to the device's calendar. The app cannot see what the user does with the
 * file (the system may ask for leave, and its sheet closes without adding anything), so they only
 * count as added once the user says so.
 */
interface CalendarSupport {
    /** Whether the app suggests this in a bar (web on iPhone and iPad). */
    val offers: Boolean

    /** True from handing over the file until the user answers. Read in composition. */
    val awaitingConfirmation: Boolean

    fun add()

    fun confirm()

    fun cancel()
}

/** What the web suggests installing, by the device and browser it runs on. */
sealed interface InstallPrompt {
    /** iPhone or iPad browser: add the web app to the home screen through Share. */
    data object HomeScreen : InstallPrompt

    /** Android browser: the native app, with reminders and widgets, on the store. */
    class Store(
        val open: () -> Unit,
    ) : InstallPrompt

    /**
     * A browser that installs web apps in one tap (Chrome, Edge…) on anything but Android. On a
     * computer, [onComputer] also reminds that the Android app does more.
     */
    class Browser(
        val onComputer: Boolean,
        val install: () -> Unit,
    ) : InstallPrompt

    /** Safari on a Mac: File › Add to Dock, with the same reminder of the Android app. */
    data object Dock : InstallPrompt
}

/** What a platform adds to the shared app (Android: reminders and widgets; web: storage notice). */
class PlatformUi(
    val settingsExtras: @Composable ColumnScope.(Settings, (Settings) -> Unit) -> Unit = { _, _ -> },
    /** Lets the platform match its system bars to the theme in use. */
    val onDarkThemeChange: (Boolean) -> Unit = {},
    /**
     * True while a permission reminders need is missing (Android: notifications, or exact alarms
     * on Android 12+). Read in composition, so platforms back it with snapshot state.
     */
    val permissionsMissing: () -> Boolean = { false },
    /** Asks for the first missing permission (the system dialog, or its settings screen). */
    val requestPermissions: () -> Unit = {},
    val widgets: WidgetSupport? = null,
    /**
     * Shown at the top until the user closes it (web in a browser tab). Read in composition, so
     * platforms back it with snapshot state (a browser may offer installing only after a while).
     */
    val installPrompt: () -> InstallPrompt? = { null },
    /** The calendar standing in for reminders with the app closed (web). */
    val calendar: CalendarSupport? = null,
    /** Saving and opening files, for Exportar e importar in Definições; null hides the section. */
    val files: FileTransfer? = null,
    /** Photos attached to symptoms; null hides the photo section of a symptom. */
    val photos: PhotoStore? = null,
    /**
     * Opens the phone's dialer with a `tel:` URI typed in, without calling (Números de Emergência).
     * Null opens the URI through the platform's [androidx.compose.ui.platform.UriHandler].
     */
    val dial: ((telUri: String) -> Unit)? = null,
)

/** Whether [ThemeMode] resolves to dark right now. */
@Composable
fun ThemeMode.isDark(): Boolean =
    when (this) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

@Composable
fun App(
    repository: MedicationRepository,
    modifier: Modifier = Modifier,
    platform: PlatformUi = remember { PlatformUi() },
    launchRequest: LaunchRequest? = null,
    onConsumeLaunchRequest: () -> Unit = {},
    viewModel: AppViewModel = viewModel { AppViewModel(repository) },
) {
    val data by viewModel.data.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
    // null = closed, NEW = adding, otherwise the id being edited.
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var askNotifications by rememberSaveable { mutableStateOf(false) }
    // Set by the red bar or the explanation: Definições opens at the permissions.
    var focusPermissions by rememberSaveable { mutableStateOf(false) }
    val permissionsMissing = platform.permissionsMissing()
    val calendar = platform.calendar
    val calendarOffer = remember(data, now.date, calendar) { calendar?.takeIf { it.offers }?.let { data.calendarOffer(now) } }

    fun openPermissions() {
        editingId = null
        tab = Tab.SETTINGS
        focusPermissions = true
    }

    // Saves; with the first medication or course, explains why reminders need permissions.
    fun save(medication: Medication) {
        if (data.medications.isEmpty() && permissionsMissing && data.settings.remindersEnabled) askNotifications = true
        viewModel.saveMedication(medication)
        editingId = null
    }

    var widgetGuide by rememberSaveable { mutableStateOf(false) }
    // Números de Emergência, opened from the bottom of Hoje.
    var emergencyNumbers by rememberSaveable { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    // Arquivo, opened from Medicamentos; editing one of its medications returns to it.
    var showArchive by rememberSaveable { mutableStateOf(false) }
    // null = closed, NEW = adding, otherwise the id of the symptom being edited.
    var editingSymptomId by rememberSaveable { mutableStateOf<String?>(null) }
    // Deleting stored photos outlives the editor or list that asked for it.
    val scope = rememberCoroutineScope()
    val photos = platform.photos

    fun discardPhotos(ids: Collection<String>) {
        if (photos == null || ids.isEmpty()) return
        scope.launch { ids.forEach { photos.delete(it) } }
    }

    fun deleteSymptoms(ids: Set<String>) {
        val photoIds = data.symptoms.filter { it.id in ids }.mapNotNull { it.photo }
        viewModel.deleteSymptoms(ids)
        discardPhotos(photoIds)
    }

    // Re-checked on every resume: the user places widgets outside the app.
    val widgets = platform.widgets
    var widgetPlaced by remember { mutableStateOf(widgets?.isPlaced() ?: true) }
    LifecycleResumeEffect(widgets) {
        widgetPlaced = widgets?.isPlaced() ?: true
        onPauseOrDispose {}
    }

    LaunchedEffect(launchRequest) {
        if (launchRequest != null) {
            tab = Tab.TODAY
            showArchive = false
            emergencyNumbers = false
            editingId = null
            editingSymptomId = null
        }
    }

    val dark = data.settings.theme.isDark()
    val onDarkThemeChange by rememberUpdatedState(platform.onDarkThemeChange)
    LaunchedEffect(dark) { onDarkThemeChange(dark) }

    AppLocale(data.settings.language.tag) {
        TempusTheme(darkTheme = dark) {
            val palette = TempusTheme.colors
            Box(modifier.fillMaxSize().brandBackground(palette)) {
                val editing = editingId
                if (widgetGuide) {
                    WidgetGuideScreen(
                        onClose = { widgetGuide = false },
                        onAdd = widgets?.takeIf { it.canPin() }?.let { support -> { support.pin() } },
                    )
                    return@Box
                }
                if (emergencyNumbers) {
                    EmergencyNumbersScreen(
                        onDial = { contact ->
                            val dial = platform.dial
                            // A device without a phone app has nothing to open the number with.
                            if (dial != null) dial(contact.telUri) else runCatching { uriHandler.openUri(contact.telUri) }
                        },
                        onClose = { emergencyNumbers = false },
                    )
                    return@Box
                }
                val editingMedication = editing?.let(data::medication)
                if (editing == NEW_COURSE || editingMedication?.course != null) {
                    CourseEditor(
                        medication = editingMedication,
                        now = now,
                        onSave = ::save,
                        onDelete = { medication ->
                            viewModel.deleteMedication(medication.id)
                            editingId = null
                        },
                        onClose = { editingId = null },
                    )
                    return@Box
                }
                editingSymptomId?.let { symptomId ->
                    // A symptom deleted meanwhile (or a new one) opens empty.
                    val symptom = data.symptoms.firstOrNull { it.id == symptomId }
                    SymptomEditor(
                        symptom = symptom.takeIf { symptomId != NEW },
                        now = now,
                        photos = photos,
                        onSave = { saved ->
                            viewModel.saveSymptom(saved)
                            editingSymptomId = null
                        },
                        onDelete = { deleted ->
                            viewModel.deleteSymptoms(setOf(deleted.id))
                            editingSymptomId = null
                        },
                        onClose = { editingSymptomId = null },
                        onDiscardPhotos = ::discardPhotos,
                    )
                    return@Box
                }
                if (editing != null) {
                    MedicationEditor(
                        medication = data.medication(editing),
                        today = now.date,
                        hiddenSlots = data.settings.hiddenSlots,
                        onSave = ::save,
                        onDelete = { medication ->
                            viewModel.deleteMedication(medication.id)
                            editingId = null
                        },
                        onClose = { editingId = null },
                    )
                    return@Box
                }
                val archived = data.archivedMedications
                // Emptied (all reactivated or deleted), the archive closes for good.
                LaunchedEffect(archived.isEmpty()) { if (archived.isEmpty()) showArchive = false }
                if (showArchive && archived.isNotEmpty()) {
                    ArchiveScreen(
                        medications = archived,
                        onEdit = { editingId = it.id },
                        onRestore = viewModel::unarchiveMedications,
                        onDelete = viewModel::deleteMedications,
                        onClose = { showArchive = false },
                    )
                    return@Box
                }
                val showPermissionsBanner =
                    permissionsMissing && data.settings.remindersEnabled && data.activeMedications.isNotEmpty()
                val showWidgetBanner = !widgetPlaced && data.medications.isNotEmpty() && !data.settings.widgetPromptDismissed
                val installPrompt = platform.installPrompt()?.takeUnless { data.settings.installPromptDismissed }
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        // The web's install tip, then missing permissions; the widget tip sits below, without a
                        // second status-bar gap. The install tip never shows with the other two (web vs Android).
                        // The calendar offer waits for the install tip and the calendar question goes before
                        // both, so the web has one bar at a time.
                        Column {
                            val confirmCalendar = calendar?.awaitingConfirmation == true
                            if (installPrompt != null && !confirmCalendar) {
                                InstallBanner(
                                    prompt = installPrompt,
                                    onClose = { viewModel.updateSettings(data.settings.copy(installPromptDismissed = true)) },
                                )
                            }
                            if (calendar != null && confirmCalendar) {
                                CalendarConfirmBanner(onConfirm = calendar::confirm, onCancel = calendar::cancel)
                            } else if (calendar != null && calendarOffer != null && installPrompt == null) {
                                CalendarOfferBanner(
                                    offer = calendarOffer,
                                    onAdd = calendar::add,
                                    onClose = viewModel::dismissCalendarOffer,
                                )
                            }
                            if (showPermissionsBanner) {
                                PermissionsMissingBanner(onFix = ::openPermissions)
                            }
                            if (showWidgetBanner) {
                                WidgetBanner(
                                    onOpen = { widgetGuide = true },
                                    onClose = { viewModel.updateSettings(data.settings.copy(widgetPromptDismissed = true)) },
                                    modifier =
                                        if (showPermissionsBanner) {
                                            Modifier.consumeWindowInsets(
                                                WindowInsets.statusBars,
                                            )
                                        } else {
                                            Modifier
                                        },
                                )
                            }
                        }
                    },
                    bottomBar = {
                        Column {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(palette.line))
                            NavigationBar(containerColor = palette.surfaceStrong, tonalElevation = 0.dp) {
                                Tab.entries.forEach { item ->
                                    NavigationBarItem(
                                        selected = item == tab,
                                        onClick = { tab = item },
                                        icon = { Icon(item.icon, contentDescription = null) },
                                        label = {
                                            // One line in every language: "Medicamentos" is wider than one of the five tabs
                                            // on a 360 dp phone, so a label that does not fit shrinks instead of wrapping
                                            // (down to 6 sp, which the larger text sizes need).
                                            val style = TempusTheme.type.eyebrow.copy(letterSpacing = 0.2.sp)
                                            Text(
                                                stringResource(item.title),
                                                style = style,
                                                maxLines = 1,
                                                softWrap = false,
                                                autoSize =
                                                    TextAutoSize.StepBased(
                                                        minFontSize = 6.sp,
                                                        maxFontSize = style.fontSize,
                                                        stepSize = 0.25.sp,
                                                    ),
                                            )
                                        },
                                        colors =
                                            NavigationBarItemDefaults.colors(
                                                selectedIconColor = palette.accent,
                                                selectedTextColor = palette.accent,
                                                indicatorColor = palette.accentSoft,
                                                unselectedIconColor = palette.inkMute,
                                                unselectedTextColor = palette.inkMute,
                                            ),
                                    )
                                }
                            }
                        }
                    },
                ) { padding ->
                    AnimatedContent(
                        targetState = tab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier = Modifier.padding(padding),
                    ) { current ->
                        when (current) {
                            Tab.TODAY -> {
                                TodayScreen(
                                    now = now,
                                    plan = data.planFor(now.date),
                                    lowStock = data.lowStock(),
                                    medications = data.activeMedications,
                                    stockDisplay = data.settings.stockDisplay,
                                    hiddenSlots = data.settings.hiddenSlots,
                                    stockAlerts = data.stockAlerts(now.date),
                                    onAcknowledgeStockAlert = { medication -> viewModel.acknowledgeStockAlert(medication.id, now.date) },
                                    onLogDose = { medication, slot, status -> viewModel.logDose(medication.id, now.date, slot, status) },
                                    onUndoDose = { medication, slot -> viewModel.undoDose(medication.id, now.date, slot) },
                                    onLogSlot = { slot -> viewModel.logSlot(now.date, slot) },
                                    onRefill = { medication, units -> viewModel.refill(medication.id, units) },
                                    onAddMedication = { editingId = NEW },
                                    courses = data.activeCourses(now),
                                    onLogCourseDose = {
                                        medication,
                                        index,
                                        status,
                                        ->
                                        viewModel.logCourseDose(medication.id, index, status)
                                    },
                                    onUndoCourseDose = { medication, index -> viewModel.undoCourseDose(medication.id, index) },
                                    onAddCourse = { editingId = NEW_COURSE },
                                    onOpenEmergencyNumbers = { emergencyNumbers = true },
                                    launchRequest = launchRequest,
                                    onConsumeLaunchRequest = onConsumeLaunchRequest,
                                )
                            }

                            Tab.MEDICATIONS -> {
                                MedicationsScreen(
                                    medications = data.activeMedications,
                                    onEdit = { editingId = it.id },
                                    onAdd = { editingId = NEW },
                                    onAddCourse = { editingId = NEW_COURSE },
                                    archivedCount = archived.size,
                                    onOpenArchive = { showArchive = true },
                                    onArchive = viewModel::archiveMedications,
                                    onDelete = viewModel::deleteMedications,
                                )
                            }

                            Tab.SYMPTOMS -> {
                                SymptomsScreen(
                                    symptoms = data.symptoms,
                                    onAdd = { editingSymptomId = NEW },
                                    onEdit = { editingSymptomId = it.id },
                                    onDelete = ::deleteSymptoms,
                                    photos = photos,
                                )
                            }

                            Tab.HISTORY -> {
                                HistoryScreen(
                                    report = data.adherence(now),
                                    symptoms = if (data.settings.symptomsInHistory) data.symptoms else emptyList(),
                                )
                            }

                            Tab.SETTINGS -> {
                                SettingsScreen(
                                    settings = data.settings,
                                    onChange = viewModel::updateSettings,
                                    extras = { platform.settingsExtras(this, data.settings, viewModel::updateSettings) },
                                    focusExtras = focusPermissions,
                                    onExtrasFocus = { focusPermissions = false },
                                    transfer = {
                                        platform.files?.let { files ->
                                            MedicationTransferSection(
                                                medications = data.activeMedications,
                                                settings = data.settings,
                                                today = now.date,
                                                files = files,
                                                onImport = viewModel::importMedications,
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
                if (askNotifications) {
                    NotificationsRationaleDialog(
                        onAllow = {
                            askNotifications = false
                            platform.requestPermissions()
                        },
                        onOpenSettings = {
                            askNotifications = false
                            openPermissions()
                        },
                        onDismiss = { askNotifications = false },
                    )
                }
            }
        }
    }
}

private const val NEW = "new"
private const val NEW_COURSE = "new_course"
