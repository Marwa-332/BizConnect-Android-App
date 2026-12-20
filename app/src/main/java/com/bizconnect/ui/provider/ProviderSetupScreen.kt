
// Screen 07 — Service Provider Profile Setup · Owner: Rania Alotaibi
package com.bizconnect.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.R
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.repository.ProviderProfileRepository
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTextField
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.IconAvatar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizMuted
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ProviderSetupViewModel(
    private val repository: ProviderProfileRepository
) : ViewModel() {

    var saving by mutableStateOf(false)
        private set

    var saved by mutableStateOf(false)
        private set

    var error by mutableStateOf(false)
        private set

    fun saveProfile(title: String, city: String, bio: String) {
        if (saving || saved || title.isBlank()) return

        saving = true
        error = false

        viewModelScope.launch {
            try {
                repository.updateMyProfile(
                    title = title.trim(),
                    city = city,
                    bio = bio.trim()
                )
                saved = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = true
            } finally {
                saving = false
            }
        }
    }

    fun onNavigated() {
        saved = false
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ProviderSetupViewModel(
                    bizConnectContainer().providerProfileRepository
                )
            }
        }
    }
}

@Composable
fun ProviderSetupScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val vm: ProviderSetupViewModel =
        viewModel(factory = ProviderSetupViewModel.Factory)

    var title by rememberSaveable { mutableStateOf("") }
    var cityIndex by rememberSaveable { mutableIntStateOf(0) }
    var bio by rememberSaveable { mutableStateOf("") }
    var cityExpanded by remember { mutableStateOf(false) }
    var titleError by rememberSaveable { mutableStateOf(false) }

    val cities = listOf(
        "الدمام",
        "الخبر",
        "الظهران",
        "الرياض",
        "جدة",
        "مكة المكرمة"
    )

    val cityLabels = listOf(
        stringResource(R.string.provider_setup_dammam),
        stringResource(R.string.provider_setup_khobar),
        stringResource(R.string.provider_setup_dhahran),
        stringResource(R.string.provider_setup_riyadh),
        stringResource(R.string.provider_setup_jeddah),
        stringResource(R.string.provider_setup_makkah)
    )

    val activeStepColor = Color(0xFF14362B)
    val inactiveStepColor = Color(0xFFE5EAE7)
    val badgeLimeColor = Color(0xFFD9F275)

    LaunchedEffect(vm.saved) {
        if (vm.saved) {
            vm.onNavigated()
            onContinue()
        }
    }

    Column {
        BizTopBar(
            title = stringResource(
                R.string.provider_setup_set_up_profile
            ),
            onBack = onBack
        )

        ScreenColumn {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(inactiveStepColor)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(activeStepColor)
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(
                    R.string.provider_setup_tell_us_about_yourself
                ),
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(
                    R.string.provider_setup_information_helps_us_suggest
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = BizMuted
            )

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box {
                    IconAvatar(
                        Icons.Outlined.Person,
                        size = 96.dp
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = (-6).dp, y = 6.dp)
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeLimeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF1A1F1D)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            BizTextField(
                label = stringResource(
                    R.string.provider_setup_job_title
                ),
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                placeholder = stringResource(
                    R.string.provider_setup_e_g_graphic_designer
                )
            )

            if (titleError) {
                Text(
                    text = stringResource(
                        R.string.provider_setup_title_required
                    ),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.provider_setup_city),
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(Modifier.height(6.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                BizCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { cityExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 14.dp,
                                vertical = 14.dp
                            ),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.UnfoldMore,
                            contentDescription = stringResource(
                                R.string.provider_setup_city
                            ),
                            tint = BizMuted,
                            modifier = Modifier.size(18.dp)
                        )

                        Text(
                            text = cityLabels[cityIndex],
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                DropdownMenu(
                    expanded = cityExpanded,
                    onDismissRequest = { cityExpanded = false }
                ) {
                    cityLabels.forEachIndexed { index, label ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                cityIndex = index
                                cityExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            BizTextField(
                label = stringResource(
                    R.string.provider_setup_short_bio
                ),
                value = bio,
                onValueChange = { bio = it },
                placeholder = stringResource(
                    R.string.provider_setup_write_about_experience_what
                ),
                minLines = 4
            )

            Spacer(Modifier.height(24.dp))

            if (vm.error) {
                Text(
                    text = stringResource(
                        R.string.provider_setup_save_error
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (vm.saving) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                PrimaryButton(
                    text = stringResource(
                        R.string.provider_setup_continue
                    ),
                    onClick = {
                        if (title.isBlank()) {
                            titleError = true
                        } else {
                            vm.saveProfile(
                                title = title,
                                city = cities[cityIndex],
                                bio = bio
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )
            }
        }
    }
}
