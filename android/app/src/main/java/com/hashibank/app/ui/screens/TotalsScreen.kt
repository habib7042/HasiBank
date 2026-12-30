package com.hashibank.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hashibank.app.R
import com.hashibank.app.data.BankUser
import com.hashibank.app.data.CurrencyFormatter
import com.hashibank.app.data.TransactionItem
import com.hashibank.app.data.UserTotal
import com.hashibank.app.ui.TransactionTypeFilter
import com.hashibank.app.ui.theme.Blue600
import com.hashibank.app.ui.theme.Cyan50
import com.hashibank.app.ui.theme.Cyan500
import com.hashibank.app.ui.theme.Cyan600
import com.hashibank.app.ui.theme.Cyan700
import com.hashibank.app.ui.theme.Emerald50
import com.hashibank.app.ui.theme.Emerald600
import com.hashibank.app.ui.theme.PureWhite
import com.hashibank.app.ui.theme.Red500
import com.hashibank.app.ui.theme.Rose50
import com.hashibank.app.ui.theme.Rose600
import com.hashibank.app.ui.theme.Slate100
import com.hashibank.app.ui.theme.Slate200
import com.hashibank.app.ui.theme.Slate500
import com.hashibank.app.ui.theme.Slate600
import com.hashibank.app.ui.theme.Slate900
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TotalsScreen(
  bankTotal: Double,
  userTotals: List<UserTotal>,
  users: List<BankUser>,
  transactions: List<TransactionItem>,
  typeFilter: TransactionTypeFilter,
  userFilter: String?,
  isRefreshing: Boolean,
  dataError: String?,
  isDemoMode: Boolean,
  selectedTransaction: TransactionItem?,
  onTypeFilterChange: (TransactionTypeFilter) -> Unit,
  onUserFilterChange: (String?) -> Unit,
  onSelectTransaction: (TransactionItem?) -> Unit,
  onRefresh: () -> Unit,
) {
  val filteredTransactions = transactions.filter { tx ->
    val matchesType = when (typeFilter) {
      TransactionTypeFilter.ALL -> true
      TransactionTypeFilter.DEPOSITS -> tx.isDeposit
      TransactionTypeFilter.WITHDRAWALS -> tx.isWithdrawal
    }
    val matchesUser = userFilter == null || tx.userName == userFilter
    matchesType && matchesUser
  }

  val positiveSum = userTotals.filter { it.totalAmount > 0.0 }.sumOf { it.totalAmount }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (isDemoMode) {
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Cyan50,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Cyan500.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              painter = painterResource(R.drawable.ic_cloud),
              contentDescription = null,
              tint = Cyan700,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Offline Demo Mode active — changes stay on this device.",
              style = MaterialTheme.typography.bodyMedium,
              color = Cyan700,
              fontWeight = FontWeight.Medium,
            )
          }
        }
      }
    }

    if (dataError != null) {
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Rose50,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Red500.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = dataError,
              style = MaterialTheme.typography.bodyMedium,
              color = Rose600,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = onRefresh,
              colors = ButtonDefaults.buttonColors(containerColor = Rose600),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            ) {
              Text("Retry", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }

    // Bank Total Hero Card
    item {
      val heroColors = if (bankTotal >= 0.0) {
        listOf(Cyan500, Cyan600, Blue600)
      } else {
        listOf(Rose600, Red500, Rose600)
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(Brush.linearGradient(colors = heroColors))
          .padding(22.dp)
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "BANK TOTAL",
              style = MaterialTheme.typography.labelMedium,
              color = PureWhite.copy(alpha = 0.85f),
              letterSpacing = 1.2.sp,
              fontWeight = FontWeight.SemiBold,
            )
            Surface(
              shape = RoundedCornerShape(50),
              color = PureWhite.copy(alpha = 0.2f),
            ) {
              Text(
                text = if (bankTotal >= 0.0) "Total Savings" else "Total Debt",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = CurrencyFormatter.formatBalance(bankTotal, includeDebtSuffix = false),
            style = MaterialTheme.typography.displaySmall,
            color = PureWhite,
            fontSize = 36.sp,
          )

          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            HeroStatPill(
              label = "Members",
              value = userTotals.size.toString(),
              modifier = Modifier.weight(1f),
            )
            HeroStatPill(
              label = "Transactions",
              value = transactions.size.toString(),
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }

    // Member balances section
    item {
      Text(
        text = "Member Balances",
        style = MaterialTheme.typography.titleMedium,
        color = Slate900,
        modifier = Modifier.padding(top = 4.dp),
      )
    }

    if (userTotals.isEmpty() && !isRefreshing) {
      item {
        EmptyStateCard(
          title = "No member balances yet",
          subtitle = "Pull refresh or make a deposit to get started.",
        )
      }
    } else {
      items(userTotals, key = { it.userName }) { member ->
        val share = if (positiveSum > 0.0 && member.totalAmount > 0.0) {
          (member.totalAmount / positiveSum).toFloat().coerceIn(0f, 1f)
        } else {
          0f
        }
        MemberBalanceCard(member = member, shareFraction = share)
      }
    }

    // Recent transactions header + filter chips
    item {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleMedium,
            color = Slate900,
          )
          Text(
            text = "${filteredTransactions.size} shown",
            style = MaterialTheme.typography.labelMedium,
            color = Slate500,
          )
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TransactionTypeFilter.entries.forEach { filter ->
            FilterChip(
              selected = typeFilter == filter,
              onClick = { onTypeFilterChange(filter) },
              label = { Text(filter.label) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Cyan600,
                selectedLabelColor = PureWhite,
                containerColor = PureWhite,
                labelColor = Slate600,
              ),
            )
          }
          if (users.isNotEmpty()) {
            users.forEach { user ->
              val selected = userFilter == user.name
              FilterChip(
                selected = selected,
                onClick = { onUserFilterChange(if (selected) null else user.name) },
                label = { Text(user.name) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Blue600,
                  selectedLabelColor = PureWhite,
                  containerColor = PureWhite,
                  labelColor = Slate600,
                ),
              )
            }
          }
        }
      }
    }

    if (filteredTransactions.isEmpty()) {
      item {
        EmptyStateCard(
          title = if (transactions.isEmpty()) "No transactions yet" else "No matching transactions",
          subtitle = if (transactions.isEmpty()) {
            "Tap Deposit below to add your first entry."
          } else {
            "Try clearing one of the filters above."
          },
        )
      }
    } else {
      items(filteredTransactions, key = { it.id + "_" + it.createdAt }) { tx ->
        TransactionRowCard(
          transaction = tx,
          onClick = { onSelectTransaction(tx) },
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  if (selectedTransaction != null) {
    ModalBottomSheet(
      onDismissRequest = { onSelectTransaction(null) },
      containerColor = PureWhite,
    ) {
      TransactionDetailSheet(
        transaction = selectedTransaction,
        onClose = { onSelectTransaction(null) },
      )
    }
  }
}

@Composable
private fun HeroStatPill(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(PureWhite.copy(alpha = 0.16f))
      .padding(horizontal = 14.dp, vertical = 10.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = PureWhite.copy(alpha = 0.8f),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      color = PureWhite,
    )
  }
}

@Composable
private fun MemberBalanceCard(
  member: UserTotal,
  shareFraction: Float,
) {
  val isNegative = member.totalAmount < 0.0
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    shadowElevation = 2.dp,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, Slate200, RoundedCornerShape(18.dp)),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(
                if (isNegative) Rose50 else Cyan50
              ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = member.userName.take(1).uppercase(),
              style = MaterialTheme.typography.titleMedium,
              color = if (isNegative) Rose600 else Cyan700,
              fontWeight = FontWeight.Bold,
            )
          }
          Column {
            Text(
              text = member.userName,
              style = MaterialTheme.typography.titleMedium,
              color = Slate900,
            )
            Text(
              text = "${member.depositCount} transaction${if (member.depositCount == 1) "" else "s"}",
              style = MaterialTheme.typography.bodyMedium,
              color = Slate500,
            )
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = CurrencyFormatter.formatBalance(member.totalAmount, includeDebtSuffix = false),
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            color = if (isNegative) Rose600 else Slate900,
          )
          if (isNegative) {
            Text(
              text = "Debt",
              style = MaterialTheme.typography.labelSmall,
              color = Rose600,
              fontWeight = FontWeight.SemiBold,
            )
          } else if (shareFraction > 0f) {
            Text(
              text = "${(shareFraction * 100).toInt()}% of pool",
              style = MaterialTheme.typography.labelSmall,
              color = Cyan700,
            )
          }
        }
      }

      if (!isNegative && shareFraction > 0f) {
        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
          progress = { shareFraction },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50)),
          color = Cyan600,
          trackColor = Slate100,
          strokeCap = StrokeCap.Round,
        )
      }
    }
  }
}

