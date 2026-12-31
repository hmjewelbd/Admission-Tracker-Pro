package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CampusDepartment
import com.example.data.model.UniversityCampus
import com.example.ui.components.EmptyStateView
import com.example.utils.MapAndShareHelper

@Composable
fun CampusMapScreen(
    universities: List<UniversityCampus>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    val filteredUniversities = remember(universities, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) {
            universities
        } else {
            universities.filter { uni ->
                uni.name.lowercase().contains(q) ||
                    uni.shortName.lowercase().contains(q) ||
                    uni.city.lowercase().contains(q) ||
                    uni.address.lowercase().contains(q)
            }
        }
    }
    var selectedId by remember(universities) {
        mutableStateOf(universities.firstOrNull()?.id.orEmpty())
    }
    val selected = filteredUniversities.firstOrNull { it.id == selectedId }
        ?: filteredUniversities.firstOrNull()
        ?: universities.firstOrNull { it.id == selectedId }
        ?: universities.firstOrNull()
    var distanceKm by remember(selected?.id) {
        mutableStateOf(
            selected?.let {
                MapAndShareHelper.estimateDistanceKmFromLastKnown(context, it.latitude, it.longitude)
            }
        )
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && selected != null) {
            distanceKm = MapAndShareHelper.estimateDistanceKmFromLastKnown(
                context,
                selected.latitude,
                selected.longitude
            )
        }
    }

    if (selected == null) {
        EmptyStateView(
            icon = Icons.Outlined.Map,
            title = "ক্যাম্পাস তথ্য নেই"
        )
        return
    }

    val departments = remember(selected) {
        selected.departments.map { CampusDepartment.parse(it, selected.latitude, selected.longitude) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "ক্যাম্পাস ম্যাপ (${universities.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ক্যাম্পাস বা শহর খুঁজুন") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("campus_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (filteredUniversities.isEmpty()) {
                Text(
                    text = "কোনো ক্যাম্পাস পাওয়া যায়নি",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredUniversities, key = { it.id }) { uni ->
                        FilterChip(
                            selected = uni.id == selected.id,
                            onClick = { selectedId = uni.id },
                            label = { Text(uni.shortName) },
                            modifier = Modifier.testTag("campus_chip_${uni.id}")
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = selected.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selected.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (distanceKm != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "~$distanceKm km",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                MapAndShareHelper.openGoogleMaps(
                                    context,
                                    selected.latitude,
                                    selected.longitude,
                                    selected.name
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_campus_map_btn")
                        ) {
                            Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Google Map")
                        }
                        OutlinedButton(
                            onClick = {
                                MapAndShareHelper.openGoogleDirections(
                                    context,
                                    selected.latitude,
                                    selected.longitude
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("directions_campus_btn")
                        ) {
                            Icon(Icons.Outlined.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Directions")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (MapAndShareHelper.hasCoarseLocationPermission(context)) {
                                    distanceKm = MapAndShareHelper.estimateDistanceKmFromLastKnown(
                                        context,
                                        selected.latitude,
                                        selected.longitude
                                    )
                                } else {
                                    locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("track_distance_btn")
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Distance")
                        }
                        if (selected.website.isNotBlank()) {
                            OutlinedButton(
                                onClick = { MapAndShareHelper.openUrl(context, selected.website) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Website")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "ডিপার্টমেন্ট (${departments.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(departments) { dept ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dept.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = dept.building,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            MapAndShareHelper.openGoogleMaps(
                                context,
                                dept.latitude,
                                dept.longitude,
                                "${selected.shortName} - ${dept.name}"
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Locate ${dept.name} on Google Maps",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
