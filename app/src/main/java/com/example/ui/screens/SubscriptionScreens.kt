package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DownloadRecord
import com.example.data.PaymentRecord
import com.example.data.PlanTier
import com.example.data.PlatformConfig
import com.example.data.SubscriptionRules
import com.example.data.UserEntitlement
import com.example.ui.PosterArtwork
import com.example.ui.SubScreenTopBar
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.GoldLight
import com.example.ui.theme.MutedText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SoftWhite
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SubscriptionPlansScreen(
    config: PlatformConfig,
    entitlement: UserEntitlement,
    isBusy: Boolean,
    onBack: () -> Unit,
    onToggleAutoPay: (Boolean) -> Unit,
    onStartPremiumOrder: (Boolean) -> Unit,
    onCancelSubscription: () -> Unit,
    onOpenDownloadPass: () -> Unit,
    onOpenPaymentHistory: () -> Unit
) {
    BackHandler(onBack = onBack)

    var autoPayConsent by remember(entitlement.autoPayAuthorized) {
        mutableStateOf(entitlement.autoPayAuthorized)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubScreenTopBar(title = "Subscription Plans", onBack = onBack) }

        // Current Membership Summary
        item {
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, if (entitlement.hasPremiumAccess) EmeraldGlow else ChampagneGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CURRENT PLAN", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        Text(
                            text = when (entitlement.tier) {
                                PlanTier.PREMIUM_ACTIVE -> "AV OTT Premium (Active)"
                                PlanTier.PREMIUM_TRIAL -> "AV OTT Premium (7-Day Trial)"
                                PlanTier.CANCELLED -> "Cancelled (Reverts to Free)"
                                PlanTier.FREE -> "Free Membership"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldLight
                        )
                        Text(
                            text = "Download Pass: ${if (entitlement.downloadPassActive) "Active (30 days)" else "Not active (₹${config.downloadPassPriceInr} separate)"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (entitlement.downloadPassActive) EmeraldGlow else MutedText
                        )
                    }
                }
            }
        }

        // Premium Membership Card (exact backend rules)
        item {
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.5.dp, ChampagneGold),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(DeepEmerald.copy(alpha = 0.5f), DarkSurface)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PREMIUM MEMBERSHIP", style = MaterialTheme.typography.titleMedium, color = GoldLight, fontWeight = FontWeight.Bold)
                        Surface(
                            color = ChampagneGold,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "₹${config.premiumPriceInr}",
                                style = MaterialTheme.typography.titleSmall,
                                color = ObsidianBlack,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${config.initialOfferDays}-Day Initial Offer",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoftWhite
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    PlanBullet("First ${config.trialDays} days completely free")
                    PlanBullet("First charge of ₹${config.premiumPriceInr} on Day ${config.firstChargeDay}")
                    PlanBullet("That ₹${config.premiumPriceInr} covers the remaining ${config.firstChargeCoverageDays} days")
                    PlanBullet("After initial ${config.initialOfferDays} days: ₹${config.premiumPriceInr} per ${config.renewalCycleDays} days")
                    PlanBullet("100% Ad-free cinema, series & music lounge")
                    PlanBullet("AutoPay enabled ONLY with explicit authorization")
                    PlanBullet("Download Pass is separate (₹${config.downloadPassPriceInr} / ${config.downloadPassDurationDays} days)")

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = DarkBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Explicit AutoPay Authorization Checkbox
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = autoPayConsent,
                            onCheckedChange = {
                                autoPayConsent = it
                                onToggleAutoPay(it)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = EmeraldGlow,
                                uncheckedColor = MutedText,
                                checkmarkColor = ObsidianBlack
                            ),
                            modifier = Modifier.testTag("autopay_consent_checkbox")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "I explicitly authorize AutoPay: ₹${config.premiumPriceInr} on Day ${config.firstChargeDay}, then ₹${config.premiumPriceInr}/${config.renewalCycleDays} days. Cancel anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftWhite
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Transparent Gateway Notice
                    Surface(
                        color = AmberWarning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Live UPI/card capture requires a production Razorpay/Stripe Cloud Function webhook. Submitting creates a verified PENDING_GATEWAY order in Firestore without simulating a charge.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftWhite.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { onStartPremiumOrder(autoPayConsent) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_premium_order_button")
                    ) {
                        Text(
                            text = if (autoPayConsent) "Create ₹${config.premiumPriceInr} Trial Order (AutoPay)" else "Create ₹${config.premiumPriceInr} Manual Order",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (entitlement.hasPremiumAccess) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onCancelSubscription,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("cancel_subscription_button")
                        ) {
                            Text("Cancel Membership & Revoke AutoPay")
                        }
                    }
                }
            }
        }

        // Free Membership Card
        item {
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.dp, DarkBorder),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("FREE MEMBERSHIP", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Text("₹0", style = MaterialTheme.typography.titleMedium, color = EmeraldGlow, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    PlanBullet("Access to authorized free movies, series & music")
                    PlanBullet("Supported by advertisements")
                }
            }
        }

        // Separate Download Pass link + Payment History link
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenDownloadPass,
                    border = BorderStroke(1.dp, EmeraldGlow),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGlow),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pass ₹${config.downloadPassPriceInr}")
                }
                OutlinedButton(
                    onClick = onOpenPaymentHistory,
                    border = BorderStroke(1.dp, DarkBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("History")
                }
            }
        }
    }
}

