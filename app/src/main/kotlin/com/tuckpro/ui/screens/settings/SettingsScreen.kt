package com.tuckpro.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tuckpro.ui.components.TuckProButton
import com.tuckpro.ui.components.TuckProTextField

/**
 * Settings Screen
 * Manages application settings and configuration
 */
@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                Text(
                    text = "Business Information",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            item {
                TuckProTextField(
                    value = "My Tuckshop",
                    onValueChange = {},
                    label = "Business Name",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProTextField(
                    value = "+263 712 345 678",
                    onValueChange = {},
                    label = "Business Phone",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = "User Management",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                TuckProButton(
                    text = "Manage Employees",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Change Password",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = "Data Management",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                TuckProButton(
                    text = "Backup Data",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Restore Data",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Export Reports",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                TuckProButton(
                    text = "Logout",
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
