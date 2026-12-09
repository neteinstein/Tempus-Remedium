package org.mariacf.tempusremedium.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.mariacf.tempusremedium.core.contacts.ContactGroup
import org.mariacf.tempusremedium.core.contacts.EmergencyContact
import org.mariacf.tempusremedium.ui.PlatformBackHandler
import org.mariacf.tempusremedium.ui.components.BrandButton
import org.mariacf.tempusremedium.ui.components.ScreenHeader
import org.mariacf.tempusremedium.ui.components.SoftButton
import org.mariacf.tempusremedium.ui.components.brandBackground
import org.mariacf.tempusremedium.ui.components.glass
import org.mariacf.tempusremedium.ui.resources.Res
import org.mariacf.tempusremedium.ui.resources.action_back
import org.mariacf.tempusremedium.ui.resources.contact_112_desc
import org.mariacf.tempusremedium.ui.resources.contact_112_name
import org.mariacf.tempusremedium.ui.resources.contact_112_venue
import org.mariacf.tempusremedium.ui.resources.contact_apav_desc
import org.mariacf.tempusremedium.ui.resources.contact_apav_name
import org.mariacf.tempusremedium.ui.resources.contact_apav_venue
import org.mariacf.tempusremedium.ui.resources.contact_ciav_desc
import org.mariacf.tempusremedium.ui.resources.contact_ciav_name
import org.mariacf.tempusremedium.ui.resources.contact_ciav_venue
import org.mariacf.tempusremedium.ui.resources.contact_conversa_amiga_desc
import org.mariacf.tempusremedium.ui.resources.contact_conversa_amiga_name
import org.mariacf.tempusremedium.ui.resources.contact_conversa_amiga_venue
import org.mariacf.tempusremedium.ui.resources.contact_domestic_violence_desc
import org.mariacf.tempusremedium.ui.resources.contact_domestic_violence_name
import org.mariacf.tempusremedium.ui.resources.contact_domestic_violence_venue
import org.mariacf.tempusremedium.ui.resources.contact_linha_vida_desc
import org.mariacf.tempusremedium.ui.resources.contact_linha_vida_name
import org.mariacf.tempusremedium.ui.resources.contact_linha_vida_venue
import org.mariacf.tempusremedium.ui.resources.contact_sns24_desc
import org.mariacf.tempusremedium.ui.resources.contact_sns24_name
import org.mariacf.tempusremedium.ui.resources.contact_sns24_psych_desc
import org.mariacf.tempusremedium.ui.resources.contact_sns24_psych_name
import org.mariacf.tempusremedium.ui.resources.contact_sns24_psych_venue
import org.mariacf.tempusremedium.ui.resources.contact_sns24_venue
import org.mariacf.tempusremedium.ui.resources.contact_social_emergency_desc
import org.mariacf.tempusremedium.ui.resources.contact_social_emergency_name
import org.mariacf.tempusremedium.ui.resources.contact_social_emergency_venue
import org.mariacf.tempusremedium.ui.resources.contact_sos_crianca_desc
import org.mariacf.tempusremedium.ui.resources.contact_sos_crianca_name
import org.mariacf.tempusremedium.ui.resources.contact_sos_crianca_venue
import org.mariacf.tempusremedium.ui.resources.contact_voz_amiga_desc
import org.mariacf.tempusremedium.ui.resources.contact_voz_amiga_name
import org.mariacf.tempusremedium.ui.resources.contact_voz_amiga_venue
import org.mariacf.tempusremedium.ui.resources.emergency_call_112
import org.mariacf.tempusremedium.ui.resources.emergency_call_sns24
import org.mariacf.tempusremedium.ui.resources.emergency_dial
import org.mariacf.tempusremedium.ui.resources.emergency_eyebrow
import org.mariacf.tempusremedium.ui.resources.emergency_footer
import org.mariacf.tempusremedium.ui.resources.emergency_group_emergency
import org.mariacf.tempusremedium.ui.resources.emergency_group_families
import org.mariacf.tempusremedium.ui.resources.emergency_group_mental_health
import org.mariacf.tempusremedium.ui.resources.emergency_group_other
import org.mariacf.tempusremedium.ui.resources.emergency_intro
import org.mariacf.tempusremedium.ui.resources.emergency_title
import org.mariacf.tempusremedium.ui.theme.TempusTheme
import org.mariacf.tempusremedium.ui.theme.Tint
import org.mariacf.tempusremedium.ui.theme.TintColors

/**
 * Contactos úteis do SNS, as on https://mariacf.pt/sns/: the phone lines by section. Tapping a
 * line (or "Ligar 112") hands its number to [onDial], which opens the phone's dialer with it typed in.
 */
