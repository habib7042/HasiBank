package com.hashibank.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.hashibank.app.R
import com.hashibank.app.data.BankUser
import com.hashibank.app.data.CurrencyFormatter
import com.hashibank.app.data.UserTotal
import com.hashibank.app.ui.TransactionFormState
import com.hashibank.app.ui.theme.Amber50
import com.hashibank.app.ui.theme.Amber600
import com.hashibank.app.ui.theme.Cyan50
import com.hashibank.app.ui.theme.Cyan600
import com.hashibank.app.ui.theme.Emerald50
import com.hashibank.app.ui.theme.Emerald600
import com.hashibank.app.ui.theme.PureWhite
import com.hashibank.app.ui.theme.Red500
import com.hashibank.app.ui.theme.Rose50
import com.hashibank.app.ui.theme.Rose600
import com.hashibank.app.ui.theme.Slate200
import com.hashibank.app.ui.theme.Slate500
import com.hashibank.app.ui.theme.Slate600
import com.hashibank.app.ui.theme.Slate900

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
  isWithdrawal: Boolean,
  users: List<BankUser>,
  userTotals: List<UserTotal>,
  form: TransactionFormState,
  onUserChange: (String) -> Unit,
  onAmountChange: (String) -> Unit,
  onMonthChange: (String) -> Unit,
  onYearChange: (String) -> Unit,
  onPinChange: (String) -> Unit,
  onConfirmedChange: (Boolean) -> Unit,
  onSubmit: () -> Unit,
) {
  val accentColor = if (isWithdrawal) Rose600 else Cyan600
  val accentBg = if (isWithdrawal) Rose50 else Emerald50
  val accentIconTint = if (isWithdrawal) Rose600 else Emerald600

  val selectedMemberTotal = userTotals.find { it.userName == form.selectedUser }?.totalAmount ?: 0.0
  val parsedAmount = CurrencyFormatter.parsePositiveAmount(form.amountInput)
  val exceedsBalance = isWithdrawal && parsedAmount != null && parsedAmount > selectedMemberTotal

  var monthExpanded by remember { mutableStateOf(false) }
  val quickAmounts = listOf("500", "1000", "2000", "5000")

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Header card
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = PureWhite,
      shadowElevation = 2.dp,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Slate200, RoundedCornerShape(22.dp)),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(accentBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              painter = painterResource(
                if (isWithdrawal) R.drawable.ic_withdraw else R.drawable.ic_deposit
              ),
              contentDescription = null,
              tint = accentIconTint,
              modifier = Modifier.size(22.dp),
            )
          }
          Column {
            Text(
              text = if (isWithdrawal) "Process Withdrawal" else "Add New Deposit",
              style = MaterialTheme.typography.titleLarge,
              color = Slate900,
            )
            Text(
              text = if (isWithdrawal) "Withdraw funds from HASHI BANK" else "Add savings to HASHI BANK",
              style = MaterialTheme.typography.bodyMedium,
              color = Slate500,
            )
          }
        }

        // Member selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Member",
            style = MaterialTheme.typography.labelLarge,
            color = Slate900,
          )
          if (users.isEmpty()) {
            Text(
              text = "Loading members...",
              style = MaterialTheme.typography.bodyMedium,
              color = Slate500,
            )
          } else {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              users.forEach { user ->
                val selected = form.selectedUser == user.name
                FilterChip(
                  selected = selected,
                  onClick = { onUserChange(user.name) },
                  label = {
                    Text(
                      text = user.name,
                      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor,
                    selectedLabelColor = PureWhite,
                    containerColor = PureWhite,
                    labelColor = Slate600,
                  ),
                )
              }
            }
          }

          if (form.selectedUser.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selectedMemberTotal < 0.0) Rose50 else Cyan50,
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${form.selectedUser}'s current balance",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Slate600,
                )
                Text(
                  text = CurrencyFormatter.formatBalance(selectedMemberTotal, includeDebtSuffix = true),
                  style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                  color = if (selectedMemberTotal < 0.0) Rose600 else Cyan600,
                )
              }
            }
          }
        }

        // Amount input + quick chips
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = form.amountInput,
            onValueChange = onAmountChange,
            label = { Text("Amount (৳)") },
            placeholder = { Text("0.00") },
            prefix = {
              Text(
                text = "৳ ",
                style = MaterialTheme.typography.titleMedium,
                color = Slate900,
              )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = accentColor,
              focusedLabelColor = accentColor,
              unfocusedBorderColor = Slate200,
            ),
            modifier = Modifier.fillMaxWidth(),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            quickAmounts.forEach { preset ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (form.amountInput == preset) accentColor.copy(alpha = 0.14f) else PureWhite,
                modifier = Modifier
                  .weight(1f)
                  .border(
                    width = 1.dp,
                    color = if (form.amountInput == preset) accentColor else Slate200,
                    shape = RoundedCornerShape(10.dp),
                  )
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onAmountChange(preset) },
              ) {
                Box(
                  modifier = Modifier.padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "৳$preset",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (form.amountInput == preset) accentColor else Slate600,
                  )
                }
              }
            }
          }

          if (exceedsBalance) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Amber50,
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Amber600.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            ) {
              Text(
                text = "Note: This withdrawal exceeds ${form.selectedUser}'s current balance and will record a debt balance.",
                style = MaterialTheme.typography.bodyMedium,
                color = Amber600,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }
        }

        // Month & Year row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ExposedDropdownMenuBox(
            expanded = monthExpanded,
            onExpandedChange = { monthExpanded = it },
            modifier = Modifier.weight(1.4f),
          ) {
            OutlinedTextField(
              value = form.month,
              onValueChange = {},
              readOnly = true,
              label = { Text("Month") },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
              shape = RoundedCornerShape(14.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                focusedLabelColor = accentColor,
                unfocusedBorderColor = Slate200,
              ),
              modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
            )
            ExposedDropdownMenu(
              expanded = monthExpanded,
              onDismissRequest = { monthExpanded = false },
            ) {
              CurrencyFormatter.months.forEach { month ->
                DropdownMenuItem(
                  text = { Text(month) },
                  onClick = {
                    onMonthChange(month)
                    monthExpanded = false
                  },
                )
              }
            }
          }

          OutlinedTextField(
            value = form.year,
            onValueChange = onYearChange,
            label = { Text("Year") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = accentColor,
              focusedLabelColor = accentColor,
              unfocusedBorderColor = Slate200,
            ),
            modifier = Modifier.weight(1f),
          )
        }

        HorizontalDivider(color = Slate200)

        // Security confirmation section matching web app
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Authorization",
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
          )

          OutlinedTextField(
            value = form.confirmPin,
            onValueChange = onPinChange,
            label = { Text("Confirm 4-digit PIN") },
            placeholder = { Text("••••") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            leadingIcon = {
              Icon(
                painter = painterResource(R.drawable.ic_lock),
                contentDescription = null,
                tint = Slate500,
                modifier = Modifier.size(18.dp),
              )
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = accentColor,
              focusedLabelColor = accentColor,
              unfocusedBorderColor = Slate200,
            ),
            modifier = Modifier.fillMaxWidth(),
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { onConfirmedChange(!form.isConfirmed) }
              .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = form.isConfirmed,
              onCheckedChange = onConfirmedChange,
              colors = CheckboxDefaults.colors(checkedColor = accentColor),
            )
            Text(
              text = "Are you sure? This action cannot be undone.",
              style = MaterialTheme.typography.bodyMedium,
              color = Slate600,
            )
          }
        }

        if (form.errorMessage != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Rose50,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = form.errorMessage,
              style = MaterialTheme.typography.bodyMedium,
              color = Red500,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }

        val buttonEnabled = !form.isSubmitting &&
          form.selectedUser.isNotBlank() &&
          form.amountInput.isNotBlank() &&
          form.confirmPin.length == 4 &&
          form.isConfirmed

        Button(
          onClick = onSubmit,
          enabled = buttonEnabled,
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = accentColor),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        ) {
          if (form.isSubmitting) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.dp,
              color = PureWhite,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = if (isWithdrawal) "Processing..." else "Adding Deposit...",
              style = MaterialTheme.typography.labelLarge,
            )
          } else {
            Text(
              text = if (isWithdrawal) "Process Withdrawal" else "Add Deposit",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}
