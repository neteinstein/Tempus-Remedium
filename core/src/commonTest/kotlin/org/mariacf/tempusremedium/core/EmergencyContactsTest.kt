package org.mariacf.tempusremedium.core

import org.mariacf.tempusremedium.core.contacts.ContactGroup
import org.mariacf.tempusremedium.core.contacts.EmergencyContact
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EmergencyContactsTest {
    @Test
    fun listsTheNumbersOfThePageInItsOrder() {
        assertEquals(
            listOf(
                "112",
                "808 24 24 24",
                "800 250 250",
                "808 24 24 24",
                "213 544 545",
                "808 237 327",
                "116 111",
                "116 006",
                "800 202 148",
                "144",
                "1414",
            ),
            EmergencyContact.entries.map { it.number },
        )
    }

    @Test
    fun dialsTheDigitsWithoutSpaces() {
        assertEquals("tel:112", EmergencyContact.EMERGENCY_112.telUri)
        assertEquals("tel:808242424", EmergencyContact.SNS_24.telUri)
        assertEquals("tel:800202148", EmergencyContact.DOMESTIC_VIOLENCE.telUri)
        assertTrue(EmergencyContact.entries.all { contact -> contact.digits.all(Char::isDigit) && contact.digits.isNotEmpty() })
    }

    @Test
    fun groupsTheLinesLikeThePage() {
        assertEquals(
            listOf(
                ContactGroup.EMERGENCY to
                    listOf(EmergencyContact.EMERGENCY_112, EmergencyContact.SNS_24, EmergencyContact.CIAV),
                ContactGroup.MENTAL_HEALTH to
                    listOf(EmergencyContact.SNS_24_PSYCHOLOGICAL, EmergencyContact.SOS_VOZ_AMIGA, EmergencyContact.CONVERSA_AMIGA),
                ContactGroup.FAMILIES_AND_VIOLENCE to
                    listOf(
                        EmergencyContact.SOS_CRIANCA,
                        EmergencyContact.APAV,
                        EmergencyContact.DOMESTIC_VIOLENCE,
                        EmergencyContact.SOCIAL_EMERGENCY,
                    ),
                ContactGroup.OTHER to listOf(EmergencyContact.LINHA_VIDA),
            ),
            EmergencyContact.byGroup,
        )
    }
}