@Composable
fun EmergencyNumbersScreen(
    onDial: (EmergencyContact) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PlatformBackHandler(enabled = true, onBack = onClose)
    val palette = TempusTheme.colors
    val type = TempusTheme.type
    Column(
        modifier
            .fillMaxSize()
            .brandBackground(palette)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        IconButton(onClick = onClose, modifier = Modifier.padding(start = 4.dp, top = 4.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_back), tint = palette.ink)
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ScreenHeader(stringResource(Res.string.emergency_eyebrow), stringResource(Res.string.emergency_title))
                Text(
                    stringResource(Res.string.emergency_intro),
                    style = type.bodyText,
                    color = palette.inkSoft,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                FlowRow(
                    Modifier.padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BrandButton(stringResource(Res.string.emergency_call_112), onClick = { onDial(EmergencyContact.EMERGENCY_112) })
                    SoftButton(
                        stringResource(Res.string.emergency_call_sns24, EmergencyContact.SNS_24.number),
                        onClick = { onDial(EmergencyContact.SNS_24) },
                    )
                }
            }
            EmergencyContact.byGroup.forEach { (group, contacts) ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(group.title),
                        style = type.title,
                        color = palette.ink,
                        modifier = Modifier.padding(horizontal = 8.dp).semantics { heading() },
                    )
                    contacts.forEach { contact -> ContactCard(contact, onDial = { onDial(contact) }) }
                }
            }
            Text(
                stringResource(Res.string.emergency_footer),
                style = type.bodySmall,
                color = palette.inkMute,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

/** A `.pub.contacto` card of mariacf.pt: tint stripe, label, the number in Fraunces, then the details. */
@Composable
private fun ContactCard(
    contact: EmergencyContact,
    onDial: () -> Unit,
) {
    val palette = TempusTheme.colors
    val type = TempusTheme.type
    val tint = contact.tint(palette.tints)
    val text = contact.text
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .glass(shape, palette, elevation = 6.dp)
            .clip(shape)
            .drawBehind { drawRect(tint.color, size = Size(STRIPE_WIDTH.toPx(), size.height)) }
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(Res.string.emergency_dial, contact.number),
                onClick = onDial,
            ).padding(start = 22.dp, end = 18.dp, top = 18.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(text.name).uppercase(),
            style = type.slotLabel,
            color = tint.color,
            modifier =
                Modifier
                    .background(tint.soft, RoundedCornerShape(5.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                contact.number,
                style = type.title.copy(fontSize = 28.sp, lineHeight = 32.sp),
                color = tint.color,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(40.dp).background(tint.soft, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Call, contentDescription = null, tint = tint.color, modifier = Modifier.size(20.dp))
            }
        }
        Text(
            stringResource(text.venue),
            style = type.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.inkSoft,
        )
        Text(stringResource(text.description), style = type.bodySmall, color = palette.inkSoft)
    }
}

private val STRIPE_WIDTH = 5.dp

private class ContactText(
    val name: StringResource,
    val venue: StringResource,
    val description: StringResource,
)

private val ContactGroup.title: StringResource
    get() =
        when (this) {
            ContactGroup.EMERGENCY -> Res.string.emergency_group_emergency
            ContactGroup.MENTAL_HEALTH -> Res.string.emergency_group_mental_health
            ContactGroup.FAMILIES_AND_VIOLENCE -> Res.string.emergency_group_families
            ContactGroup.OTHER -> Res.string.emergency_group_other
        }

private val EmergencyContact.text: ContactText
    get() =
        when (this) {
            EmergencyContact.EMERGENCY_112 -> {
                ContactText(Res.string.contact_112_name, Res.string.contact_112_venue, Res.string.contact_112_desc)
            }

            EmergencyContact.SNS_24 -> {
                ContactText(Res.string.contact_sns24_name, Res.string.contact_sns24_venue, Res.string.contact_sns24_desc)
            }

            EmergencyContact.CIAV -> {
                ContactText(Res.string.contact_ciav_name, Res.string.contact_ciav_venue, Res.string.contact_ciav_desc)
            }

            EmergencyContact.SNS_24_PSYCHOLOGICAL -> {
                ContactText(Res.string.contact_sns24_psych_name, Res.string.contact_sns24_psych_venue, Res.string.contact_sns24_psych_desc)
            }

            EmergencyContact.SOS_VOZ_AMIGA -> {
                ContactText(Res.string.contact_voz_amiga_name, Res.string.contact_voz_amiga_venue, Res.string.contact_voz_amiga_desc)
            }

            EmergencyContact.CONVERSA_AMIGA -> {
                ContactText(
                    Res.string.contact_conversa_amiga_name,
                    Res.string.contact_conversa_amiga_venue,
                    Res.string.contact_conversa_amiga_desc,
                )
            }

            EmergencyContact.SOS_CRIANCA -> {
                ContactText(Res.string.contact_sos_crianca_name, Res.string.contact_sos_crianca_venue, Res.string.contact_sos_crianca_desc)
            }

            EmergencyContact.APAV -> {
                ContactText(Res.string.contact_apav_name, Res.string.contact_apav_venue, Res.string.contact_apav_desc)
            }

            EmergencyContact.DOMESTIC_VIOLENCE -> {
                ContactText(
                    Res.string.contact_domestic_violence_name,
                    Res.string.contact_domestic_violence_venue,
                    Res.string.contact_domestic_violence_desc,
                )
            }

            EmergencyContact.SOCIAL_EMERGENCY -> {
                ContactText(
                    Res.string.contact_social_emergency_name,
                    Res.string.contact_social_emergency_venue,
                    Res.string.contact_social_emergency_desc,
                )
            }

            EmergencyContact.LINHA_VIDA -> {
                ContactText(Res.string.contact_linha_vida_name, Res.string.contact_linha_vida_venue, Res.string.contact_linha_vida_desc)
            }
        }

/** The tint class each card has on mariacf.pt/sns. */
private fun EmergencyContact.tint(tints: TintColors): Tint =
    when (this) {
        EmergencyContact.EMERGENCY_112,
        EmergencyContact.SOS_CRIANCA,
        EmergencyContact.DOMESTIC_VIOLENCE,
        -> tints.coral

        EmergencyContact.SNS_24,
        EmergencyContact.CONVERSA_AMIGA,
        EmergencyContact.LINHA_VIDA,
        -> tints.teal

        EmergencyContact.CIAV,
        EmergencyContact.SNS_24_PSYCHOLOGICAL,
        EmergencyContact.APAV,
        -> tints.violet

        EmergencyContact.SOS_VOZ_AMIGA,
        EmergencyContact.SOCIAL_EMERGENCY,
        -> tints.sun
    }
