package com.hashibank.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hashibank.app.ui.BankTab
import com.hashibank.app.ui.HasiBankViewModel
import com.hashibank.app.ui.screens.PinLockScreen
import com.hashibank.app.ui.screens.ServerSettingsDialog
import com.hashibank.app.ui.screens.TotalsScreen
import com.hashibank.app.ui.screens.TransactionFormScreen
import com.hashibank.app.ui.theme.Blue600
import com.hashibank.app.ui.theme.Cyan50
import com.hashibank.app.ui.theme.Cyan500
import com.hashibank.app.ui.theme.Cyan600
import com.hashibank.app.ui.theme.Cyan700
import com.hashibank.app.ui.theme.HashiBankTheme
import com.hashibank.app.ui.theme.PureWhite
import com.hashibank.app.ui.theme.Rose600
import com.hashibank.app.ui.theme.Slate100
import com.hashibank.app.ui.theme.Slate50
import com.hashibank.app.ui.theme.Slate500
import com.hashibank.app.ui.theme.Slate600
import com.hashibank.app.ui.theme.Slate900

class MainActivity : ComponentActivity() {
  private val viewModel: HasiBankViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      HashiBankTheme {
        HashiBankApp(viewModel = viewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HashiBankApp(viewModel: HasiBankViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.messages.collect { message ->
      snackbarHostState.showSnackbar(
        message = message.text,
        actionLabel = if (message.isError) "OK" else null,
      )
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    if (!uiState.isAuthenticated) {
      PinLockScreen(
        pinLength = uiState.loginPin.length,
        isVerifying = uiState.isVerifyingLogin,
        errorMessage = uiState.loginError,
        shakeTrigger = uiState.loginShakeTrigger,
        isDemoMode = uiState.isDemoMode,
        serverUrl = uiState.serverUrl,
        onDigit = viewModel::onLoginDigit,
        onBackspace = viewModel::onLoginBackspace,
        onClear = viewModel::onLoginClear,
        onOpenSettings = viewModel::openSettings,
      )
    } else {
      Scaffold(
        containerColor = Slate50,
        snackbarHost = {
          SnackbarHost(hostState = snackbarHostState) { data ->
            Snackbar(
              snackbarData = data,
              containerColor = Slate900,
              contentColor = PureWhite,
              actionColor = Cyan500,
              shape = RoundedCornerShape(14.dp),
            )
          }
        },
        topBar = {
          TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = PureWhite,
              titleContentColor = Slate900,
            ),
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(Cyan500, Blue600))),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    painter = painterResource(R.drawable.ic_bank),
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Column {
                  Text(
                    text = "HASHI BANK",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                  )
                  Text(
                    text = if (uiState.isDemoMode) "Demo Mode" else "We save for the future",
                    style = MaterialTheme.typography.labelSmall,
                    color = Cyan700,
                  )
                }
              }
            },
            actions = {
              IconButton(
                onClick = viewModel::refreshData,
                enabled = !uiState.isRefreshing,
              ) {
                if (uiState.isRefreshing) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Cyan600,
                  )
                } else {
                  Icon(
                    painter = painterResource(R.drawable.ic_refresh),
                    contentDescription = "Refresh data",
                    tint = Slate600,
                  )
                }
              }
              IconButton(onClick = viewModel::openSettings) {
                Icon(
                  painter = painterResource(R.drawable.ic_settings),
                  contentDescription = "Settings",
                  tint = Slate600,
                )
              }
              IconButton(onClick = viewModel::logout) {
                Icon(
                  painter = painterResource(R.drawable.ic_logout),
                  contentDescription = "Logout",
                  tint = Rose600,
                )
              }
            },
          )
        },
        bottomBar = {
          Surface(shadowElevation = 8.dp, color = PureWhite) {
            NavigationBar(
              containerColor = PureWhite,
              tonalElevation = 0.dp,
            ) {
              BankTab.entries.forEach { tab ->
                val selected = uiState.activeTab == tab
                val iconRes = when (tab) {
                  BankTab.TOTALS -> R.drawable.ic_bank
                  BankTab.DEPOSIT -> R.drawable.ic_deposit
                  BankTab.WITHDRAW -> R.drawable.ic_withdraw
                }
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(tab) },
                  icon = {
                    Icon(
                      painter = painterResource(iconRes),
                      contentDescription = tab.label,
                      modifier = Modifier.size(22.dp),
                    )
                  },
                  label = {
                    Text(
                      text = tab.label,
                      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                  },
                  colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (tab == BankTab.WITHDRAW) Rose600 else Cyan600,
                    selectedTextColor = if (tab == BankTab.WITHDRAW) Rose600 else Cyan600,
                    indicatorColor = if (tab == BankTab.WITHDRAW) Rose600.copy(alpha = 0.12f) else Cyan50,
                    unselectedIconColor = Slate500,
                    unselectedTextColor = Slate500,
                  ),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(
              Brush.verticalGradient(colors = listOf(Slate50, Slate100.copy(alpha = 0.6f)))
            )
        ) {
          when (uiState.activeTab) {
            BankTab.TOTALS -> TotalsScreen(
              bankTotal = uiState.bankTotal,
              userTotals = uiState.userTotals,
              users = uiState.users,
              transactions = uiState.transactions,
              typeFilter = uiState.typeFilter,
              userFilter = uiState.userFilter,
              isRefreshing = uiState.isRefreshing,
              dataError = uiState.dataError,
              isDemoMode = uiState.isDemoMode,
              selectedTransaction = uiState.selectedTransaction,
              onTypeFilterChange = viewModel::setTypeFilter,
              onUserFilterChange = viewModel::setUserFilter,
              onSelectTransaction = viewModel::selectTransaction,
              onRefresh = viewModel::refreshData,
            )

            BankTab.DEPOSIT -> TransactionFormScreen(
              isWithdrawal = false,
              users = uiState.users,
              userTotals = uiState.userTotals,
              form = uiState.depositForm,
              onUserChange = viewModel::updateDepositUser,
              onAmountChange = viewModel::updateDepositAmount,
              onMonthChange = viewModel::updateDepositMonth,
              onYearChange = viewModel::updateDepositYear,
              onPinChange = viewModel::updateDepositPin,
              onConfirmedChange = viewModel::updateDepositConfirmed,
              onSubmit = viewModel::submitDeposit,
            )

            BankTab.WITHDRAW -> TransactionFormScreen(
              isWithdrawal = true,
              users = uiState.users,
              userTotals = uiState.userTotals,
              form = uiState.withdrawalForm,
              onUserChange = viewModel::updateWithdrawalUser,
              onAmountChange = viewModel::updateWithdrawalAmount,
              onMonthChange = viewModel::updateWithdrawalMonth,
              onYearChange = viewModel::updateWithdrawalYear,
              onPinChange = viewModel::updateWithdrawalPin,
              onConfirmedChange = viewModel::updateWithdrawalConfirmed,
              onSubmit = viewModel::submitWithdrawal,
            )
          }
        }
      }
    }

    if (uiState.showSettingsDialog) {
      ServerSettingsDialog(
        currentUrl = uiState.serverUrl,
        currentDemoMode = uiState.isDemoMode,
        connectionTest = uiState.connectionTest,
        onTestConnection = viewModel::testConnection,
        onSave = viewModel::saveSettings,
        onDismiss = viewModel::closeSettings,
      )
    }
  }
}
