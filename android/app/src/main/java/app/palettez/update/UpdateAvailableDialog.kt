package app.palettez.update

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.palettez.ui.components.IconCircleButton
import app.palettez.ui.components.ModeSwitch
import app.palettez.ui.components.PrimaryButton
import app.palettez.ui.theme.CardRadius
import app.palettez.ui.theme.PalettezTheme

@Composable
fun UpdateAvailableDialog(
    remote: RemoteReleaseInfo,
    currentVersionCode: Int = 0,
    onDownloadUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = PalettezTheme.colors
    val typography = PalettezTheme.typography

    val stable = remote.stable
    val beta = remote.beta
    val hasDualChannels = stable != null && beta != null

    // 0 = Beta, 1 = Stable when dual channels exist
    var selectedTrackIndex by remember(remote) { mutableIntStateOf(0) }
    val activeNotes = when {
        stable != null && beta != null && selectedTrackIndex == 1 -> stable.releaseNotes
        stable != null && beta != null && selectedTrackIndex == 0 -> beta.releaseNotes
        else -> remote.releaseNotes
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.ground)
                .statusBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.lime)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SystemUpdate,
                                contentDescription = null,
                                tint = Color(0xFF151515),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (hasDualChannels) "RELEASE OPTIONS · v${remote.versionName}" else "UPDATE AVAILABLE · v${remote.versionName}",
                                style = typography.caption.copy(
                                    color = Color(0xFF151515),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.5.sp,
                                ),
                            )
                        }
                    }

                    IconCircleButton(
                        icon = Icons.Filled.Close,
                        contentDescription = "Dismiss update prompt",
                        onClick = onDismiss,
                    )
                }

                // Headline
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val isAlreadyNewest = currentVersionCode >= remote.versionCode
                    Text(
                        text = if (isAlreadyNewest) "CHOOSE YOUR BUILD" else "NEW BUILD READY",
                        style = typography.display.copy(fontSize = 42.sp, lineHeight = 44.sp),
                        color = colors.ink,
                    )
                    Text(
                        text = if (stable != null && beta != null) {
                            "Download the most stable release (v${stable.versionName}) or continue with the 2.0 Beta (v${beta.versionName})."
                        } else {
                            "Palettez ${remote.versionName} (Build ${remote.versionCode}) is live on the official homepage."
                        },
                        style = typography.body.copy(color = colors.ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                    )
                    Text(
                        text = "Signed APK downloads directly from chasetech56.github.io/Palettez.",
                        style = typography.caption.copy(color = colors.inkSecondary, fontSize = 13.sp),
                    )
                }

                // Track Switcher when both Stable & Beta are provided
                if (stable != null && beta != null) {
                    ModeSwitch(
                        options = listOf(
                            "Beta (v${beta.versionName})",
                            "Stable (v${stable.versionName})",
                        ),
                        selectedIndex = selectedTrackIndex,
                        onSelect = { selectedTrackIndex = it },
                    )
                }

                // Release notes card for active track
                if (activeNotes.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(CardRadius))
                            .background(colors.surface)
                            .border(1.dp, colors.line.copy(alpha = 0.5f), RoundedCornerShape(CardRadius))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (stable != null && beta != null && selectedTrackIndex == 1) {
                                "WHAT'S IN MOST STABLE (v${stable.versionName})"
                            } else if (stable != null && beta != null) {
                                "WHAT'S IN 2.0 BETA (v${beta.versionName})"
                            } else {
                                "WHAT'S IN THIS UPDATE"
                            },
                            style = typography.section.copy(fontSize = 17.sp),
                            color = colors.ink,
                        )
                        activeNotes.forEach { note ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(colors.lime),
                                )
                                Text(
                                    text = note,
                                    style = typography.body.copy(fontSize = 14.sp, lineHeight = 20.sp),
                                    color = colors.ink,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                if (stable != null && beta != null) {
                    val onLatestBeta = currentVersionCode >= beta.versionCode

                    // Option 1: Beta action (Continue if already installed, else Download Beta)
                    PrimaryButton(
                        label = if (onLatestBeta) {
                            "CONTINUE WITH BETA (v${beta.versionName})"
                        } else {
                            "DOWNLOAD 2.0 BETA (v${beta.versionName}) →"
                        },
                        onClick = {
                            if (onLatestBeta) onDismiss() else onDownloadUrl(beta.downloadUrl)
                        },
                    )

                    // Option 2: Download Most Stable build directly
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(colors.surface)
                            .border(1.5.dp, colors.ink, RoundedCornerShape(26.dp))
                            .clickable { onDownloadUrl(stable.downloadUrl) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = colors.ink,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (currentVersionCode == stable.versionCode) {
                                    "REINSTALL MOST STABLE (v${stable.versionName})"
                                } else {
                                    "DOWNLOAD MOST STABLE (v${stable.versionName})"
                                },
                                style = typography.label.copy(
                                    color = colors.ink,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                ),
                            )
                        }
                    }

                    // Link to view full download page
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onDownloadUrl(remote.homepageUrl) }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = "Open download page in browser",
                            style = typography.body.copy(
                                color = colors.inkSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            ),
                        )
                    }
                } else {
                    // Legacy single-track fallback
                    PrimaryButton(
                        label = "DOWNLOAD ON HOMEPAGE →",
                        onClick = { onDownloadUrl(remote.homepageUrl) },
                    )
                }

                Text(
                    text = "Remind me later",
                    style = typography.body.copy(
                        color = colors.inkSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onDismiss() }
                        .padding(vertical = 10.dp),
                )

                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
