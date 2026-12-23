package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.ui.MainUiState
import com.example.ui.OriginFilter
import com.example.ui.TypeFilter
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.CurrencyTextStyle
import com.example.ui.theme.LocalSemanticColors

@Composable
fun HistoryScreen(
  uiState: MainUiState,
  onSearchChange: (String) -> Unit,
  onTypeFilterChange: (TypeFilter) -> Unit,
  onOriginFilterChange: (OriginFilter) -> Unit,
  onTransactionClick: (TransactionEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  val filtered = uiState.filteredHistory
  val grouped = remember(filtered) {
    filtered.groupBy { CurrencyFormatter.formatRelativeDayLabel(it.timestamp) }
  }
  val filteredIncome = remember(filtered) {
    filtered.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount }
  }
  val filteredExpense = remember(filtered) {
    filtered.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Riwayat Transaksi",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )

        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchChange,
          placeholder = { Text("Cari merchant, kategori, atau sumber...") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchChange("") },
                modifier = Modifier.testTag("history_clear_search_button"),
              ) {
                Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = semantic.subtleBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("history_search_input"),
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          TypeFilter.entries.forEach { filter ->
            FilterChip(
              selected = uiState.typeFilter == filter,
              onClick = { onTypeFilterChange(filter) },
              label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.testTag("filter_type_${filter.name.lowercase()}"),
            )
          }
          OriginFilter.entries.forEach { origin ->
            if (origin != OriginFilter.ALL) {
              FilterChip(
                selected = uiState.originFilter == origin,
                onClick = {
                  onOriginFilterChange(
                    if (uiState.originFilter == origin) OriginFilter.ALL else origin,
                  )
                },
                label = { Text(origin.label, style = MaterialTheme.typography.labelMedium) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("filter_origin_${origin.name.lowercase()}"),
              )
            }
          }
        }

        // Summary strip for active filters
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, semantic.subtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${filtered.size} transaksi",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = if (uiState.preferences.hideBalance) "+•••" else "+${CurrencyFormatter.formatCompactRupiah(filteredIncome)}",
                style = CurrencyTextStyle.copy(fontSize = 12.sp),
                color = semantic.income,
              )
              Text(
                text = if (uiState.preferences.hideBalance) "-•••" else "-${CurrencyFormatter.formatCompactRupiah(filteredExpense)}",
                style = CurrencyTextStyle.copy(fontSize = 12.sp),
                color = semantic.expense,
              )
            }
          }
        }
      }

      if (grouped.isEmpty()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(36.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Rounded.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(56.dp),
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Tidak ada transaksi yang cocok",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Coba ubah kata kunci pencarian atau reset filter di atas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          grouped.forEach { (label, txList) ->
            item(key = "h_hdr_$label") {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp, start = 2.dp),
              )
            }
            items(txList, key = { it.id }) { tx ->
              TransactionRowItem(
                transaction = tx,
                category = uiState.categoryById(tx.categoryId),
                hideAmount = uiState.preferences.hideBalance,
                onClick = { onTransactionClick(tx) },
              )
            }
          }
        }
      }
    }
  }
}
