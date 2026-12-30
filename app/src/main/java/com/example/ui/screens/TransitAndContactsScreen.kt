package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ContactCategory
import com.example.data.model.EmergencyContact
import com.example.data.model.TransportMode
import com.example.data.model.TransportRoute
import com.example.ui.components.EmptyStateView
import com.example.utils.MapAndShareHelper

@Composable
fun TransitAndContactsScreen(
    routes: List<TransportRoute>,
    contacts: List<EmergencyContact>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Rajshahi Transit, 1 = Emergency Contacts
    var selectedMode by remember { mutableStateOf("ALL") }
    var selectedContactCat by remember { mutableStateOf("ALL") }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_rajshahi_transit)
    } else {
        null
    }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            SegmentedButton(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("tab_rajshahi_transit")
            ) {
                Text("রাজশাহী যাতায়াত")
            }
            SegmentedButton(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("tab_emergency_contacts")
            ) {
                Text("জরুরি যোগাযোগ")
            }
        }

        if (activeTab == 0) {
            val filteredRoutes = routes.filter {
                selectedMode == "ALL" || it.mode.equals(selectedMode, ignoreCase = true)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(shape = MaterialTheme.shapes.large) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_rajshahi_transit,
                                contentDescription = "Rajshahi bus and train transport banner",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xCC0F172A))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "রাজশাহী → সকল বিশ্ববিদ্যালয় যাতায়াত",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "বাস ও আন্তঃনগর ট্রেনের সময়সূচি ও ভাড়া",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedMode == "ALL",
                            onClick = { selectedMode = "ALL" },
                            label = { Text("সব মাধ্যম") }
                        )
                        FilterChip(
                            selected = selectedMode == TransportMode.TRAIN.name,
                            onClick = { selectedMode = TransportMode.TRAIN.name },
                            label = { Text("ট্রেন (Train)") },
                            leadingIcon = { Icon(Icons.Outlined.Train, null, Modifier.size(16.dp)) }
                        )
                        FilterChip(
                            selected = selectedMode == TransportMode.BUS.name,
                            onClick = { selectedMode = TransportMode.BUS.name },
                            label = { Text("বাস (Bus)") },
                            leadingIcon = { Icon(Icons.Outlined.DirectionsBus, null, Modifier.size(16.dp)) }
                        )
                    }
                }

                if (filteredRoutes.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Outlined.Train,
                            title = "কোনো রুট পাওয়া যায়নি",
                            subtitle = "অন্য মাধ্যম নির্বাচন করুন।"
                        )
                    }
                } else {
                    items(filteredRoutes, key = { it.id }) { route ->
                        val isTrain = route.mode.equals(TransportMode.TRAIN.name, ignoreCase = true)
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isTrain) Icons.Outlined.Train else Icons.Outlined.DirectionsBus,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${route.originCity} → ${route.destinationCity}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = route.duration,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = route.carrierName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "কভার করা ভার্সিটি: ${route.universityName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "ছাড়ার স্থান: ${route.departurePoint}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "সময়সূচি: ${route.schedule}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "ভাড়া: ${route.fareRange}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                if (route.notes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = route.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val filteredContacts = contacts.filter {
                selectedContactCat == "ALL" || it.category.equals(selectedContactCat, ignoreCase = true)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedContactCat == "ALL",
                                onClick = { selectedContactCat = "ALL" },
                                label = { Text("সব নম্বর") }
                            )
                        }
                        items(ContactCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedContactCat == cat.name,
                                onClick = { selectedContactCat = cat.name },
                                label = { Text(cat.labelBn) }
                            )
                        }
                    }
                }

                items(filteredContacts, key = { it.id }) { contact ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = contact.organization,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = contact.phone,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (contact.email.isNotBlank()) {
                                    Text(
                                        text = contact.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (contact.hours.isNotBlank()) {
                                    Text(
                                        text = contact.hours,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = { MapAndShareHelper.dialPhone(context, contact.phone) },
                                    modifier = Modifier.testTag("call_contact_${contact.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Call,
                                        contentDescription = "Call ${contact.title}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (contact.email.isNotBlank()) {
                                    IconButton(
                                        onClick = { MapAndShareHelper.sendEmail(context, contact.email, contact.title) },
                                        modifier = Modifier.testTag("email_contact_${contact.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Email,
                                            contentDescription = "Email ${contact.title}",
                                            tint = MaterialTheme.colorScheme.secondary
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
