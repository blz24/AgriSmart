package com.example.agrismart.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.agrismart.navigation.ROUTE_LOGIN
import com.example.agrismart.navigation.ROUTE_PROFILE
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController
) {

    var darkMode by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var searchText by remember { mutableStateOf("") }

    var showPasswordDialog by remember {
        mutableStateOf(false)
    }

    var newPassword by remember {
        mutableStateOf("")
    }

    val currentUser = FirebaseAuth.getInstance().currentUser

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text(
                        text = "Settings ⚙️",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1B5E20),
                    titleContentColor = Color.White
                )
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // =============================
            // SEARCH BAR
            // =============================

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Search settings...")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            // =============================
            // ACCOUNT SECTION
            // =============================

            SettingsSectionTitle("Account")

            SettingsCard {

                SettingsItem(
                    icon = Icons.Default.Email,
                    title = "Logged In Email",
                    subtitle = currentUser?.email ?: "No email"
                )

                Divider()

                SettingsItem(
                    onClick = {
                        navController.navigate(ROUTE_PROFILE)
                    },
                    icon = Icons.Default.Person,
                    title = "Profile",
                    subtitle = "Manage your account"
                )

                Divider()

                SettingsItem(
                    onClick = {
                        showPasswordDialog = true
                    },
                    icon = Icons.Default.Lock,
                    title = "Change Password",
                    subtitle = "Update your account password"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // =============================
            // APP SETTINGS
            // =============================

            SettingsSectionTitle("App Settings")

            SettingsCard {

                SwitchSettingItem(
                    icon = Icons.Default.DarkMode,
                    title = "Dark Mode",
                    checked = darkMode,
                    onCheckedChange = {
                        darkMode = it
                    }
                )

                Divider()

                SwitchSettingItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    checked = notificationsEnabled,
                    onCheckedChange = {
                        notificationsEnabled = it
                    }
                )

                Divider()

                SettingsItem(
                    icon = Icons.Default.Language,
                    title = "Language",
                    subtitle = "English"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // =============================
            // ABOUT SECTION
            // =============================

            SettingsSectionTitle("About")

            SettingsCard {

                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "AgriSmart",
                    subtitle = "Smart farming assistant 🌿"
                )

                Divider()

                SettingsItem(
                    icon = Icons.Default.Build,
                    title = "Version",
                    subtitle = "1.0"
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // =============================
            // LOGOUT BUTTON
            // =============================

            Button(
                onClick = {

                    FirebaseAuth.getInstance().signOut()

                    navController.navigate(ROUTE_LOGIN) {
                        popUpTo(0)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Logout",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // =============================
    // CHANGE PASSWORD DIALOG
    // =============================

    if (showPasswordDialog) {

        AlertDialog(
            onDismissRequest = {
                showPasswordDialog = false
            },

            title = {
                Text("Change Password")
            },

            text = {

                Column {

                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                        },
                        label = {
                            Text("New Password")
                        },
                        singleLine = true
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = {

                        if (newPassword.isNotEmpty()) {

                            currentUser
                                ?.updatePassword(newPassword)
                                ?.addOnCompleteListener {

                                    showPasswordDialog = false
                                    newPassword = ""
                                }
                        }
                    }
                ) {
                    Text("Update")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showPasswordDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingsSectionTitle(
    title: String
) {

    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = Color(0xFF1B5E20)
    )

    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
fun SettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            content = content
        )
    }
}

@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = onClick != null
            ) {
                onClick?.invoke()
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF1B5E20),
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = Color.Gray,
                fontSize = 13.sp
            )
        }

        if (onClick != null) {

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun SwitchSettingItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF1B5E20),
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.Bold
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}