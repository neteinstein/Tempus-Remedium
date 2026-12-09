package org.mariacf.tempusremedium.core.contacts

/** The sections of https://mariacf.pt/sns/ ("Contactos úteis do SNS"), in the page's order. */
enum class ContactGroup {
    /** "Emergência" */
    EMERGENCY,

    /** "Saúde mental e apoio emocional" */
    MENTAL_HEALTH,

    /** "Crianças, famílias e violência" */
    FAMILIES_AND_VIOLENCE,

    /** "Outras linhas úteis" */
    OTHER,
}

/**
 * The phone lines listed on https://mariacf.pt/sns/, in the page's order, with their numbers as
 * the page writes them. Names and descriptions are translated strings of the ui module.
 */
enum class EmergencyContact(
    val group: ContactGroup,
    /** As shown, grouped the way the page groups it ("808 24 24 24"). */
    val number: String,
) {
    EMERGENCY_112(ContactGroup.EMERGENCY, "112"),
    SNS_24(ContactGroup.EMERGENCY, "808 24 24 24"),
    CIAV(ContactGroup.EMERGENCY, "800 250 250"),
    SNS_24_PSYCHOLOGICAL(ContactGroup.MENTAL_HEALTH, "808 24 24 24"),
    SOS_VOZ_AMIGA(ContactGroup.MENTAL_HEALTH, "213 544 545"),
    CONVERSA_AMIGA(ContactGroup.MENTAL_HEALTH, "808 237 327"),
    SOS_CRIANCA(ContactGroup.FAMILIES_AND_VIOLENCE, "116 111"),
    APAV(ContactGroup.FAMILIES_AND_VIOLENCE, "116 006"),
    DOMESTIC_VIOLENCE(ContactGroup.FAMILIES_AND_VIOLENCE, "800 202 148"),
    SOCIAL_EMERGENCY(ContactGroup.FAMILIES_AND_VIOLENCE, "144"),
    LINHA_VIDA(ContactGroup.OTHER, "1414"),
    ;

    /** The digits to dial, without the spaces of [number]. */
    val digits: String get() = number.filter(Char::isDigit)

    /** Opens the phone's dialer with the number typed in, without calling. */
    val telUri: String get() = "tel:$digits"

    companion object {
        /** Every group with its lines, both in the page's order. */
        val byGroup: List<Pair<ContactGroup, List<EmergencyContact>>> =
            ContactGroup.entries.map { group -> group to entries.filter { it.group == group } }
    }
}
