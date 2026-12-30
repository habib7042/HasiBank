package com.hashibank.app.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoRepositoryTest {
  @Test
  fun verifyPin_acceptsDefaultAndRejectsWrong() = runTest {
    val repo = DemoHasiBankRepository(simulateLatencyMs = 0L)
    assertTrue(repo.verifyPin("7042") is ApiResult.Success)
    val failure = repo.verifyPin("0000")
    assertTrue(failure is ApiResult.Error)
    assertEquals(401, (failure as ApiResult.Error).statusCode)
  }

  @Test
  fun addDepositAndWithdrawal_updatesBankTotal() = runTest {
    val repo = DemoHasiBankRepository(simulateLatencyMs = 0L)
    val initial = (repo.loadSnapshot() as ApiResult.Success).data.bankTotal

    repo.addDeposit(userName = "Habib", amount = 1000.0, month = "December", year = "2026")
    val afterDeposit = (repo.loadSnapshot() as ApiResult.Success).data.bankTotal
    assertEquals(initial + 1000.0, afterDeposit, 0.0001)

    repo.addWithdrawal(userName = "Shitu", amount = 400.0, month = "December", year = "2026")
    val afterWithdrawal = (repo.loadSnapshot() as ApiResult.Success).data.bankTotal
    assertEquals(initial + 600.0, afterWithdrawal, 0.0001)
  }
}
