package com.hashibank.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Instant
import java.util.concurrent.TimeUnit

interface HasiBankRepository {
  suspend fun checkHealth(): ApiResult<String>
  suspend fun verifyPin(pin: String): ApiResult<String>
  suspend fun initializeUsers(): ApiResult<Unit>
  suspend fun loadSnapshot(): ApiResult<BankSnapshot>
  suspend fun addDeposit(
    userName: String,
    amount: Double,
    month: String,
    year: String,
  ): ApiResult<TransactionItem>
  suspend fun addWithdrawal(
    userName: String,
    amount: Double,
    month: String,
    year: String,
  ): ApiResult<TransactionItem>
}

class RemoteHasiBankRepository(
  private val baseUrlProvider: () -> String,
  private val client: OkHttpClient = defaultClient(),
) : HasiBankRepository {

  private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
  }

  private fun baseUrl(): String = baseUrlProvider().trimEnd('/')

  override suspend fun checkHealth(): ApiResult<String> = withContext(Dispatchers.IO) {
    executeGet("/api/health") { body ->
      val parsed = runCatching { json.decodeFromString<HealthResponse>(body) }.getOrNull()
      parsed?.message ?: "Connected"
    }
  }

  override suspend fun verifyPin(pin: String): ApiResult<String> = withContext(Dispatchers.IO) {
    val payload = json.encodeToString(PinVerifyRequest(pin = pin))
    executePost("/api/auth/verify-pin", payload) { body ->
      val parsed = json.decodeFromString<PinVerifyResponse>(body)
      parsed.message ?: "PIN verified"
    }
  }

  override suspend fun initializeUsers(): ApiResult<Unit> = withContext(Dispatchers.IO) {
    executePost("/api/init", "{}") { Unit }
  }

  override suspend fun loadSnapshot(): ApiResult<BankSnapshot> = coroutineScope {
    val totalsDeferred = async(Dispatchers.IO) {
      executeGet("/api/totals") { body -> json.decodeFromString<TotalsResponse>(body) }
    }
    val depositsDeferred = async(Dispatchers.IO) {
      executeGet("/api/deposits") { body -> json.decodeFromString<DepositsResponse>(body) }
    }
    val usersDeferred = async(Dispatchers.IO) {
      executeGet("/api/users") { body -> json.decodeFromString<UsersResponse>(body) }
    }

    val totalsResult = totalsDeferred.await()
    val depositsResult = depositsDeferred.await()
    val usersResult = usersDeferred.await()

    when {
      totalsResult is ApiResult.Error -> totalsResult
      depositsResult is ApiResult.Error -> depositsResult
      usersResult is ApiResult.Error -> usersResult
      else -> {
        val totals = (totalsResult as ApiResult.Success).data
        val deposits = (depositsResult as ApiResult.Success).data
        val users = (usersResult as ApiResult.Success).data
        ApiResult.Success(
          BankSnapshot(
            userTotals = totals.userTotals,
            bankTotal = totals.bankTotal,
            transactions = deposits.deposits,
            users = users.users,
          )
        )
      }
    }
  }

  override suspend fun addDeposit(
    userName: String,
    amount: Double,
    month: String,
    year: String,
  ): ApiResult<TransactionItem> = withContext(Dispatchers.IO) {
    val payload = json.encodeToString(
      TransactionRequest(
        userName = userName,
        amount = amount.toString(),
        month = month,
        year = year,
      )
    )
    executePost("/api/deposits", payload) { body ->
      val parsed = json.decodeFromString<DepositMutationResponse>(body)
      parsed.deposit ?: TransactionItem(
        id = Instant.now().toEpochMilli().toString(),
        amount = amount,
        month = month,
        year = year,
        userName = userName,
        createdAt = Instant.now().toString(),
      )
    }
  }

  override suspend fun addWithdrawal(
    userName: String,
    amount: Double,
    month: String,
    year: String,
  ): ApiResult<TransactionItem> = withContext(Dispatchers.IO) {
    val payload = json.encodeToString(
      TransactionRequest(
        userName = userName,
        amount = amount.toString(),
        month = month,
        year = year,
      )
    )
    executePost("/api/withdrawals", payload) { body ->
      val parsed = json.decodeFromString<WithdrawalMutationResponse>(body)
      parsed.withdrawal ?: TransactionItem(
        id = Instant.now().toEpochMilli().toString(),
        amount = -kotlin.math.abs(amount),
        month = month,
        year = year,
        userName = userName,
        createdAt = Instant.now().toString(),
      )
    }
  }

  private fun <T> executeGet(path: String, parser: (String) -> T): ApiResult<T> {
    val request = Request.Builder()
      .url("${baseUrl()}$path")
      .header("Accept", "application/json")
      .get()
      .build()
    return execute(request, parser)
  }

  private fun <T> executePost(
    path: String,
    jsonPayload: String,
    parser: (String) -> T,
  ): ApiResult<T> {
    val request = Request.Builder()
      .url("${baseUrl()}$path")
      .header("Accept", "application/json")
      .post(jsonPayload.toRequestBody(JSON_MEDIA_TYPE))
      .build()
    return execute(request, parser)
  }

  private fun <T> execute(request: Request, parser: (String) -> T): ApiResult<T> {
    return try {
      client.newCall(request).execute().use { response ->
        val body = response.body?.string().orEmpty()
        if (response.isSuccessful) {
          runCatching { ApiResult.Success(parser(body)) }
            .getOrElse { ApiResult.Error("Unexpected response from server.", response.code) }
        } else {
          val serverMessage = runCatching {
            json.decodeFromString<ApiErrorResponse>(body).error
          }.getOrNull()
          val fallback = when (response.code) {
            401 -> "Invalid PIN. Please try again."
            404 -> "Endpoint or user not found on server."
            in 500..599 -> "Server error (${response.code}). Please try again shortly."
            else -> "Request failed (${response.code})."
          }
          ApiResult.Error(serverMessage?.takeIf { it.isNotBlank() } ?: fallback, response.code)
        }
      }
    } catch (_: UnknownHostException) {
      ApiResult.Error("Cannot reach server. Check your internet connection or Server URL.")
    } catch (_: SocketTimeoutException) {
      ApiResult.Error("Connection timed out. Please try again.")
    } catch (e: IOException) {
      ApiResult.Error("Network error: ${e.localizedMessage ?: "Unable to connect"}")
    }
  }

  companion object {
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(18, TimeUnit.SECONDS)
      .writeTimeout(18, TimeUnit.SECONDS)
      .followRedirects(true)
      .build()
  }
}

