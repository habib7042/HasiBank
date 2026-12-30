package com.hashibank.app.ui.screens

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hashibank.app.data.UrlValidator
import com.hashibank.app.ui.ConnectionTestState
import com.hashibank.app.ui.theme.Cyan600
import com.hashibank.app.ui.theme.Emerald50
import com.hashibank.app.ui.theme.Emerald600
import com.hashibank.app.ui.theme.PureWhite
import com.hashibank.app.ui.theme.Rose50
import com.hashibank.app.ui.theme.Rose600
import com.hashibank.app.ui.theme.Slate200
import com.hashibank.app.ui.theme.Slate500
import com.hashibank.app.ui.theme.Slate600
import com.hashibank.app.ui.theme.Slate900

@Composable
fun ServerSettingsDialog(
  currentUrl: String,
  currentDemoMode: Boolean,
  connectionTest: ConnectionTestState,
  onTestConnection: (url: String, demoMode: Boolean) -> Unit,
  onSave: (url: String, demoMode: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  var urlInput by remember(currentUrl) { mutableStateOf(currentUrl) }
  var demoMode by remember(currentDemoMode) { mutableStateOf(currentDemoMode) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = PureWhite,
    title = {
      Text(
        text = "Connection Settings",
        style = MaterialTheme.typography.titleLarge,
        color = Slate900,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Offline Demo Mode",
              style = MaterialTheme.typography.titleMedium,
              color = Slate900,
            )
            Text(
              text = "Use local sample data (PIN: 7042)",
              style = MaterialTheme.typography.bodyMedium,
              color = Slate500,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Switch(
            checked = demoMode,
            onCheckedChange = { demoMode = it },
            colors = SwitchDefaults.colors(checkedTrackColor = Cyan600),
          )
        }

        OutlinedTextField(
          value = urlInput,
          onValueChange = { urlInput = it },
          enabled = !demoMode,
          label = { Text("Server URL") },
          placeholder = { Text(UrlValidator.DEFAULT_SERVER_URL) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Cyan600,
            focusedLabelColor = Cyan600,
            unfocusedBorderColor = Slate200,
          ),
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onTestConnection(urlInput, demoMode) },
            enabled = !connectionTest.isTesting,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f),
          ) {
            if (connectionTest.isTesting) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = Cyan600,
              )
              Spacer(modifier = Modifier.width(6.dp))
            }
            Text("Test")
          }

          TextButton(
            onClick = {
              urlInput = UrlValidator.DEFAULT_SERVER_URL
              demoMode = false
            },
            modifier = Modifier.weight(1f),
          ) {
            Text("Reset Default", color = Slate600)
          }
        }

        if (connectionTest.message != null) {
          val success = connectionTest.isSuccess == true
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (success) Emerald50 else Rose50,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = connectionTest.message,
              style = MaterialTheme.typography.bodyMedium,
              color = if (success) Emerald600 else Rose600,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "HASHI BANK Android v1.0.0 • HTTPS enforced for remote servers",
          style = MaterialTheme.typography.labelSmall,
          color = Slate500,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(urlInput, demoMode) },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Cyan600),
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = Slate600)
      }
    },
  )
}
