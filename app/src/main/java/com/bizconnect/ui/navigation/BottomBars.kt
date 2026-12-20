// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.Role

data class Tab(val route: String, @StringRes val label: Int, val icon: ImageVector)

fun tabsFor(role: Role): List<Tab> = when (role) {
    Role.PROVIDER -> listOf(
        Tab(Routes.PROVIDER_HOME, R.string.tab_home, Icons.Outlined.Home),
        Tab(Routes.EXPLORE, R.string.tab_explore, Icons.Outlined.Search),
        Tab(Routes.APPLICATIONS, R.string.tab_my_requests, Icons.Outlined.WorkOutline),
        Tab(Routes.SAVED, R.string.tab_saved, Icons.Outlined.BookmarkBorder),
        Tab(Routes.PROVIDER_PROFILE, R.string.tab_account, Icons.Outlined.Person)
    )
    Role.SEEKER -> listOf(
        Tab(Routes.SEEKER_HOME, R.string.tab_home, Icons.Outlined.Home),
        Tab(Routes.PROVIDERS, R.string.tab_services, Icons.Outlined.Search),
        Tab(Routes.SEEKER_ORDERS, R.string.tab_my_requests, Icons.Outlined.WorkOutline),
        Tab(Routes.SEEKER_PROFILE, R.string.tab_account, Icons.Outlined.Person)
    )
    Role.COMPANY -> listOf(
        Tab(Routes.COMPANY_HOME, R.string.tab_home, Icons.Outlined.Home),
        Tab(Routes.COMPANY_OPPORTUNITIES, R.string.tab_opportunities, Icons.Outlined.WorkOutline),
        Tab(Routes.CANDIDATES, R.string.tab_candidates, Icons.Outlined.Groups),
        Tab(Routes.COMPANY_PROFILE, R.string.tab_company_profile, Icons.Outlined.Business)
    )
    Role.SHARED -> emptyList()
}

@Composable
fun RoleBottomBar(role: Role, currentRoute: String, onTab: (String) -> Unit) {
    NavigationBar(containerColor = Color.White) {
        tabsFor(role).forEach { tab ->
            NavigationBarItem(
                selected = tab.route == currentRoute,
                onClick = { onTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = BizMuted,
                    unselectedTextColor = BizMuted
                )
            )
        }
    }
}
