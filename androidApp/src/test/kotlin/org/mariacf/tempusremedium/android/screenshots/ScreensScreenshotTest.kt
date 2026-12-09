package org.mariacf.tempusremedium.android.screenshots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mariacf.tempusremedium.android.FakePhotoStore
import org.mariacf.tempusremedium.android.samplePhoto
import org.mariacf.tempusremedium.android.settings.AndroidSettingsExtras
import org.mariacf.tempusremedium.core.CourseFixtures
import org.mariacf.tempusremedium.core.ReferenceFixtures
import org.mariacf.tempusremedium.core.ReferenceFixtures.date
import org.mariacf.tempusremedium.core.dosing.CalculatorMedication
import org.mariacf.tempusremedium.core.model.AppData
import org.mariacf.tempusremedium.core.model.CourseEnd
import org.mariacf.tempusremedium.core.model.DoseStatus
import org.mariacf.tempusremedium.core.model.Frequency
import org.mariacf.tempusremedium.core.model.Medication
import org.mariacf.tempusremedium.core.model.PillColor
import org.mariacf.tempusremedium.core.model.PillShape
import org.mariacf.tempusremedium.core.model.Schedule
import org.mariacf.tempusremedium.core.model.Settings
import org.mariacf.tempusremedium.core.model.Stock
import org.mariacf.tempusremedium.core.model.StockDisplay
import org.mariacf.tempusremedium.core.model.Symptom
import org.mariacf.tempusremedium.core.model.TimeSlot
import org.mariacf.tempusremedium.core.schedule.activeCourses
import org.mariacf.tempusremedium.core.schedule.adherence
import org.mariacf.tempusremedium.core.schedule.logDose
import org.mariacf.tempusremedium.core.schedule.logSlot
import org.mariacf.tempusremedium.core.schedule.lowStock
import org.mariacf.tempusremedium.core.schedule.planFor
import org.mariacf.tempusremedium.core.schedule.stockAlerts
import org.mariacf.tempusremedium.ui.components.NotificationsRationaleDialog
import org.mariacf.tempusremedium.ui.components.PermissionsMissingBanner
import org.mariacf.tempusremedium.ui.components.brandBackground
import org.mariacf.tempusremedium.ui.pill.PillIcon
import org.mariacf.tempusremedium.ui.screens.ArchiveScreen
import org.mariacf.tempusremedium.ui.screens.CourseEditor
import org.mariacf.tempusremedium.ui.screens.EmergencyNumbersScreen
import org.mariacf.tempusremedium.ui.screens.HistoryScreen
import org.mariacf.tempusremedium.ui.screens.MedicationEditor
import org.mariacf.tempusremedium.ui.screens.MedicationsScreen
import org.mariacf.tempusremedium.ui.screens.SettingsScreen
import org.mariacf.tempusremedium.ui.screens.SymptomEditor
import org.mariacf.tempusremedium.ui.screens.SymptomsScreen
import org.mariacf.tempusremedium.ui.screens.TodayScreen
import org.mariacf.tempusremedium.ui.screens.WidgetBanner
import org.mariacf.tempusremedium.ui.screens.WidgetGuideScreen
import org.mariacf.tempusremedium.ui.theme.TempusTheme
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Whole screens, for review; the reference only covers the two panels. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "pt-rPT-w360dp-h800dp-xxhdpi")
class ScreensScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** MANHÃ taken: those pills fade, and Metformina's jar loses one. */
    private val morningTaken = ReferenceFixtures.data.logSlot(date, TimeSlot.MORNING, DoseStatus.TAKEN, 0L)

    @Test
    fun today() = capture("screen_today") { Today(ReferenceFixtures.data) }

    @Test
    fun todayDark() = capture("screen_today_dark", dark = true) { Today(ReferenceFixtures.data) }

    @Test
    fun todayBlisters() =
        capture("screen_today_blisters") {
            Today(ReferenceFixtures.data, StockDisplay.BLISTERS)
        }

    @Test
    fun todayAfterMorning() = capture("screen_today_morning_taken") { Today(morningTaken) }

    @Test
    fun todayEmpty() = capture("screen_today_empty") { Today(AppData()) }

    @Test
    @Config(qualifiers = "en-rUS-w360dp-h800dp-xxhdpi")
    fun todayInEnglish() = capture("screen_today_en") { Today(ReferenceFixtures.data) }

    @Test
    @Config(qualifiers = "fr-rFR-w360dp-h800dp-xxhdpi")
    fun todayInFrench() = capture("screen_today_fr") { Today(CourseFixtures.data) }

    @Test
    @Config(qualifiers = "de-rDE-w360dp-h800dp-xxhdpi")
    fun todayInGerman() = capture("screen_today_de") { Today(CourseFixtures.data) }

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun todayInSpanish() = capture("screen_today_es") { Today(CourseFixtures.data) }

    @Test
    fun todayAllTaken() =
        capture("screen_today_all_taken", dark = true) {
            Today(TimeSlot.entries.fold(ReferenceFixtures.data) { data, slot -> data.logSlot(date, slot, DoseStatus.TAKEN, 0L) })
        }

    /** Ómega 3 down to its last unit: its jar blinks red, and MANHÃ and MEIO-DIA are overdue at 16:37. */
    @Test
    fun todayRunningOut() =
        capture("screen_today_running_out") {
            val data =
                ReferenceFixtures.data.copy(
                    medications =
                        ReferenceFixtures.data.medications.map {
                            if (it.id == ReferenceFixtures.omega3.id) it.copy(stock = Stock(remaining = 1)) else it
                        },
                )
            Today(data, stockAlerts = data.stockAlerts(date))
        }

    @Test
    fun widgetGuide() =
        capture("screen_widget_guide", height = 3000) {
            Column {
                WidgetBanner(onOpen = {}, onClose = {})
                WidgetGuideScreen(onClose = {}, onAdd = {})
            }
        }

    @Test
    fun emergencyNumbers() =
        capture("screen_emergency_numbers") {
            EmergencyNumbersScreen(onDial = {}, onClose = {})
        }

    /**
     * The end of the list, scrolled on a phone-sized window: in a very tall window the elevated
     * cards far below the top cast their shadows far down, which a phone never shows.
     */
    @Test
    fun emergencyNumbersEnd() =
        capture(
            "screen_emergency_numbers_end",
            prepare = { composeRule.onNodeWithText("Os números podem sofrer", substring = true).performScrollTo() },
        ) {
            EmergencyNumbersScreen(onDial = {}, onClose = {})
        }

    @Test
    fun emergencyNumbersDark() =
        capture("screen_emergency_numbers_dark", dark = true) {
            EmergencyNumbersScreen(onDial = {}, onClose = {})
        }

    @Test
    fun todayWithCourse() =
        capture("screen_today_course", height = 2400) {
            Today(CourseFixtures.data)
        }

    @Test
    fun courseEditor() =
        capture("screen_course_editor", height = 3600) {
            CourseEditor(
                medication = null,
                now = ReferenceFixtures.now,
                onSave = {},
                onDelete = {},
                onClose = {},
                initialName = "Amoxicilina",
                initialCalculator = CalculatorMedication.AMOXICILLIN,
                initialWeight = "12",
            )
        }

    @Test
    fun courseEditorDark() =
        capture("screen_course_editor_dark", dark = true) {
            CourseEditor(CourseFixtures.amoxicilina, now = ReferenceFixtures.now, onSave = {}, onDelete = {}, onClose = {})
        }

    @Test
    fun medicationsWithCourse() =
        capture("screen_medications_course") {
            MedicationsScreen(CourseFixtures.data.medications, onEdit = {}, onAdd = {})
        }

    @Test
    fun notificationsBanner() = capture("notifications_banner", height = 300) { PermissionsMissingBanner(onFix = {}) }

    @Test
    fun notificationsBannerDark() =
        capture("notifications_banner_dark", dark = true, height = 300) {
            PermissionsMissingBanner(onFix = {})
        }

    /** Definições on a device where no permission was given yet: both rows in red. */
    @Test
    @Config(qualifiers = "pt-rPT-w360dp-h1150dp-xxhdpi")
    fun settingsMissingPermissions() =
        capture("screen_settings_permissions") {
            SettingsScreen(
                ReferenceFixtures.data.settings,
                onChange = {},
                extras = {
                    AndroidSettingsExtras(
                        ReferenceFixtures.data.settings,
                        {},
                        onRequestNotifications = {},
                        onRequestExactAlarms = {},
                    )
                },
            )
        }

    /** The reminder settings with the alarm on (the default): the alarm sound row under the switch. */
    @Test
    fun settingsAlarmSound() =
        capture("screen_settings_alarm_sound", height = 2100) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                AndroidSettingsExtras(Settings(), {}, onRequestNotifications = {}, onRequestExactAlarms = {})
            }
        }

    @Test
    fun notificationsRationale() =
        capture("notifications_rationale") {
            NotificationsRationaleDialog(onAllow = {}, onOpenSettings = {}, onDismiss = {})
        }

    @Test
    fun medications() =
        capture("screen_medications") {
            MedicationsScreen(ReferenceFixtures.data.medications, onEdit = {}, onAdd = {})
        }

    /** Medicamentos with something archived (the box) and the pencil. */
    @Test
    fun medicationsWithArchive() =
        capture("screen_medications_archive_button") {
            MedicationsScreen(ReferenceFixtures.data.medications.drop(1), onEdit = {}, onAdd = {}, archivedCount = 1)
        }

    /** The pencil tapped: two selected, ready to archive or delete. */
    @Test
    fun medicationsSelecting() =
        capture("screen_medications_select") {
            MedicationsScreen(
                ReferenceFixtures.data.medications,
                onEdit = {},
                onAdd = {},
                initialSelection = setOf(ReferenceFixtures.omega3.id, ReferenceFixtures.magnesio.id),
            )
        }

    @Test
    fun archive() =
        capture("screen_archive") {
            ArchiveScreen(
                listOf(ReferenceFixtures.metformina, ReferenceFixtures.omega3),
                onEdit = {},
                onRestore = {},
                onDelete = {},
                onClose = {},
            )
        }

    @Test
    fun archiveSelectingDark() =
        capture("screen_archive_select_dark", dark = true) {
            ArchiveScreen(
                listOf(ReferenceFixtures.metformina, ReferenceFixtures.omega3),
                onEdit = {},
                onRestore = {},
                onDelete = {},
                onClose = {},
                initialSelection = setOf(ReferenceFixtures.omega3.id),
            )
        }

    /** A course with no end and no amount per dose. */
    @Test
    @Config(qualifiers = "+h1700dp")
    fun courseEditorOpenEnded() =
        capture("screen_course_editor_open_ended") {
            val medication = CourseFixtures.amoxicilina
            CourseEditor(
                medication.copy(course = medication.course!!.copy(amount = null, end = CourseEnd.Never)),
                now = ReferenceFixtures.now,
                onSave = {},
                onDelete = {},
                onClose = {},
            )
        }

    @Test
    fun editor() =
        capture("screen_editor") {
            MedicationEditor(ReferenceFixtures.omega3, today = date, onSave = {}, onDelete = {}, onClose = {})
        }

    /** A transdermal patch changed every 3 days, ten times: the new forms and the recurrence options. */
    @Test
    @Config(qualifiers = "+h1700dp")
    fun editorPatch() =
        capture("screen_editor_patch") {
            MedicationEditor(patch, today = date, onSave = {}, onDelete = {}, onClose = {})
        }

    @Test
    @Config(qualifiers = "+h1700dp")
    fun editorContraceptive() =
        capture("screen_editor_contraceptive") {
            MedicationEditor(
                patch.copy(
                    name = "Pílula",
                    strength = "",
                    shape = PillShape.ROUND_SCORED,
                    color = PillColor.PINK,
                    schedule = patch.schedule.copy(frequency = Frequency.Contraceptive(), occurrences = null, endDate = null),
                ),
                today = date,
                onSave = {},
                onDelete = {},
                onClose = {},
            )
        }

    @Test
    @Config(qualifiers = "+h1700dp")
    fun editorCycleDark() =
        capture("screen_editor_cycle_dark", dark = true) {
            MedicationEditor(
                patch.copy(
                    name = "Pílula",
                    strength = "",
                    shape = PillShape.ROUND_SCORED,
                    color = PillColor.PINK,
                    schedule =
                        patch.schedule.copy(
                            frequency = Frequency.Cycle(21, 7),
                            occurrences = null,
                            endDate = LocalDate(2027, 4, 22),
                        ),
                ),
                today = date,
                onSave = {},
                onDelete = {},
                onClose = {},
            )
        }

    /** The list summarises each recurrence: every 3 days ten times, every other week, monthly, a cycle. */
    @Test
    fun medicationsRecurrences() =
        capture("screen_medications_recurrences", height = 3000) {
            val inhaler =
                patch.copy(
                    id = "inhaler",
                    name = "Salbutamol",
                    strength = "100µg",
                    shape = PillShape.INHALER,
                    color = PillColor.BLUE,
                    schedule =
                        patch.schedule.copy(
                            doses = mapOf(TimeSlot.MORNING to 2, TimeSlot.EVENING to 2),
                            frequency = Frequency.Weekdays(setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY), everyWeeks = 2),
                            occurrences = null,
                        ),
                )
            val spray =
                inhaler.copy(
                    id = "spray",
                    name = "Mometasona",
                    strength = "50µg",
                    shape = PillShape.NASAL_SPRAY,
                    color = PillColor.GREEN,
                    schedule = inhaler.schedule.copy(frequency = Frequency.Daily, endDate = LocalDate(2026, 11, 5)),
                )
            val injection =
                inhaler.copy(
                    id = "injection",
                    name = "Vitamina B12",
                    strength = "1mg",
                    shape = PillShape.INJECTION,
                    color = PillColor.PINK,
                    schedule = patch.schedule.copy(frequency = Frequency.Monthly(), occurrences = null),
                )
            val drops =
                inhaler.copy(
                    id = "drops",
                    name = "Latanoprost",
                    strength = "",
                    shape = PillShape.DROPS,
                    color = PillColor.TEAL,
                    schedule = inhaler.schedule.copy(doses = mapOf(TimeSlot.BEDTIME to 1), frequency = Frequency.Cycle(21, 7)),
                )
            MedicationsScreen(listOf(patch, inhaler, spray, injection, drops), onEdit = {}, onAdd = {})
        }

    /** Every form in every colour, as drawn by the shared painter. */
    @Test
    fun forms() = capture("pill_forms", height = 1500) { FormsGallery() }

    @Test
    fun formsDark() = capture("pill_forms_dark", dark = true, height = 1500) { FormsGallery() }

    @Composable
    private fun FormsGallery() {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PillShape.entries.forEach { shape ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillColor.entries.forEach { color -> PillIcon(shape, color, height = 26.dp) }
                }
            }
        }
    }

    @Test
    fun history() {
        val data =
            morningTaken
                .logDose(ReferenceFixtures.omega3.id, date, TimeSlot.MIDDAY, DoseStatus.TAKEN, 0L)
                .logSlot(LocalDate(2026, 10, 21), TimeSlot.MORNING, DoseStatus.TAKEN, 0L)
                .logSlot(LocalDate(2026, 10, 21), TimeSlot.EVENING, DoseStatus.SKIPPED, 0L)
        capture("screen_history") { HistoryScreen(data.adherence(ReferenceFixtures.now, days = 3)) }
    }

    @Test
    fun symptoms() =
        capture("screen_symptoms") {
            SymptomsScreen(symptoms = sampleSymptoms, onAdd = {}, onEdit = {}, onDelete = {}, photos = samplePhotos)
        }

    @Test
    fun symptomsDark() =
        capture("screen_symptoms_dark", dark = true) {
            SymptomsScreen(symptoms = sampleSymptoms, onAdd = {}, onEdit = {}, onDelete = {}, photos = samplePhotos)
        }

    @Test
    fun symptomsEmpty() =
        capture("screen_symptoms_empty") {
            SymptomsScreen(symptoms = emptyList(), onAdd = {}, onEdit = {}, onDelete = {})
        }

    /** After the bin at the top right: two of three picked to delete. */
    @Test
    fun symptomsSelecting() =
        capture("screen_symptoms_selecting") {
            SymptomsScreen(
                symptoms = sampleSymptoms,
                onAdd = {},
                onEdit = {},
                onDelete = {},
                photos = samplePhotos,
                initialSelection = setOf("vomiting", "dizziness"),
            )
        }

    // Tall enough for the photo section at the end of the form.
    @Test
    @Config(qualifiers = "pt-rPT-w360dp-h1000dp-xxhdpi")
    fun symptomEditor() =
        capture("screen_symptom_editor") {
            SymptomEditor(symptom = null, now = ReferenceFixtures.now, onSave = {}, onDelete = {}, onClose = {}, photos = samplePhotos)
        }

    @Test
    @Config(qualifiers = "pt-rPT-w360dp-h1100dp-xxhdpi")
    fun symptomEditorWithPhotoDark() =
        capture("screen_symptom_editor_photo_dark", dark = true) {
            SymptomEditor(
                symptom = sampleSymptoms[1],
                now = ReferenceFixtures.now,
                onSave = {},
                onDelete = {},
                onClose = {},
                photos = samplePhotos,
            )
        }

    /** Definições → Sintomas → Mostrar no Histórico on: each day lists its symptoms under the doses. */
    @Test
    fun historyWithSymptoms() {
        val data =
            morningTaken
                .logDose(ReferenceFixtures.omega3.id, date, TimeSlot.MIDDAY, DoseStatus.TAKEN, 0L)
                .logSlot(LocalDate(2026, 10, 21), TimeSlot.MORNING, DoseStatus.TAKEN, 0L)
                .logSlot(LocalDate(2026, 10, 21), TimeSlot.EVENING, DoseStatus.SKIPPED, 0L)
        capture("screen_history_symptoms") {
            HistoryScreen(data.adherence(ReferenceFixtures.now, days = 3), symptoms = sampleSymptoms)
        }
    }

    @Test
    fun settings() = capture("screen_settings", height = 2400) { SettingsScreen(ReferenceFixtures.data.settings, onChange = {}) }

    @Test
    fun settingsDark() =
        capture("screen_settings_dark", dark = true, height = 2400) {
            SettingsScreen(ReferenceFixtures.data.settings.copy(stockDisplay = StockDisplay.BLISTERS), onChange = {})
        }

    @Test
    fun editorDark() =
        capture("screen_editor_dark", dark = true) {
            MedicationEditor(ReferenceFixtures.metformina, today = date, onSave = {}, onDelete = {}, onClose = {})
        }

    private val patch =
        Medication(
            id = "patch",
            name = "Nicotina",
            strength = "14mg/24h",
            shape = PillShape.PATCH,
            color = PillColor.PEACH,
            schedule =
                Schedule(
                    doses = mapOf(TimeSlot.MORNING to 1),
                    frequency = Frequency.EveryNDays(3),
                    startDate = date,
                    occurrences = 10,
                ),
            stock = Stock(remaining = 8),
        )

    @Composable
    private fun Today(
        data: AppData,
        stockDisplay: StockDisplay = StockDisplay.JARS,
        stockAlerts: Set<String> = emptySet(),
    ) {
        TodayScreen(
            now = ReferenceFixtures.now,
            stockDisplay = stockDisplay,
            stockAlerts = stockAlerts,
            plan = data.planFor(date),
            lowStock = data.lowStock(),
            medications = data.activeMedications,
            onLogDose = { _, _, _ -> },
            onUndoDose = { _, _ -> },
            onLogSlot = {},
            onRefill = { _, _ -> },
            onAddMedication = {},
            courses = data.activeCourses(ReferenceFixtures.now),
        )
    }

    private val sampleSymptoms =
        listOf(
            Symptom("vomiting", "Vómitos", LocalDateTime(date, LocalTime(9, 15))),
            Symptom("rash", "Manchas na pele", LocalDateTime(date, LocalTime(14, 30)), photo = "rash.jpg"),
            Symptom("dizziness", "Tonturas", LocalDateTime(LocalDate(2026, 10, 21), LocalTime(22, 0))),
        )

    private val samplePhotos = FakePhotoStore(stored = mutableMapOf("rash.jpg" to samplePhoto()))

    private fun capture(
        name: String,
        dark: Boolean = false,
        height: Int? = null,
        prepare: () -> Unit = {},
        content: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            TempusTheme(darkTheme = dark) {
                val size = if (height != null) Modifier.fillMaxWidth().height(height.dp / 3) else Modifier.fillMaxSize()
                Box(size.brandBackground(TempusTheme.colors)) { content() }
            }
        }
        prepare()
        composeRule.onRoot().captureRoboImage("src/test/screenshots/$name.png", screenshotOptions)
    }
}
