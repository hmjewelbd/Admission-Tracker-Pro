package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.AdmissionCategory
import com.example.data.model.AdmissionNotice
import com.example.data.model.ContactCategory
import com.example.data.model.EmergencyContact
import com.example.data.model.NoticeStatus
import com.example.data.model.TransportMode
import com.example.data.model.TransportRoute
import com.example.data.model.UniversityCampus

@Composable
fun NoticeEditDialog(
    initial: AdmissionNotice?,
    onDismiss: () -> Unit,
    onSave: (AdmissionNotice) -> Unit
) {
    var universityName by remember { mutableStateOf(initial?.universityName.orEmpty()) }
    var universityShort by remember { mutableStateOf(initial?.universityShort.orEmpty()) }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var unit by remember { mutableStateOf(initial?.unit ?: "All Units") }
    var category by remember { mutableStateOf(initial?.category ?: AdmissionCategory.GENERAL.name) }
    var appStart by remember { mutableStateOf(initial?.applicationStart.orEmpty()) }
    var deadline by remember { mutableStateOf(initial?.applicationDeadline.orEmpty()) }
    var examDate by remember { mutableStateOf(initial?.examDate.orEmpty()) }
    var fee by remember { mutableStateOf(initial?.applicationFee.orEmpty()) }
    var eligibility by remember { mutableStateOf(initial?.eligibility.orEmpty()) }
    var officialUrl by remember { mutableStateOf(initial?.officialUrl.orEmpty()) }
    var summary by remember { mutableStateOf(initial?.summary.orEmpty()) }
    var status by remember { mutableStateOf(initial?.status ?: NoticeStatus.OPEN.name) }

    val canSave = universityName.trim().length >= 2 &&
        universityShort.trim().isNotEmpty() &&
        title.trim().length >= 3 &&
        deadline.trim().isNotEmpty() &&
        examDate.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "নতুন নোটিশ যোগ করুন" else "নোটিশ সম্পাদনা") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = universityShort,
                    onValueChange = { universityShort = it },
                    label = { Text("Short Name (e.g. RU, DU) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = universityName,
                    onValueChange = { universityName = it },
                    label = { Text("University Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notice Title *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit(s)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(AdmissionCategory.GENERAL, AdmissionCategory.ENGINEERING, AdmissionCategory.MEDICAL, AdmissionCategory.GST).forEach { cat ->
                        FilterChip(
                            selected = category == cat.name,
                            onClick = { category = cat.name },
                            label = { Text(cat.name.take(4)) }
                        )
                    }
                }
                OutlinedTextField(
                    value = appStart,
                    onValueChange = { appStart = it },
                    label = { Text("Start Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Deadline (YYYY-MM-DD) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = examDate,
                    onValueChange = { examDate = it },
                    label = { Text("Exam Date (YYYY-MM-DD) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fee,
                    onValueChange = { fee = it },
                    label = { Text("Application Fee") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = eligibility,
                    onValueChange = { eligibility = it },
                    label = { Text("Eligibility") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = officialUrl,
                    onValueChange = { officialUrl = it },
                    label = { Text("Official URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Summary") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(NoticeStatus.OPEN, NoticeStatus.CLOSING_SOON, NoticeStatus.UPCOMING).forEach { st ->
                        FilterChip(
                            selected = status == st.name,
                            onClick = { status = st.name },
                            label = { Text(st.labelEn) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        AdmissionNotice(
                            id = initial?.id.orEmpty(),
                            universityId = initial?.universityId?.ifBlank { universityShort.lowercase() } ?: universityShort.lowercase(),
                            universityName = universityName,
                            universityShort = universityShort,
                            title = title,
                            unit = unit.ifBlank { "All Units" },
                            category = category,
                            applicationStart = appStart,
                            applicationDeadline = deadline,
                            examDate = examDate,
                            applicationFee = fee,
                            eligibility = eligibility,
                            officialUrl = officialUrl,
                            sourceUrl = initial?.sourceUrl?.ifBlank { "https://admission-calendar.com/" } ?: "https://admission-calendar.com/",
                            summary = summary,
                            status = status
                        )
                    )
                }
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CampusEditDialog(
    initial: UniversityCampus?,
    onDismiss: () -> Unit,
    onSave: (UniversityCampus) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var shortName by remember { mutableStateOf(initial?.shortName.orEmpty()) }
    var city by remember { mutableStateOf(initial?.city.orEmpty()) }
    var address by remember { mutableStateOf(initial?.address.orEmpty()) }
    var latText by remember { mutableStateOf(initial?.latitude?.toString() ?: "24.3685") }
    var lngText by remember { mutableStateOf(initial?.longitude?.toString() ?: "88.6378") }
    var website by remember { mutableStateOf(initial?.website.orEmpty()) }
    var deptsText by remember { mutableStateOf(initial?.departments?.joinToString("\n").orEmpty()) }

    val lat = latText.toDoubleOrNull()
    val lng = lngText.toDoubleOrNull()
    val canSave = name.trim().length >= 2 && shortName.isNotBlank() && city.trim().length >= 2 &&
        address.trim().length >= 2 && lat != null && lng != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "নতুন ক্যাম্পাস যোগ" else "ক্যাম্পাস আপডেট") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = shortName, onValueChange = { shortName = it }, label = { Text("Short Name *") }, singleLine = true)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("University Name *") })
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City *") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address *") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = latText, onValueChange = { latText = it }, label = { Text("Latitude *") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = lngText, onValueChange = { lngText = it }, label = { Text("Longitude *") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website") }, singleLine = true)
                OutlinedTextField(
                    value = deptsText,
                    onValueChange = { deptsText = it },
                    label = { Text("Departments (1 per line: Name | Building | lat,lng)") },
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        UniversityCampus(
                            id = initial?.id.orEmpty(),
                            name = name,
                            shortName = shortName,
                            city = city,
                            category = initial?.category ?: AdmissionCategory.GENERAL.name,
                            latitude = lat ?: 0.0,
                            longitude = lng ?: 0.0,
                            address = address,
                            website = website,
                            departments = deptsText.lines().map { it.trim() }.filter { it.isNotBlank() }
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TransportEditDialog(
    initial: TransportRoute?,
    onDismiss: () -> Unit,
    onSave: (TransportRoute) -> Unit
) {
    var destination by remember { mutableStateOf(initial?.destinationCity.orEmpty()) }
    var university by remember { mutableStateOf(initial?.universityName.orEmpty()) }
    var mode by remember { mutableStateOf(initial?.mode ?: TransportMode.TRAIN.name) }
    var carrier by remember { mutableStateOf(initial?.carrierName.orEmpty()) }
    var departure by remember { mutableStateOf(initial?.departurePoint.orEmpty()) }
    var schedule by remember { mutableStateOf(initial?.schedule.orEmpty()) }
    var duration by remember { mutableStateOf(initial?.duration.orEmpty()) }
    var fare by remember { mutableStateOf(initial?.fareRange.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    val canSave = destination.trim().length >= 2 && university.trim().length >= 2 &&
        carrier.trim().length >= 2 && departure.trim().length >= 2 &&
        schedule.trim().length >= 2 && duration.isNotBlank() && fare.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "নতুন রুট যোগ" else "রুট সম্পাদনা") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TransportMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m.name,
                            onClick = { mode = m.name },
                            label = { Text(m.name) }
                        )
                    }
                }
                OutlinedTextField(value = destination, onValueChange = { destination = it }, label = { Text("Destination City *") })
                OutlinedTextField(value = university, onValueChange = { university = it }, label = { Text("Universities *") })
                OutlinedTextField(value = carrier, onValueChange = { carrier = it }, label = { Text("Train / Bus Operator *") })
                OutlinedTextField(value = departure, onValueChange = { departure = it }, label = { Text("Departure Point (Rajshahi) *") })
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule *") })
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration *") })
                OutlinedTextField(value = fare, onValueChange = { fare = it }, label = { Text("Fare Range *") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        TransportRoute(
                            id = initial?.id.orEmpty(),
                            originCity = "Rajshahi",
                            destinationCity = destination,
                            universityName = university,
                            mode = mode,
                            carrierName = carrier,
                            departurePoint = departure,
                            schedule = schedule,
                            duration = duration,
                            fareRange = fare,
                            notes = notes
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ContactEditDialog(
    initial: EmergencyContact?,
    onDismiss: () -> Unit,
    onSave: (EmergencyContact) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var org by remember { mutableStateOf(initial?.organization.orEmpty()) }
    var category by remember { mutableStateOf(initial?.category ?: ContactCategory.ADMISSION.name) }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var hours by remember { mutableStateOf(initial?.hours.orEmpty()) }

    val canSave = title.trim().length >= 2 && org.trim().length >= 2 && phone.trim().length >= 3

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "জরুরি নম্বর যোগ" else "যোগাযোগ সম্পাদনা") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContactCategory.entries.forEach { c ->
                        FilterChip(
                            selected = category == c.name,
                            onClick = { category = c.name },
                            label = { Text(c.name.take(5)) }
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") })
                OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Organization *") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone *") })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Service Hours") })
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onSave(
                        EmergencyContact(
                            id = initial?.id.orEmpty(),
                            title = title,
                            organization = org,
                            category = category,
                            phone = phone,
                            email = email,
                            hours = hours
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
