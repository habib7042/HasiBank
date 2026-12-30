package com.hashibank.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hashibank.app.data.ApiResult
import com.hashibank.app.data.AppPreferences
import com.hashibank.app.data.BankUser
import com.hashibank.app.data.CurrencyFormatter
import com.hashibank.app.data.DemoHasiBankRepository
import com.hashibank.app.data.HasiBankRepository
import com.hashibank.app.data.RemoteHasiBankRepository
import com.hashibank.app.data.TransactionItem
import com.hashibank.app.data.UrlValidator
import com.hashibank.app.data.UserTotal
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BankTab(val label: String) {
  TOTALS("Totals"),
  DEPOSIT("Deposit"),
  WITHDRAW("Withdraw"),
}

enum class TransactionTypeFilter(val label: String) {
  ALL("All"),
  DEPOSITS("Deposits"),
  WITHDRAWALS("Withdrawals"),
}

data class TransactionFormState(
  val selectedUser: String = "",
  val amountInput: String = "",
  val month: String = CurrencyFormatter.currentMonthName(),
  val year: String = CurrencyFormatter.currentYearString(),
  val confirmPin: String = "",
  val isConfirmed: Boolean = false,
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
)

data class ConnectionTestState(
  val isTesting: Boolean = false,
  val message: String? = null,
  val isSuccess: Boolean? = null,
)

data class HashiBankUiState(
  val isAuthenticated: Boolean = false,
  val activeTab: BankTab = BankTab.TOTALS,
  // Login PIN screen
  val loginPin: String = "",
  val isVerifyingLogin: Boolean = false,
  val loginError: String? = null,
  val loginShakeTrigger: Int = 0,
  // Dashboard data
  val isRefreshing: Boolean = false,
  val dataError: String? = null,
  val bankTotal: Double = 0.0,
  val userTotals: List<UserTotal> = emptyList(),
  val transactions: List<TransactionItem> = emptyList(),
  val users: List<BankUser> = emptyList(),
  // Filters & details
  val typeFilter: TransactionTypeFilter = TransactionTypeFilter.ALL,
  val userFilter: String? = null,
  val selectedTransaction: TransactionItem? = null,
  // Forms
  val depositForm: TransactionFormState = TransactionFormState(),
  val withdrawalForm: TransactionFormState = TransactionFormState(),
  // Settings
  val serverUrl: String = UrlValidator.DEFAULT_SERVER_URL,
  val isDemoMode: Boolean = false,
  val showSettingsDialog: Boolean = false,
  val connectionTest: ConnectionTestState = ConnectionTestState(),
)

sealed class UiMessage(val text: String, val isError: Boolean = false) {
  class Success(text: String) : UiMessage(text, isError = false)
  class Error(text: String) : UiMessage(text, isError = true)
}

class HasiBankViewModel(application: Application) : AndroidViewModel(application) {
  private val preferences = AppPreferences(application)
  private val remoteRepository = RemoteHasiBankRepository(
    baseUrlProvider = { _uiState.value.serverUrl }
  )
  private val demoRepository = DemoHasiBankRepository()

  private val _uiState = MutableStateFlow(
    HashiBankUiState(
      serverUrl = preferences.getServerUrl(),
      isDemoMode = preferences.isDemoMode(),
    )
  )
  val uiState: StateFlow<HashiBankUiState> = _uiState.asStateFlow()

  private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
  val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

  private fun activeRepository(): HasiBankRepository {
    return if (_uiState.value.isDemoMode) demoRepository else remoteRepository
  }

  // region Auth / PIN Lock

  fun onLoginDigit(digit: String) {
    val current = _uiState.value
    if (current.isVerifyingLogin || current.loginPin.length >= 4) return
    val updatedPin = current.loginPin + digit
    _uiState.update { it.copy(loginPin = updatedPin, loginError = null) }
    if (updatedPin.length == 4) {
      verifyLoginPin(updatedPin)
    }
  }

  fun onLoginBackspace() {
    if (_uiState.value.isVerifyingLogin) return
    _uiState.update { state ->
      if (state.loginPin.isEmpty()) state
      else state.copy(loginPin = state.loginPin.dropLast(1), loginError = null)
    }
  }

  fun onLoginClear() {
    if (_uiState.value.isVerifyingLogin) return
    _uiState.update { it.copy(loginPin = "", loginError = null) }
  }