@Composable
private fun TransactionRowCard(
  transaction: TransactionItem,
  onClick: () -> Unit,
) {
  val isDeposit = transaction.isDeposit
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PureWhite,
    shadowElevation = 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, Slate200.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(if (isDeposit) Emerald50 else Rose50),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          painter = painterResource(if (isDeposit) R.drawable.ic_deposit else R.drawable.ic_withdraw),
          contentDescription = if (isDeposit) "Deposit" else "Withdrawal",
          tint = if (isDeposit) Emerald600 else Rose600,
          modifier = Modifier.size(20.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = transaction.userName,
          style = MaterialTheme.typography.titleMedium,
          color = Slate900,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${transaction.month} ${transaction.year}",
          style = MaterialTheme.typography.bodyMedium,
          color = Slate500,
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = CurrencyFormatter.formatSignedTransaction(transaction.amount),
          style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
          color = if (isDeposit) Emerald600 else Rose600,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = CurrencyFormatter.formatIsoDate(transaction.createdAt),
          style = MaterialTheme.typography.labelSmall,
          color = Slate500,
        )
      }
    }
  }
}

@Composable
private fun EmptyStateCard(
  title: String,
  subtitle: String,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = PureWhite,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, Slate200, RoundedCornerShape(18.dp)),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 28.dp, horizontal = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = Slate900,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = Slate500,
      )
    }
  }
}

