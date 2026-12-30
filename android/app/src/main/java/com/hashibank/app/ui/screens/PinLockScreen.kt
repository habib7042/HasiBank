package com.hashibank.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hashibank.app.R
import com.hashibank.app.ui.theme.Blue600
import com.hashibank.app.ui.theme.Cyan50
import com.hashibank.app.ui.theme.Cyan500
import com.hashibank.app.ui.theme.Cyan600
import com.hashibank.app.ui.theme.Cyan700
import com.hashibank.app.ui.theme.PureWhite
import com.hashibank.app.ui.theme.Red500
import com.hashibank.app.ui.theme.Rose50
import com.hashibank.app.ui.theme.Slate100
import com.hashibank.app.ui.theme.Slate200
import com.hashibank.app.ui.theme.Slate50
import com.hashibank.app.ui.theme.Slate500
import com.hashibank.app.ui.theme.Slate600
import com.hashibank.app.ui.theme.Slate900
import kotlin.math.roundToInt

@Composable
fun PinLockScreen(
  pinLength: Int,
  isVerifying: Boolean,
  errorMessage: String?,
  shakeTrigger: Int,
  isDemoMode: Boolean,
  serverUrl: String,
  onDigit: (String) -> Unit,
  onBackspace: () -> Unit,
  onClear: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val shakeOffset = remember { Animatable(0f) }

  LaunchedEffect(shakeTrigger) {
    if (shakeTrigger > 0) {
      shakeOffset.snapTo(0f)
      val deltas = listOf(18f, -18f, 12f, -12f, 6f, -6f, 0f)
      for (target in deltas) {
        shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 45))
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Slate50, Cyan50.copy(alpha = 0.65f), Slate100)
        )
      )
      .safeDrawingPadding()
      .padding(horizontal = 24.dp, vertical = 12.dp)
  ) {
    // Top settings button & connection mode pill
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = PureWhite.copy(alpha = 0.9f),
        shadowElevation = 2.dp,
        modifier = Modifier
          .border(1.dp, Slate200, RoundedCornerShape(50))
          .clickable { onOpenSettings() },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(if (isDemoMode) Cyan500 else Cyan600)
          )
          Text(
            text = if (isDemoMode) "Demo Mode" else serverUrl.removePrefix("https://").removePrefix("http://"),
            style = MaterialTheme.typography.labelMedium,
            color = Slate600,
            maxLines = 1,
          )
        }
      }

      IconButton(
        onClick = onOpenSettings,
        modifier = Modifier
          .size(42.dp)
          .clip(CircleShape)
          .background(PureWhite.copy(alpha = 0.9f))
          .border(1.dp, Slate200, CircleShape),
      ) {
        Icon(
          painter = painterResource(R.drawable.ic_settings),
          contentDescription = "Server settings",
          tint = Slate600,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(top = 56.dp, bottom = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Brand header
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
              Brush.linearGradient(colors = listOf(Cyan500, Cyan600, Blue600))
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_bank),
            contentDescription = "HASHI BANK",
            tint = PureWhite,
            modifier = Modifier.size(36.dp),
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "HASHI BANK",
          style = MaterialTheme.typography.headlineMedium,
          color = Slate900,
          letterSpacing = 1.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "We save for the future",
          style = MaterialTheme.typography.bodyLarge,
          color = Cyan700,
          fontWeight = FontWeight.Medium,
        )
      }

      // PIN indicator card
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = PureWhite.copy(alpha = 0.95f),
        shadowElevation = 6.dp,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Cyan500.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_lock),
              contentDescription = null,
              tint = Cyan600,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Enter 4-digit PIN",
              style = MaterialTheme.typography.titleMedium,
              color = Slate900,
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          if (isVerifying) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.height(28.dp),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = Cyan600,
              )
              Text(
                text = "Verifying PIN...",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate600,
              )
            }
          } else {
            Row(
              horizontalArrangement = Arrangement.spacedBy(20.dp),
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .height(28.dp)
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            ) {
              repeat(4) { index ->
                val filled = index < pinLength
                Box(
                  modifier = Modifier
                    .size(if (filled) 18.dp else 16.dp)
                    .clip(CircleShape)
                    .background(
                      when {
                        errorMessage != null -> Red500.copy(alpha = if (filled) 1f else 0.2f)
                        filled -> Cyan600
                        else -> Slate200
                      }
                    )
                    .border(
                      width = 2.dp,
                      color = when {
                        errorMessage != null -> Red500
                        filled -> Cyan600
                        else -> Slate200
                      },
                      shape = CircleShape,
                    )
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          if (errorMessage != null) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Rose50,
            ) {
              Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = Red500,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          } else {
            Text(
              text = if (isDemoMode) "Demo PIN: 7042" else "Access your savings account securely",
              style = MaterialTheme.typography.bodyMedium,
              color = Slate500,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // Numeric keypad
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        val rows = listOf(
          listOf("1", "2", "3"),
          listOf("4", "5", "6"),
          listOf("7", "8", "9"),
        )
        rows.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            row.forEach { digit ->
              KeypadButton(
                label = digit,
                enabled = !isVerifying,
                onClick = { onDigit(digit) },
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          // Clear button
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape)
              .clickable(enabled = !isVerifying && pinLength > 0) { onClear() },
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Clear",
              style = MaterialTheme.typography.labelLarge,
              color = if (pinLength > 0 && !isVerifying) Slate600 else Slate200,
            )
          }

          KeypadButton(
            label = "0",
            enabled = !isVerifying,
            onClick = { onDigit("0") },
          )

          // Backspace button
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape)
              .clickable(enabled = !isVerifying && pinLength > 0) { onBackspace() },
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_backspace),
              contentDescription = "Delete digit",
              tint = if (pinLength > 0 && !isVerifying) Slate900 else Slate200,
              modifier = Modifier.size(26.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun KeypadButton(
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
) {
  Surface(
    shape = CircleShape,
    color = PureWhite.copy(alpha = 0.96f),
    shadowElevation = 2.dp,
    modifier = Modifier
      .size(72.dp)
      .border(1.dp, Slate200.copy(alpha = 0.9f), CircleShape)
      .clip(CircleShape)
      .clickable(enabled = enabled, onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        fontSize = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) Slate900 else Slate500,
      )
    }
  }
}
