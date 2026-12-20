# BizConnect — Style Guide

Matches the Figma prototype (https://bizconnect.figma.site). Implemented in code as `ui.theme.BizConnectTheme` (Material 3).

| Element | Decision | Used for |
|---|---|---|
| Role themes | Service provider: #183A37 + lime #D8F14B · Service seeker: blue #3156D3 + orange #FFB85C · Company: brown #713F2C + gold #F4C96B | Each account type gets its own primary / accent colour and a role ribbon at the top of every screen; shared auth screens use the provider green |
| Soft surfaces | Provider #EEF5D8 · Seeker #E9EEFF · Company #FFF2E8 · background #FAFAFA | Role ribbon, cards, chips and icon backgrounds |
| Status colors | Success green #16A34A · Error red #DC2626 · Warning amber #D97706 · Info blue #2563EB | Status labels (Accepted, Rejected, Under review, Interview), validation and alerts |
| Typography | Tajawal (Arabic + Latin). Title 24sp bold, Heading 18sp, Body 14sp, Label 12sp | Headings, body text, button labels; supports RTL Arabic and English (AR/EN switch) |
| Spacing and shape | 8dp grid; screen padding 16dp; corner radius 16dp (fields, buttons), 24dp (cards); background #FAFAFA | Card layouts, input fields, buttons and screen margins |
| Components | Material 3: Button, OutlinedTextField, Card, FilterChip, NavigationBar, TopAppBar, Badge | Form inputs, lists of providers/opportunities, navigation |

## Color tokens (planned `ui/theme/Color.kt`)
```kotlin
val BizGreen     = Color(0xFF183A37) // primary
val BizTeal      = Color(0xFF316E68) // secondary
val BizLime      = Color(0xFFD8F14B) // accent
val BizLimeSoft  = Color(0xFFEEF5D8) // accent container
val BizMint      = Color(0xFFE8F0ED) // surface variant
val BizBg        = Color(0xFFFAFAFA) // background
val Success      = Color(0xFF16A34A)
val Error        = Color(0xFFDC2626)
val Warning      = Color(0xFFD97706)
val Info         = Color(0xFF2563EB)
```

## Language & direction
Arabic (RTL) is the default; an AR/EN switch is available on every screen. Layouts use `start`/`end` padding so they mirror correctly.

## UI states
| State | Designed? | Screen(s) |
|---|---|---|
| Loading | Yes | Splash (progress indicator while the app starts). |
| Empty list / no data | Yes | Not designed yet for Applications, My Orders and Service Providers → logged as Milestone 3 issue “Design empty states”. |
| Error / no network | Yes | Not designed yet for Login, Explore Opportunities and Service Providers → logged as Milestone 3 issue “Error and no-network states”. |
| Selected / active element | Yes | Account Type Selection, category chips (Explore Opportunities, Service Providers), Filters chips, saved bookmark, active bottom-navigation tab. |
| Destructive action confirmation | Yes | Needed for withdrawing an application and cancelling an order → logged as Milestone 3 issue “Confirmation dialogs”. |
