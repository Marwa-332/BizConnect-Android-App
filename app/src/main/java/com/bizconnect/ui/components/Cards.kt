// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bizconnect.R
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.ui.theme.BizMuted

/** Maps ServiceProvider.imageKey to a drawable in res/drawable. */
@DrawableRes
fun providerImage(key: String): Int = when (key) {
    "desk" -> R.drawable.img_desk
    "product" -> R.drawable.img_product
    "brand" -> R.drawable.img_brand
    else -> R.drawable.img_design
}

/** Opportunity card (Provider Home, Explore, Saved, Organization). */
@Composable
fun OpportunityCard(
    opportunity: Opportunity,
    saved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit
) {
    BizCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.Top) {
            InitialAvatar(opportunity.organization, size = 48.dp, background = Color(0xFFF2E9DC))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(opportunity.organization, fontSize = 12.sp, color = BizMuted)
                Text(opportunity.title, style = MaterialTheme.typography.titleSmall)
            }
            IconButton(onClick = onToggleSave) {
                Icon(
                    if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(if (saved) R.string.common_unsave else R.string.common_save),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            opportunity.tags.take(2).forEach { TagChip(it) }
            MatchBadge(opportunity.matchPercent)
        }
        HorizontalDivider(color = Color(0xFFF1F5F9))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = BizMuted, modifier = Modifier.size(14.dp))
            Text(" ${opportunity.place}", fontSize = 12.sp, color = BizMuted)
            Spacer(Modifier.weight(1f))
            Text(opportunity.budget, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            Text(opportunity.postedAgo, fontSize = 12.sp, color = BizMuted)
        }
    }
}

/** Provider card with cover image (Service Providers, Saved Providers, Seeker Home). */
@Composable
fun ProviderCard(provider: ServiceProvider, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .clickable { onClick() }
    ) {
        Image(
            painter = painterResource(providerImage(provider.imageKey)),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(provider.name, style = MaterialTheme.typography.titleSmall)
            Text(provider.specialty, fontSize = 12.sp, color = BizMuted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFF5B301), modifier = Modifier.size(16.dp))
                Text(" ${provider.rating} (${provider.reviewCount})", fontSize = 12.sp, color = BizMuted)
                Spacer(Modifier.weight(1f))
                Text(stringResource(R.string.common_starts_from) + " ", fontSize = 11.sp, color = BizMuted)
                Text(stringResource(R.string.common_price_sar, provider.startingPrice), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
