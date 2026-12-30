package com.hashibank.app.data

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive

/**
 * Prisma returns integer IDs while the web frontend types them as strings.
 * This serializer accepts either JSON numbers or strings without failing.
 */
object FlexibleIdSerializer : KSerializer<String> {
  override val descriptor: SerialDescriptor =
    PrimitiveSerialDescriptor("FlexibleId", PrimitiveKind.STRING)

  override fun serialize(encoder: Encoder, value: String) {
    encoder.encodeString(value)
  }

  override fun deserialize(decoder: Decoder): String {
    return if (decoder is JsonDecoder) {
      val element = decoder.decodeJsonElement()
      if (element is JsonPrimitive) element.content else element.toString()
    } else {
      decoder.decodeString()
    }
  }
}

@Serializable
data class ApiErrorResponse(
  val error: String? = null,
  val message: String? = null,
)

@Serializable
data class PinVerifyRequest(val pin: String)

@Serializable
data class PinVerifyResponse(
  val success: Boolean = false,
  val message: String? = null,
  val error: String? = null,
)

@Serializable
data class HealthResponse(val message: String? = null)

@Serializable
data class InitResponse(
  val success: Boolean = false,
  val message: String? = null,
  val users: List<String> = emptyList(),
)

@Serializable
data class BankUser(
  @Serializable(with = FlexibleIdSerializer::class)
  val id: String,
  val name: String,
)

@Serializable
data class UsersResponse(
  val success: Boolean = false,
  val users: List<BankUser> = emptyList(),
)

@Serializable
data class UserTotal(
  val userName: String,
  val totalAmount: Double,
  val depositCount: Int,
)

@Serializable
data class TotalsResponse(
  val success: Boolean = false,
  val userTotals: List<UserTotal> = emptyList(),
  val bankTotal: Double = 0.0,
  val totalUsers: Int = 0,
)

@Serializable
data class TransactionItem(
  @Serializable(with = FlexibleIdSerializer::class)
  val id: String,
  val amount: Double,
  val month: String,
  val year: String,
  val userName: String,
  val createdAt: String = "",
) {
  val isDeposit: Boolean get() = amount >= 0.0
  val isWithdrawal: Boolean get() = amount < 0.0
}

@Serializable
data class DepositsResponse(
  val success: Boolean = false,
  val deposits: List<TransactionItem> = emptyList(),
)

@Serializable
data class TransactionRequest(
  val userName: String,
  val amount: String,
  val month: String,
  val year: String,
)

@Serializable
data class DepositMutationResponse(
  val success: Boolean = false,
  val message: String? = null,
  val error: String? = null,
  val deposit: TransactionItem? = null,
)

@Serializable
data class WithdrawalMutationResponse(
  val success: Boolean = false,
  val message: String? = null,
  val error: String? = null,
  val withdrawal: TransactionItem? = null,
)

data class BankSnapshot(
  val userTotals: List<UserTotal>,
  val bankTotal: Double,
  val transactions: List<TransactionItem>,
  val users: List<BankUser>,
)

sealed class ApiResult<out T> {
  data class Success<T>(val data: T) : ApiResult<T>()
  data class Error(val message: String, val statusCode: Int? = null) : ApiResult<Nothing>()
}
