// Screen 31 — Individual Profile · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.cityLabel
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError

@Composable
fun SeekerProfileRoute(
    onOrders: () -> Unit,
    onSavedProviders: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SeekerProfileViewModel = viewModel(
        factory = SeekerProfileViewModel.Factory
    )
) {
    val user by viewModel.uiState.collectAsStateWithLifecycle()

    SeekerProfileScreen(
        name = user?.fullName.orEmpty(),
        city = user?.city.orEmpty(),
        profileLoaded = user != null,
        onUpdateProfile = viewModel::updateProfile,
        onOrders = onOrders,
        onSavedProviders = onSavedProviders,
        onChangePassword = onChangePassword,
        onLogout = onLogout
    )
}

// Keeps the existing navigation compatible.
@Composable
fun SeekerProfileScreen(
    onOrders: () -> Unit,
    onSavedProviders: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    SeekerProfileRoute(
        onOrders = onOrders,
        onSavedProviders = onSavedProviders,
        onChangePassword = onChangePassword,
        onLogout = onLogout
    )
}

@Composable
fun SeekerProfileScreen(
    name: String,
    city: String,
    profileLoaded: Boolean,
    onUpdateProfile: (String, String) -> Unit,
    onOrders: () -> Unit,
    onSavedProviders: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary

    var editing by rememberSaveable {
        mutableStateOf(false)
    }

    var information by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .background(primary)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(
                                R.string.seeker_profile_service_seeker_account
                            ),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            name,
                            color = Color.White,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    TextButton(
                        onClick = { editing = true },
                        enabled = profileLoaded
                    ) {
                        Text(
                            stringResource(
                                R.string.seeker_profile_edit
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .background(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    RoundedCornerShape(24.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Person,
                                contentDescription = stringResource(
                                    R.string.seeker_profile_personal_account
                                ),
                                tint = primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(
                            stringResource(
                                R.string.seeker_profile_individual_account
                            ),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            cityLabel(city),
                            color = BizMuted,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 4.dp
            )
        ) {

            ProfileMenuItem(
                Icons.Outlined.WorkOutline,
                stringResource(
                    R.string.seeker_profile_my_applications
                ),
                onOrders
            )

            ProfileMenuItem(
                Icons.Outlined.FavoriteBorder,
                stringResource(
                    R.string.seeker_profile_saved_service_providers
                ),
                onSavedProviders
            )

            ProfileMenuItem(
                Icons.Outlined.CreditCard,
                stringResource(
                    R.string.seeker_profile_payment_methods
                ),
                { information = "payment" }
            )

            ProfileMenuItem(
                Icons.Outlined.LocationOn,
                stringResource(
                    R.string.seeker_profile_addresses
                ),
                { information = "addresses" }
            )

            ProfileMenuItem(
                Icons.Outlined.Lock,
                stringResource(
                    R.string.seeker_profile_change_password
                ),
                onChangePassword
            )

            ProfileMenuItem(
                Icons.AutoMirrored.Outlined.Logout,
                stringResource(
                    R.string.seeker_profile_log_out
                ),
                onLogout,
                tint = StatusError
            )
        }
    }

    if (editing && profileLoaded) {

        var newName by rememberSaveable {
            mutableStateOf(name)
        }

        var newCity by rememberSaveable {
            mutableStateOf(city)
        }

        AlertDialog(
            onDismissRequest = { editing = false },

            title = {
                Text(
                    stringResource(
                        R.string.seeker_profile_edit_profile
                    )
                )
            },

            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = {
                            Text(
                                stringResource(
                                    R.string.seeker_profile_name
                                )
                            )
                        },
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newCity,
                        onValueChange = { newCity = it },
                        label = {
                            Text(
                                stringResource(
                                    R.string.seeker_profile_city
                                )
                            )
                        },
                        singleLine = true
                    )
                }
            },

            confirmButton = {
                TextButton(
                    enabled = newName.isNotBlank() &&
                            newCity.isNotBlank(),

                    onClick = {
                        onUpdateProfile(
                            newName.trim(),
                            newCity.trim()
                        )
                        editing = false
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.seeker_profile_save
                        )
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = { editing = false }
                ) {
                    Text(
                        stringResource(
                            R.string.seeker_profile_cancel
                        )
                    )
                }
            }
        )
    }

    information?.let { type ->

        AlertDialog(
            onDismissRequest = {
                information = null
            },

            title = {
                Text(
                    stringResource(
                        if (type == "addresses")
                            R.string.seeker_profile_addresses
                        else
                            R.string.seeker_profile_payment_methods
                    )
                )
            },

            text = {
                Text(
                    if (type == "addresses")
                        cityLabel(city)
                    else
                        stringResource(
                            R.string.seeker_profile_no_saved_payment_methods
                        )
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        information = null
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.seeker_profile_close
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    Color(0xFFF0F3F8),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Text(
            title,
            modifier = Modifier.weight(1f),
            fontSize = 16.sp,
            color = if (tint == StatusError) tint
            else MaterialTheme.colorScheme.onSurface
        )

        Icon(
            Icons.Outlined.ChevronLeft,
            contentDescription = null,
            tint = Color(0xFFCBD5E1),
            modifier = Modifier.size(20.dp)
        )
    }

    HorizontalDivider(
        color = Color(0xFFEDF0F4)
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SeekerProfilePreview() {
    BizConnectTheme(role = Role.SEEKER) {
        SeekerProfileScreen(
            name = stringResource(
                R.string.seeker_profile_mohammed_alotaibi
            ),
            city = stringResource(
                R.string.seeker_profile_dammam_saudi_arabia
            ),
            profileLoaded = true,
            onUpdateProfile = { _, _ -> },
            onOrders = {},
            onSavedProviders = {},
            onChangePassword = {},
            onLogout = {}
        )
    }
}