/**
 * In-memory repository matching prisma/seed.ts defaults (Habib, Shitu, PIN 7042)
 * for offline testing and demo previews without mutating production data.
 */
class DemoHasiBankRepository(
  private val simulateLatencyMs: Long = 220L,
) : HasiBankRepository {
  private val demoPin = "7042"
  private var nextId = 5
  private val users = listOf(
    BankUser(id = "1", name = "Habib"),
    BankUser(id = "2", name = "Shitu"),
  )
  private val transactions = mutableListOf(
    TransactionItem(
      id = "4",
      amount = -1500.0,
      month = "December",
      year = "2026",
      userName = "Habib",
      createdAt = "2026-12-21T10:15:00Z",
    ),
    TransactionItem(
      id = "3",
      amount = 5000.0,
      month = "December",
      year = "2026",
      userName = "Shitu",
      createdAt = "2026-12-10T09:00:00Z",
    ),
    TransactionItem(
      id = "2",
      amount = 7500.0,
      month = "December",
      year = "2026",
      userName = "Habib",
      createdAt = "2026-12-05T14:30:00Z",
    ),
    TransactionItem(
      id = "1",
      amount = 4000.0,
      month = "November",
      year = "2026",
      userName = "Shitu",
      createdAt = "2026-11-12T11:20:00Z",
    ),
  )

  private suspend fun maybeDelay() {
    if (simulateLatencyMs > 0L) delay(simulateLatencyMs)
  }

  override suspend fun checkHealth(): ApiResult<String> {
    maybeDelay()
    return ApiResult.Success("Demo mode ready (PIN: $demoPin)")
  }

  override suspend fun verifyPin(pin: String): ApiResult<String> {
    maybeDelay()
    return if (pin == demoPin) {
      ApiResult.Success("Welcome to Demo Mode!")
    } else {
      ApiResult.Error("Invalid PIN. Demo PIN is $demoPin.", 401)
    }
  }

  override suspend fun initializeUsers(): ApiResult<Unit> {
    return ApiResult.Success(Unit)
  }

  override suspend fun loadSnapshot(): ApiResult<BankSnapshot> {
    maybeDelay()
    val totals = users.map { user ->
      val userTx = transactions.filter { it.userName == user.name }
      UserTotal(
        userName = user.name,
        totalAmount = userTx.sumOf { it.amount },
        depositCount = userTx.size,
      )
    }
    val bankTotal = totals.sumOf { it.totalAmount }
    return ApiResult.Success(
      BankSnapshot(
        userTotals = totals,
        bankTotal = bankTotal,
        transactions = transactions.toList(),
        users = users,
      )
    )
  }

  override suspend fun addDeposit(
    userName: String,
    amount: Double,
    month: String,
    year: String,
  ): ApiResult<TransactionItem> {
    maybeDelay()
    val item = TransactionItem(
      id = (nextId++).toString(),
      amount = kotlin.math.abs(amount),
      month = month,
      year = year,
      userName = userName,
      createdAt = Instant.now().toString(),
    )
    transactions.add(0, item)
    return ApiResult.Success(item)
  }

  override suspend fun addWithdrawal(
    userName: String,
    amount: Double,
    month: String,
    year: String,
  ): ApiResult<TransactionItem> {
    maybeDelay()
    val item = TransactionItem(
      id = (nextId++).toString(),
      amount = -kotlin.math.abs(amount),
      month = month,
      year = year,
      userName = userName,
      createdAt = Instant.now().toString(),
    )
    transactions.add(0, item)
    return ApiResult.Success(item)
  }
}