@Composable
private fun TransactionDetailSheet(
  transaction: TransactionItem,
  onClose: () -> Unit,
) {
  val isDeposit = transaction.isDeposit
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp)
      .padding(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(if (isDeposit) Emerald50 else Rose50),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          painter = painterResource(if (isDeposit) R.drawable.ic_deposit else R.drawable.ic_withdraw),
          contentDescription = null,
          tint = if (isDeposit) Emerald600 else Rose600,
          modifier = Modifier.size(22.dp),
        )
      }
      Column {
        Text(
          text = if (isDeposit) "Deposit Details" else "Withdrawal Details",
          style = MaterialTheme.typography.titleLarge,
          color = Slate900,
        )
        Text(
          text = CurrencyFormatter.formatBalance(abs(transaction.amount)),
          style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
          color = if (isDeposit) Emerald600 else Rose600,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    HorizontalDivider(color = Slate200)

    DetailRow(label = "Member", value = transaction.userName)
    DetailRow(label = "Type", value = if (isDeposit) "Deposit" else "Withdrawal")
    DetailRow(label = "Period", value = "${transaction.month} ${transaction.year}")
    DetailRow(label = "Recorded Date", value = CurrencyFormatter.formatIsoDate(transaction.createdAt))
    DetailRow(label = "Reference ID", value = "#${transaction.id}")

    Spacer(modifier = Modifier.height(6.dp))

    Button(
      onClick = onClose,
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp),
      shape = RoundedCornerShape(14.dp),
      colors = ButtonDefaults.buttonColors(containerColor = Cyan600),
    ) {
      Text("Done", style = MaterialTheme.typography.labelLarge)
    }
  }
}

@Composable
private fun DetailRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = label, style = MaterialTheme.typography.bodyMedium, color = Slate500)
    Text(text = value, style = MaterialTheme.typography.bodyLarge, color = Slate900, fontWeight = FontWeight.Medium)
  }
}
