package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryEntity
import com.example.data.model.InputOrigin
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.ui.theme.CurrencyTextStyle
import com.example.ui.theme.LocalSemanticColors

fun categoryIcon(iconKey: String): ImageVector {
  return when (iconKey) {
    "restaurant" -> Icons.Rounded.Restaurant
    "directions_car" -> Icons.Rounded.DirectionsCar
    "shopping_bag" -> Icons.Rounded.ShoppingBag
    "receipt_long" -> Icons.Rounded.ReceiptLong
    "movie" -> Icons.Rounded.Movie
    "favorite" -> Icons.Rounded.Favorite
    "swap_horiz" -> Icons.Rounded.SwapHoriz
    "payments" -> Icons.Rounded.Payments
    "card_giftcard" -> Icons.Rounded.CardGiftcard
    "storefront" -> Icons.Rounded.Storefront
    "savings" -> Icons.Rounded.Savings
    else -> Icons.Rounded.Category
  }
}

@Composable
fun PeriodSelectorBar(
  year: Int,
  monthZeroIndexed: Int,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, LocalSemanticColors.current.subtleBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      IconButton(
        onClick = onPrevMonth,
        modifier = Modifier.testTag("period_prev_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = "Bulan sebelumnya",
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = CurrencyFormatter.formatMonthYear(year, monthZeroIndexed),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
      IconButton(
        onClick = onNextMonth,
        modifier = Modifier.testTag("period_next_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = "Bulan berikutnya",
          tint = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
fun TransactionRowItem(
  transaction: TransactionEntity,
  category: CategoryEntity,
  hideAmount: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  val isIncome = transaction.transactionType == TransactionType.INCOME
  val catColor = Color(category.colorLong.toInt())

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("transaction_item_card_${transaction.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, semantic.subtleBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(catColor.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = categoryIcon(category.iconKey),
          contentDescription = category.name,
          tint = catColor,
          modifier = Modifier.size(22.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = transaction.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.padding(top = 2.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          // Source pill
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(
                if (transaction.origin == InputOrigin.NOTIFICATION) {
                  semantic.incomeContainer
                } else {
                  MaterialTheme.colorScheme.surfaceVariant
                },
              )
              .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = if (transaction.origin == InputOrigin.NOTIFICATION) {
                Icons.Rounded.NotificationsActive
              } else {
                Icons.Rounded.AccountBalanceWallet
              },
              contentDescription = null,
              tint = if (transaction.origin == InputOrigin.NOTIFICATION) {
                semantic.onIncomeContainer
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              modifier = Modifier.size(11.dp),
            )
            Text(
              text = transaction.sourceApp,
              style = MaterialTheme.typography.labelSmall,
              color = if (transaction.origin == InputOrigin.NOTIFICATION) {
                semantic.onIncomeContainer
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
              maxLines = 1,
            )
          }

          Text(
            text = "• ${CurrencyFormatter.formatTimeOnly(transaction.timestamp)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      Column(horizontalAlignment = Alignment.End) {
        val displayAmount = if (hideAmount) {
          "Rp ••••••"
        } else {
          CurrencyFormatter.formatRupiah(
            amount = if (isIncome) transaction.amount else -transaction.amount,
            showPlusSign = isIncome,
          )
        }
        Text(
          text = displayAmount,
          style = CurrencyTextStyle.copy(fontSize = 14.sp),
          color = if (isIncome) semantic.income else semantic.expense,
          maxLines = 1,
        )
        Spacer(modifier = Modifier.padding(top = 2.dp))
        Text(
          text = category.name,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun OriginDotLegend(
  label: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