@Composable
fun DownloadPassScreen(
    config: PlatformConfig,
    entitlement: UserEntitlement,
    isBusy: Boolean,
    onBack: () -> Unit,
    onPurchasePassOrder: () -> Unit,
    onOpenDownloads: () -> Unit
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SubScreenTopBar(title = "Download Pass", onBack = onBack) }
        item {
            Surface(
                color = DarkSurface,
                border = BorderStroke(1.5.dp, if (entitlement.downloadPassActive) EmeraldGlow else ChampagneGold),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (entitlement.downloadPassActive) Icons.Default.CheckCircle else Icons.Default.Download,
                            contentDescription = null,
                            tint = if (entitlement.downloadPassActive) EmeraldGlow else ChampagneGold,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("₹${config.downloadPassPriceInr} ONE-TIME", style = MaterialTheme.typography.labelMedium, color = EmeraldGlow)
                            Text("30-Day Download Pass", style = MaterialTheme.typography.headlineMedium, color = SoftWhite)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    PlanBullet("Valid for ${config.downloadPassDurationDays} days from activation")
                    PlanBullet("One-time ₹${config.downloadPassPriceInr} purchase (no AutoPay)")
                    PlanBullet("Enables eligible offline downloads in Download Manager")
                    PlanBullet("NOT bundled with ₹${config.premiumPriceInr} Premium Membership")
                    PlanBullet("Enforced directly inside Firestore Security Rules")

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (entitlement.downloadPassActive) {
                            "Status: ACTIVE — You can queue eligible downloads right now."
                        } else {
                            "Status: INACTIVE — Purchase creates a PENDING_GATEWAY order until live gateway webhook activation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (entitlement.downloadPassActive) EmeraldGlow else GoldLight
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = if (entitlement.downloadPassActive) onOpenDownloads else onPurchasePassOrder,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("download_pass_action_button")
                    ) {
                        Text(
                            text = if (entitlement.downloadPassActive) "Open Download Manager" else "Create ₹${config.downloadPassPriceInr} Download Pass Order",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentHistoryScreen(
    payments: List<PaymentRecord>,
    onBack: () -> Unit,
    onCancelPending: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        SubScreenTopBar(title = "Payment History", onBack = onBack)
        if (payments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MutedText, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No orders or payments yet.", color = MutedText)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(payments, key = { it.id }) { pay ->
                    Surface(
                        color = DarkSurface,
                        border = BorderStroke(1.dp, DarkBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pay.orderType.replace("_", " "),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SoftWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "₹${pay.amountInr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Status: ${pay.status} • AutoPay: ${if (pay.autoPayAuthorized) "Authorized" else "Off"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = when (pay.status) {
                                    "PAID" -> EmeraldGlow
                                    "PENDING_GATEWAY" -> AmberWarning
                                    else -> MutedText
                                }
                            )
                            val tsText = pay.createdAt?.toDate()?.let { formatter.format(it) } ?: "Just now"
                            Text(tsText, style = MaterialTheme.typography.labelSmall, color = MutedText)
                            if (pay.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(pay.notes, style = MaterialTheme.typography.bodySmall, color = MutedText)
                            }
                            if (pay.status == "PENDING_GATEWAY") {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { onCancelPending(pay.id) },
                                    border = BorderStroke(1.dp, DarkBorder),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Cancel Pending Order", color = SoftWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadManagerScreen(
    downloads: List<DownloadRecord>,
    hasDownloadPass: Boolean,
    onBack: () -> Unit,
    onOpenPassScreen: () -> Unit,
    onRemoveDownload: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        SubScreenTopBar(title = "Download Manager", onBack = onBack)
        if (!hasDownloadPass) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = DarkSurface,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Download Pass Required", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Offline downloads require the separate ₹${SubscriptionRules.DOWNLOAD_PASS_PRICE_INR} Download Pass (valid 30 days).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onOpenPassScreen,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("View ₹5 Download Pass", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (downloads.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No queued downloads yet. Open any movie or series to queue.", color = MutedText)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(downloads, key = { it.catalogItemId }) { record ->
                    Surface(
                        color = DarkSurface,
                        border = BorderStroke(1.dp, DarkBorder),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PosterArtwork(
                                posterKey = record.posterKey,
                                contentDescription = record.title,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(record.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                Text(
                                    text = "${record.quality} • ${record.status}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldGlow
                                )
                            }
                            IconButton(onClick = { onRemoveDownload(record.catalogItemId) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove download", tint = MutedText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanBullet(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = EmeraldGlow,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = SoftWhite.copy(alpha = 0.9f))
    }
}