  fun submitLoginPin() {
    val pin = _uiState.value.loginPin
    if (pin.length < 4) {
      _uiState.update {
        it.copy(
          loginError = "Please enter your 4-digit PIN.",
          loginShakeTrigger = it.loginShakeTrigger + 1,
        )
      }
      return
    }
    verifyLoginPin(pin)
  }

  private fun verifyLoginPin(pin: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isVerifyingLogin = true, loginError = null) }
      val repo = activeRepository()
      when (val result = repo.verifyPin(pin)) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              isAuthenticated = true,
              isVerifyingLogin = false,
              loginPin = "",
              loginError = null,
              activeTab = BankTab.TOTALS,
            )
          }
          _messages.tryEmit(
            UiMessage.Success(
              if (_uiState.value.isDemoMode) "Unlocked in Demo Mode"
              else "Welcome to HASHI BANK!"
            )
          )
          // Ensure default users exist, matching the web app's post-login flow
          repo.initializeUsers()
          refreshData()
        }

        is ApiResult.Error -> {
          _uiState.update {
            it.copy(
              isVerifyingLogin = false,
              loginPin = "",
              loginError = result.message,
              loginShakeTrigger = it.loginShakeTrigger + 1,
            )
          }
        }
      }
    }
  }

  fun logout() {
    _uiState.update { state ->
      HashiBankUiState(
        serverUrl = state.serverUrl,
        isDemoMode = state.isDemoMode,
      )
    }
  }

  // endregion

  // region Navigation & Dashboard

  fun selectTab(tab: BankTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun setTypeFilter(filter: TransactionTypeFilter) {
    _uiState.update { it.copy(typeFilter = filter) }
  }

  fun setUserFilter(userName: String?) {
    _uiState.update { it.copy(userFilter = userName) }
  }

  fun selectTransaction(item: TransactionItem?) {
    _uiState.update { it.copy(selectedTransaction = item) }
  }

  fun refreshData() {
    if (!_uiState.value.isAuthenticated) return
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshing = true, dataError = null) }
      when (val result = activeRepository().loadSnapshot()) {
        is ApiResult.Success -> {
          val snapshot = result.data
          val firstUser = snapshot.users.firstOrNull()?.name.orEmpty()
          _uiState.update { state ->
            val validUserNames = snapshot.users.map { it.name }.toSet()
            val depositUser = state.depositForm.selectedUser.takeIf { it in validUserNames } ?: firstUser
            val withdrawalUser = state.withdrawalForm.selectedUser.takeIf { it in validUserNames } ?: firstUser
            val userFilter = state.userFilter?.takeIf { it in validUserNames }
            state.copy(
              isRefreshing = false,
              dataError = null,
              bankTotal = snapshot.bankTotal,
              userTotals = snapshot.userTotals,
              transactions = snapshot.transactions,
              users = snapshot.users,
              userFilter = userFilter,
              depositForm = state.depositForm.copy(selectedUser = depositUser),
              withdrawalForm = state.withdrawalForm.copy(selectedUser = withdrawalUser),
            )
          }
        }

        is ApiResult.Error -> {
          _uiState.update { it.copy(isRefreshing = false, dataError = result.message) }
          _messages.tryEmit(UiMessage.Error(result.message))
        }
      }
    }
  }

  // endregion

  // region Deposit Form

  fun updateDepositUser(userName: String) {
    _uiState.update { it.copy(depositForm = it.depositForm.copy(selectedUser = userName, errorMessage = null)) }
  }

  fun updateDepositAmount(raw: String) {
    val sanitized = sanitizeAmountInput(raw)
    _uiState.update { it.copy(depositForm = it.depositForm.copy(amountInput = sanitized, errorMessage = null)) }
  }

  fun updateDepositMonth(month: String) {
    _uiState.update { it.copy(depositForm = it.depositForm.copy(month = month, errorMessage = null)) }
  }

  fun updateDepositYear(raw: String) {
    val digits = raw.filter { it.isDigit() }.take(4)
    _uiState.update { it.copy(depositForm = it.depositForm.copy(year = digits, errorMessage = null)) }
  }

  fun updateDepositPin(raw: String) {
    val digits = raw.filter { it.isDigit() }.take(4)
    _uiState.update { it.copy(depositForm = it.depositForm.copy(confirmPin = digits, errorMessage = null)) }
  }

  fun updateDepositConfirmed(confirmed: Boolean) {
    _uiState.update { it.copy(depositForm = it.depositForm.copy(isConfirmed = confirmed, errorMessage = null)) }
  }

  fun submitDeposit() {
    submitTransaction(isWithdrawal = false)
  }

  // endregion

  // region Withdrawal Form

  fun updateWithdrawalUser(userName: String) {
    _uiState.update { it.copy(withdrawalForm = it.withdrawalForm.copy(selectedUser = userName, errorMessage = null)) }
  }

  fun updateWithdrawalAmount(raw: String) {
    val sanitized = sanitizeAmountInput(raw)
    _uiState.update { it.copy(withdrawalForm = it.withdrawalForm.copy(amountInput = sanitized, errorMessage = null)) }
  }

  fun updateWithdrawalMonth(month: String) {
    _uiState.update { it.copy(withdrawalForm = it.withdrawalForm.copy(month = month, errorMessage = null)) }
  }

  fun updateWithdrawalYear(raw: String) {
    val digits = raw.filter { it.isDigit() }.take(4)
    _uiState.update { it.copy(withdrawalForm = it.withdrawalForm.copy(year = digits, errorMessage = null)) }
  }

  fun updateWithdrawalPin(raw: String) {
    val digits = raw.filter { it.isDigit() }.take(4)
    _uiState.update { it.copy(withdrawalForm = it.withdrawalForm.copy(confirmPin = digits, errorMessage = null)) }
  }

  fun updateWithdrawalConfirmed(confirmed: Boolean) {
    _uiState.update { it.copy(withdrawalForm = it.withdrawalForm.copy(isConfirmed = confirmed, errorMessage = null)) }
  }

  fun submitWithdrawal() {
    submitTransaction(isWithdrawal = true)
  }

  // endregion

  private fun submitTransaction(isWithdrawal: Boolean) {
    val form = if (isWithdrawal) _uiState.value.withdrawalForm else _uiState.value.depositForm
    if (form.isSubmitting) return

    val validationError = when {
      form.selectedUser.isBlank() -> "Please select a member."
      CurrencyFormatter.parsePositiveAmount(form.amountInput) == null -> "Please enter a valid positive amount."
      form.year.length != 4 -> "Please enter a valid 4-digit year."
      form.confirmPin.length != 4 -> "Please enter your 4-digit PIN to confirm."
      !form.isConfirmed -> "Please check 'Are you sure?' to confirm."
      else -> null
    }

    if (validationError != null) {
      updateForm(isWithdrawal) { it.copy(errorMessage = validationError) }
      return
    }

    val amount = CurrencyFormatter.parsePositiveAmount(form.amountInput) ?: return

    viewModelScope.launch {
      updateForm(isWithdrawal) { it.copy(isSubmitting = true, errorMessage = null) }
      val repo = activeRepository()

      // Step 1: Verify PIN before mutating, matching the web app workflow
      when (val pinResult = repo.verifyPin(form.confirmPin)) {
        is ApiResult.Error -> {
          updateForm(isWithdrawal) {
            it.copy(
              isSubmitting = false,
              confirmPin = "",
              errorMessage = pinResult.message,
            )
          }
          _messages.tryEmit(UiMessage.Error(pinResult.message))
          return@launch
        }

        is ApiResult.Success -> Unit
      }

      // Step 2: Execute deposit or withdrawal
      val txResult = if (isWithdrawal) {
        repo.addWithdrawal(form.selectedUser, amount, form.month, form.year)
      } else {
        repo.addDeposit(form.selectedUser, amount, form.month, form.year)
      }

      when (txResult) {
        is ApiResult.Success -> {
          val formattedAmount = CurrencyFormatter.formatBalance(amount)
          val successMsg = if (isWithdrawal) {
            "Withdrew $formattedAmount for ${form.selectedUser}"
          } else {
            "Added $formattedAmount deposit for ${form.selectedUser}"
          }
          updateForm(isWithdrawal) {
            it.copy(
              amountInput = "",
              confirmPin = "",
              isConfirmed = false,
              isSubmitting = false,
              errorMessage = null,
            )
          }
          _messages.tryEmit(UiMessage.Success(successMsg))
          refreshData()
        }

        is ApiResult.Error -> {
          updateForm(isWithdrawal) {
            it.copy(
              isSubmitting = false,
              confirmPin = "",
              errorMessage = txResult.message,
            )
          }
          _messages.tryEmit(UiMessage.Error(txResult.message))
        }
      }
    }
  }

  private fun updateForm(isWithdrawal: Boolean, transform: (TransactionFormState) -> TransactionFormState) {
    _uiState.update { state ->
      if (isWithdrawal) state.copy(withdrawalForm = transform(state.withdrawalForm))
      else state.copy(depositForm = transform(state.depositForm))
    }
  }

  private fun sanitizeAmountInput(raw: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    if (firstDot == -1) return filtered.take(10)
    val integerPart = filtered.substring(0, firstDot).take(8)
    val decimalPart = filtered.substring(firstDot + 1).replace(".", "").take(2)
    return "$integerPart.$decimalPart"
  }

  // region Server Settings

  fun openSettings() {
    _uiState.update {
      it.copy(
        showSettingsDialog = true,
        connectionTest = ConnectionTestState(),
      )
    }
  }

  fun closeSettings() {
    _uiState.update {
      it.copy(
        showSettingsDialog = false,
        connectionTest = ConnectionTestState(),
      )
    }
  }

  fun testConnection(rawUrl: String, demoMode: Boolean) {
    viewModelScope.launch {
      if (demoMode) {
        _uiState.update {
          it.copy(
            connectionTest = ConnectionTestState(
              isTesting = false,
              message = "Demo mode uses local sample data (PIN: 7042).",
              isSuccess = true,
            )
          )
        }
        return@launch
      }

      val normalized = UrlValidator.normalizeServerUrl(rawUrl)
      if (normalized == null) {
        _uiState.update {
          it.copy(
            connectionTest = ConnectionTestState(
              isTesting = false,
              message = "Enter a valid https:// URL (http:// allowed only for localhost / 10.0.2.2).",
              isSuccess = false,
            )
          )
        }
        return@launch
      }

      _uiState.update {
        it.copy(connectionTest = ConnectionTestState(isTesting = true))
      }

      val tempRepo = RemoteHasiBankRepository(baseUrlProvider = { normalized })
      when (val result = tempRepo.checkHealth()) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              connectionTest = ConnectionTestState(
                isTesting = false,
                message = "Connected! Server says: ${result.data}",
                isSuccess = true,
              )
            )
          }
        }

        is ApiResult.Error -> {
          _uiState.update {
            it.copy(
              connectionTest = ConnectionTestState(
                isTesting = false,
                message = result.message,
                isSuccess = false,
              )
            )
          }
        }
      }
    }
  }

  fun saveSettings(rawUrl: String, demoMode: Boolean): Boolean {
    val previousDemo = _uiState.value.isDemoMode
    val previousUrl = _uiState.value.serverUrl

    val finalUrl = if (demoMode) {
      UrlValidator.normalizeServerUrl(rawUrl) ?: previousUrl
    } else {
      val normalized = UrlValidator.normalizeServerUrl(rawUrl)
      if (normalized == null) {
        _uiState.update {
          it.copy(
            connectionTest = ConnectionTestState(
              isTesting = false,
              message = "Enter a valid https:// URL (http:// allowed only for localhost / 10.0.2.2).",
              isSuccess = false,
            )
          )
        }
        return false
      }
      normalized
    }

    preferences.setServerUrl(finalUrl)
    preferences.setDemoMode(demoMode)

    val modeOrUrlChanged = previousDemo != demoMode || (!demoMode && previousUrl != finalUrl)

    _uiState.update { state ->
      state.copy(
        serverUrl = finalUrl,
        isDemoMode = demoMode,
        showSettingsDialog = false,
        connectionTest = ConnectionTestState(),
        // Re-lock if switching between live server and demo mode or changing servers
        isAuthenticated = if (modeOrUrlChanged) false else state.isAuthenticated,
        loginPin = if (modeOrUrlChanged) "" else state.loginPin,
        loginError = null,
      )
    }

    val label = if (demoMode) "Switched to Offline Demo Mode (PIN: 7042)" else "Server set to $finalUrl"
    _messages.tryEmit(UiMessage.Success(label))
    return true
  }

  // endregion
}
