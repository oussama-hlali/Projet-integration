package com.smartcampus.mobile.feature.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.core.ui.components.GlassCard
import com.smartcampus.mobile.core.ui.components.WebBackground
import com.smartcampus.mobile.core.ui.components.WebButton as Button
import com.smartcampus.mobile.core.ui.components.WebOutlinedTextField as OutlinedTextField
import com.smartcampus.mobile.core.ui.theme.WebAccent

@Composable
fun LoginScreen(viewModel: AuthViewModel, onSignUp: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        WebBackground {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // ---- En-tête Smart Campus (logo + titre, comme le web) ----
                SmartCampusHeader()

                // ---- Carte de connexion ----
                GlassCard(modifier = Modifier.fillMaxWidth(0.92f)) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Sign in",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Text(
                            text = "Use your campus account to access the platform.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        OutlinedTextField(
                            value = state.email,
                            onValueChange = viewModel::onEmailChange,
                            label = { Text("Email") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = state.password,
                            onValueChange = viewModel::onPasswordChange,
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (state.error != null) {
                            Text(
                                text = state.error ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        Button(
                            onClick = viewModel::login,
                            enabled = !state.loading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(if (state.loading) "Signing in…" else "Sign in")
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(SolidColor(MaterialTheme.colorScheme.onPrimary)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(10.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        // ---- Lien d'inscription ----
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "New to Smart Campus? ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(
                                onClick = onSignUp,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            ) {
                                Text(
                                    text = "Create an account",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                                    ),
                                )
                            }
                        }

                        // ---- Comptes démo ----
                        TextButton(
                            onClick = {
                                viewModel.onEmailChange("ahmed.wardi@campus.tn")
                                viewModel.onPasswordChange("student123")
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Demo accounts",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                                    ),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "SMART CAMPUS 2026",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** En-tête Smart Campus : icône bâtiment + titre, aligné sur la charte web. */
@Composable
private fun SmartCampusHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Icône bâtiment + "Smart Campus"
            Row(verticalAlignment = Alignment.CenterVertically) {
                CampusLogo()
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Smart Campus",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            // Bascule clair/sombre (lune)
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Default.DarkMode,
                    contentDescription = "Theme",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Grand titre "SMART CAMPUS" + baseline, comme le hero web.
        Text(
            text = "SMART CAMPUS",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                letterSpacing = 2.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Text(
            text = "DIGITAL CAMPUS ECOSYSTEM",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 3.sp,
            ),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

/** Icône bâtiment avec colonnes et signal Wi‑Fi, calquée sur le logo web. */
@Composable
private fun CampusLogo() {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val fill = if (dark) WebAccent else Color(0xFF0C6F6B)

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(fill),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            // Signal Wi‑Fi (arcs)
            val center = size.center
            val arcColor = if (dark) Color.White else Color(0xFF0C6F6B).copy(alpha = 0.9f)
            drawArc(
                color = arcColor,
                startAngle = 135f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(center.x - 6f, center.y - 12f),
                size = Size(12f, 12f),
                style = Stroke(width = 2f),
            )
            drawArc(
                color = arcColor,
                startAngle = 135f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(center.x - 8f, center.y - 10f),
                size = Size(16f, 16f),
                style = Stroke(width = 2f),
            )

            // Bâtiment : toit triangulaire + colonnes
            val buildingTop = center.y + 2f
            val buildingBottom = center.y + 10f
            val left = center.x - 5f
            val right = center.x + 5f

            // Toit
            drawPath(
                path = Path().apply {
                    moveTo(left, buildingTop + 4f)
                    lineTo(center.x, buildingTop - 2f)
                    lineTo(right, buildingTop + 4f)
                    close()
                },
                color = Color.White.copy(alpha = 0.95f),
            )

            // Colonnes
            val colWidth = 1.5f
            val colGap = 1.5f
            val colCount = 3f
            val totalWidth = colCount * colWidth + (colCount - 1) * colGap
            val startX = center.x - totalWidth / 2f
            repeat(3) { i ->
                val colX = startX + i * (colWidth + colGap)
                drawRect(
                    color = Color.White.copy(alpha = 0.95f),
                    topLeft = Offset(colX, buildingTop + 4f),
                    size = Size(colWidth, buildingBottom - (buildingTop + 4f)),
                )
            }
            // Base
            drawRect(
                color = Color.White.copy(alpha = 0.95f),
                topLeft = Offset(startX, buildingBottom - 2f),
                size = Size(totalWidth, 2f),
            )
        }
    }
}
