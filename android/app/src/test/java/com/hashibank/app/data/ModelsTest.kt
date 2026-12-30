package com.hashibank.app.data

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {
  private val json = Json { ignoreUnknownKeys = true }

  @Test
  fun depositsResponse_acceptsNumericAndStringIds() {
    val payload = """
      {
        "success": true,
        "deposits": [
          { "id": 12, "amount": 5000, "month": "December", "year": "2026", "userName": "Habib", "createdAt": "2026-12-01T10:00:00Z" },
          { "id": "13", "amount": -1200.5, "month": "December", "year": "2026", "userName": "Shitu", "createdAt": "2026-12-02T10:00:00Z" }
        ]
      }
    """.trimIndent()

    val parsed = json.decodeFromString<DepositsResponse>(payload)
    assertTrue(parsed.success)
    assertEquals(2, parsed.deposits.size)
    assertEquals("12", parsed.deposits[0].id)
    assertTrue(parsed.deposits[0].isDeposit)
    assertEquals("13", parsed.deposits[1].id)
    assertTrue(parsed.deposits[1].isWithdrawal)
  }

  @Test
  fun totalsResponse_parsesBankAndUserTotals() {
    val payload = """
      {
        "success": true,
        "userTotals": [
          { "userName": "Habib", "totalAmount": 6000.0, "depositCount": 2 },
          { "userName": "Shitu", "totalAmount": 9000.5, "depositCount": 3 }
        ],
        "bankTotal": 15000.5,
        "totalUsers": 2
      }
    """.trimIndent()

    val parsed = json.decodeFromString<TotalsResponse>(payload)
    assertEquals(15000.5, parsed.bankTotal, 0.0001)
    assertEquals(2, parsed.userTotals.size)
    assertEquals("Habib", parsed.userTotals[0].userName)
  }

  @Test
  fun usersResponse_acceptsIntegerId() {
    val payload = """{"success":true,"users":[{"id":1,"name":"Habib"},{"id":2,"name":"Shitu"}]}"""
    val parsed = json.decodeFromString<UsersResponse>(payload)
    assertEquals("1", parsed.users[0].id)
    assertEquals("Shitu", parsed.users[1].name)
  }
}
