// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bizconnect.R
import com.bizconnect.data.settings.AppLanguage
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.LocalRole
import com.bizconnect.ui.theme.Role

// Shared building blocks. Use these in every screen so all screens look the same.

/** Scrollable page body with the standard 20dp padding. */
@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    spacing: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content
    )
}

/** Back button + title, as in the prototype. */
@Composable
fun BizTopBar(title: String, onBack: (() -> Unit)? = null, action: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, BizBorder, RoundedCornerShape(14.dp))
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back)) }
            Spacer(Modifier.width(12.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (action != null) action()
    }
}

/**
 * Strip at the top of every screen: the role path ("مسار مقدم الخدمة" …) and the language switch.
 * Shared screens (no role) show only the language switch.
 */
@Composable
fun RoleRibbon(showLanguageToggle: Boolean = true) {
    val role = LocalRole.current
    if (role == Role.SHARED) {
        if (!showLanguageToggle) return
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.End
        ) { LanguageToggle() }
        return
    }
    val (label, step, icon) = when (role) {
        Role.SEEKER -> Triple(R.string.ribbon_seeker, R.string.ribbon_seeker_step, Icons.Outlined.Person)
        Role.COMPANY -> Triple(R.string.ribbon_company, R.string.ribbon_company_step, Icons.Outlined.Work)
        else -> Triple(R.string.ribbon_provider, R.string.ribbon_provider_step, Icons.Outlined.TrackChanges)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 20.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(label), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.weight(1f))
        Text(stringResource(step), fontSize = 10.sp, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        if (showLanguageToggle) {
            Spacer(Modifier.width(10.dp))
            LanguageToggle(compact = true)
        }
    }
}

/**
 * Switches the whole app between Arabic and English (saved, works on every screen).
 * Shows the language you switch TO: "EN" while Arabic is on, "عربي" while English is on.
 */
@Composable
fun LanguageToggle(modifier: Modifier = Modifier, compact: Boolean = false) {
    val shape = RoundedCornerShape(10.dp)
    Text(
        text = if (AppLanguage.isArabic) "EN" else "عربي",
        fontSize = if (compact) 11.sp else 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .clip(shape)
            .background(Color.White, shape)
            .border(1.dp, BizBorder, shape)
            .clickable(onClickLabel = stringResource(R.string.common_change_language)) { AppLanguage.toggle() }
            .padding(horizontal = if (compact) 8.dp else 12.dp, vertical = if (compact) 2.dp else 6.dp)
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp)
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary) }
}

@Composable
fun BizTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    minLines: Int = 1,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label.isNotEmpty()) Text(label, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = BizMuted) },
            singleLine = minLines == 1,
            minLines = minLines,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (isPassword) KeyboardType.Password else keyboardType),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = BizBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SectionTitle(text: String, actionText: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (actionText != null) {
            Text(actionText, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, modifier = Modifier.clickable { onAction() })
        }
    }
}

/** Selectable chip (skills, categories, filters). */
@Composable
fun SelectChip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text, modifier = Modifier.padding(vertical = 6.dp)) },
        shape = RoundedCornerShape(14.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = Color.White,
            containerColor = Color.White
        )
    )
}

/** Small grey tag, e.g. "Illustrator". */
@Composable
fun TagChip(text: String) {
    Text(
        text,
        fontSize = 11.sp,
        color = BizMuted,
        modifier = Modifier
            .background(Color(0xFFF1F5F9), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

/** "توافق 94%" badge. */
@Composable
fun MatchBadge(percent: Int) {
    Text(
        stringResource(R.string.common_match_percent, percent),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
fun StatusBadge(text: String, color: Color) {
    Text(
        text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** Rounded square with a letter (company logos) or an icon. */
@Composable
fun InitialAvatar(text: String, size: Dp = 52.dp, background: Color = MaterialTheme.colorScheme.primaryContainer) {
    Box(
        modifier = Modifier
            .size(size)
            .background(background, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) { Text(text.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp) }
}

@Composable
fun IconAvatar(icon: ImageVector, size: Dp = 52.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
}

/** White rounded card container. */
@Composable
fun BizCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val base = modifier
        .fillMaxWidth()
        .background(Color.White, RoundedCornerShape(22.dp))
        .border(1.dp, Color(0xFFF0F2F4), RoundedCornerShape(22.dp))
    Column(
        modifier = (if (onClick != null) base.clickable { onClick() } else base).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

/** Profile menu row: icon + title + chevron. */
@Composable
fun MenuRow(icon: ImageVector, title: String, onClick: () -> Unit, tint: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconAvatar(icon, size = 42.dp)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = tint, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BizMuted)
    }
}

/** Number + label box used in profile stats. */
@Composable
fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Text(label, fontSize = 11.sp, color = BizMuted)
    }
}

/** Big round success / info icon used on confirmation screens. */
@Composable
fun BigIconCircle(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(110.dp)
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp)) }
}
