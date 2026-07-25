package com.example.businesscard

fun buildVCard(
    fullName: String,
    role: String,
    email: String,
    linkedInUrl: String,
    portfolioUrl: String
): String {
    val nameParts = fullName.trim().split(" ")
    val familyName = nameParts.last()
    val givenName = nameParts.dropLast(1).joinToString(" ")

    return buildString {
        append("BEGIN:VCARD\r\n")
        append("VERSION:3.0\r\n")
        append("N:$familyName;$givenName;;;\r\n")
        append("FN:$fullName\r\n")
        append("TITLE:$role\r\n")
        append("EMAIL;TYPE=INTERNET:$email\r\n")
        append("URL:https://$portfolioUrl\r\n")
        append("URL:https://$linkedInUrl\r\n")
        append("END:VCARD")
    }
}
