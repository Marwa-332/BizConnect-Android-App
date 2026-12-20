
// Screen 08 — Skills & Interests · Owner: Rania Alotaibi
package com.bizconnect.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.R
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Skill
import com.bizconnect.domain.repository.ProviderProfileRepository
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SelectChip
import com.bizconnect.ui.theme.BizMuted
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SkillsViewModel(
    private val repository: ProviderProfileRepository
) : ViewModel() {

    var skills by mutableStateOf<List<Skill>>(emptyList())
        private set

    var selected by mutableStateOf<Set<String>>(emptySet())
        private set

    var loading by mutableStateOf(true)
        private set

    var saving by mutableStateOf(false)
        private set

    var saved by mutableStateOf(false)
        private set

    var error by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            try {
                selected = repository.observeMySkills()
                    .first()
                    .map { it.name }
                    .toSet()

                repository.observeAllSkills().collect {
                    skills = it
                    loading = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = true
                loading = false
            }
        }
    }

    fun toggleSkill(name: String) {
        if (saving) return

        selected = if (name in selected) {
            selected - name
        } else {
            selected + name
        }
    }

    fun saveSkills() {
        if (selected.size < 3 || saving || saved) return

        saving = true
        error = false

        viewModelScope.launch {
            try {
                repository.setMySkills(selected.toList())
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
                SkillsViewModel(
                    bizConnectContainer().providerProfileRepository
                )
            }
        }
    }
}

@Composable
private fun skillLabel(name: String): String {
    return when (name) {
        "تصميم جرافيكي",
        "التصميم الجرافيكي" ->
            stringResource(R.string.skills_graphic_design)

        "UI/UX",
        "تصميم UI/UX" ->
            stringResource(R.string.skills_ui_ux_design)

        "تطوير الويب" ->
            stringResource(R.string.skills_web_development)

        "تطوير التطبيقات" ->
            stringResource(R.string.skills_app_development)

        "إدارة المشاريع" ->
            stringResource(R.string.skills_project_management)

        "التسويق الرقمي" ->
            stringResource(R.string.skills_digital_marketing)

        "كتابة المحتوى" ->
            stringResource(R.string.skills_content_writing)

        "تحليل البيانات" ->
            stringResource(R.string.skills_data_analysis)

        "الهوية البصرية" ->
            stringResource(R.string.skills_visual_identity)

        "المونتاج والتصوير" ->
            stringResource(R.string.skills_video_photography)

        else -> name
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val vm: SkillsViewModel =
        viewModel(factory = SkillsViewModel.Factory)

    LaunchedEffect(vm.saved) {
        if (vm.saved) {
            vm.onNavigated()
            onContinue()
        }
    }

    Column {
        BizTopBar(
            title = stringResource(
                R.string.skills_skills_interests
            ),
            onBack = onBack
        )

        ScreenColumn {
            LinearProgressIndicator(
                progress = { 1f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = stringResource(
                    R.string.skills_which_skills_do_master
                ),
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(
                    R.string.skills_choose_3_or_more
                ),
                color = BizMuted,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(14.dp))

            if (vm.loading) {
                CircularProgressIndicator()
            } else {
                FlowRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    vm.skills.forEach { skill ->
                        val isOn = skill.name in vm.selected
                        val label = skillLabel(skill.name)

                        SelectChip(
                            text = if (isOn) "✓ $label" else label,
                            selected = isOn
                        ) {
                            vm.toggleSkill(skill.name)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = stringResource(
                    R.string.skills_can_change_skills_interests
                ),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp)
            )

            Spacer(Modifier.height(20.dp))

            if (vm.error) {
                Text(
                    text = stringResource(
                        R.string.skills_operation_error
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (vm.saving) {
                CircularProgressIndicator()
            } else {
                PrimaryButton(
                    text = stringResource(
                        R.string.skills_explore_opportunities
                    ),
                    onClick = { vm.saveSkills() },
                    enabled = !vm.loading &&
                            vm.selected.size >= 3
                )
            }
        }
    }
}
