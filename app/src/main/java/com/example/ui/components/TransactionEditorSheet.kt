package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryEntity
import com.example.data.model.FinancialAppRegistry
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.ui.theme.CurrencyTextStyle
import com.example.ui.theme.LocalSemanticColors
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
  existing: TransactionEntity? = null,
  categories: List<CategoryEntity>,
  onDismiss: () -> Unit,
  onSave: (
    type: TransactionType,
    amount: Long,
    title: String,
    note: String,
    categoryId: String,
    sourceApp: String,
    timestamp: Long,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val semantic = LocalSemanticColors.current

  var selectedType by remember {
    mutableStateOf(existing?.transactionType ?: TransactionType.EXPENSE)
  }
  var amountText by remember {
    mutableStateOf(
      if (existing != null) CurrencyFormatter.formatThousandsInput(existing.amount.toString()) else "",
    )
  }
  var title by remember { mutableStateOf(existing?.title.orEmpty()) }
  var note by remember { mutableStateOf(existing?.note.orEmpty()) }
  var sourceApp by remember { mutableStateOf(existing?.sourceApp ?: "Tunai") }
  var selectedTimestamp by remember {
    mutableLongStateOf(existing?.timestamp ?: System.currentTimeMillis())
  }
  var selectedCategoryId by remember {
    mutableStateOf(
      existing?.categoryId
        ?: if (selectedType == TransactionType.EXPENSE) "food" else "salary",
    )
  }
  var amountError by remember { mutableStateOf<String?>(null) }
  var titleError by remember { mutableStateOf<String?>(null) }
  var showDatePicker by remember { mutableStateOf(false) }

  val filteredCategories = remember(categories, selectedType) {
    categories.filter { it.type == selectedType.name || it.type == "BOTH" }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .navigationBarsPadding()
        .imePadding(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = if (existing == null) "Catat Transaksi Tunai" else "Ubah Transaksi",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("editor_close_button"),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Tutup form")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Income / Expense Segmented Toggle
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        TypeToggleButton(
          label = "Pengeluaran",
          isSelected = selectedType == TransactionType.EXPENSE,
          activeColor = semantic.expense,
          isExpense = true,
          onClick = {
            selectedType = TransactionType.EXPENSE
            if (filteredCategories.none { it.id == selectedCategoryId }) {
              selectedCategoryId = "food"
            }
          },
          modifier = Modifier
            .weight(1f)
            .testTag("toggle_expense_button"),
        )
        TypeToggleButton(
          label = "Pemasukan",
          isSelected = selectedType == TransactionType.INCOME,
          activeColor = semantic.income,
          isExpense = false,
          onClick = {
            selectedType = TransactionType.INCOME
            selectedCategoryId = "salary"
          },
          modifier = Modifier
            .weight(1f)
            .testTag("toggle_income_button"),
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Amount Field
      OutlinedTextField(
        value = amountText,
        onValueChange = { raw ->
          amountText = CurrencyFormatter.formatThousandsInput(raw)
          amountError = null
        },
        label = { Text("Nominal (Rupiah)") },
        prefix = {
          Text(
            text = "Rp ",
            style = CurrencyTextStyle.copy(fontSize = 20.sp),
            color = if (selectedType == TransactionType.EXPENSE) semantic.expense else semantic.income,
          )
        },
        placeholder = { Text("0") },
        textStyle = CurrencyTextStyle.copy(
          fontSize = 22.sp,
          color = MaterialTheme.colorScheme.onSurface,
        ),
        isError = amountError != null,
        supportingText = amountError?.let { msg -> { Text(msg) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("amount_input_field"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Quick Cash Preset Chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val presets = listOf(10_000L to "+10rb", 20_000L to "+20rb", 50_000L to "+50rb", 100_000L to "+100rb")
        presets.forEach { (value, label) ->
          FilterChip(
            selected = false,
            onClick = {
              val current = CurrencyFormatter.parseAmountInput(amountText)
              amountText = CurrencyFormatter.formatThousandsInput((current + value).toString())
              amountError = null
            },
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("quick_amount_$value"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          titleError = null
        },
        label = { Text("Keterangan / Merchant") },
        placeholder = { Text(if (selectedType == TransactionType.EXPENSE) "Mis. Makan siang warung" else "Mis. Terima bayaran proyek") },
        isError = titleError != null,
        supportingText = titleError?.let { msg -> { Text(msg) } },
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("title_input_field"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Date Picker Row
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { showDatePicker = true }
          .testTag("date_picker_trigger"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, semantic.subtleBorder),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.CalendarToday,
            contentDescription = "Pilih tanggal",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text("Tanggal Transaksi", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(CurrencyFormatter.formatDateTime(selectedTimestamp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
          }
          Text("Ubah", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Kategori",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        filteredCategories.forEach { category ->
          val selected = category.id == selectedCategoryId
          val catColor = Color(category.colorLong.toInt())
          FilterChip(
            selected = selected,
            onClick = { selectedCategoryId = category.id },
            leadingIcon = {
              Icon(
                imageVector = categoryIcon(category.iconKey),
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else catColor,
                modifier = Modifier.size(16.dp),
              )
            },
            label = { Text(category.name, style = MaterialTheme.typography.labelMedium) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("category_chip_${category.id}"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Metode / Sumber Dana",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FinancialAppRegistry.manualSourceOptions.forEach { option ->
          val selected = sourceApp == option
          FilterChip(
            selected = selected,
            onClick = { sourceApp = option },
            label = { Text(option, style = MaterialTheme.typography.labelMedium) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ),
            shape = RoundedCornerShape(12.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Catatan tambahan (opsional)") },
        shape = RoundedCornerShape(16.dp),
        maxLines = 2,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("note_input_field"),
      )

      Spacer(modifier = Modifier.height(20.dp))

      Button(
        onClick = {
          val parsedAmount = CurrencyFormatter.parseAmountInput(amountText)
          var hasError = false
          if (parsedAmount <= 0L) {
            amountError = "Masukkan nominal lebih dari Rp 0"
            hasError = true
          }
          if (title.trim().isEmpty()) {
            titleError = "Masukkan keterangan transaksi"
            hasError = true
          }
          if (!hasError) {
            onSave(selectedType, parsedAmount, title.trim(), note.trim(), selectedCategoryId, sourceApp, selectedTimestamp)
          }
        },
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (selectedType == TransactionType.EXPENSE) semantic.expense else semantic.income,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_transaction_button"),
      ) {
        Text(
          text = if (existing == null) "Simpan Transaksi" else "Simpan Perubahan",
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
        )
      }

      Spacer(modifier = Modifier.height(20.dp))
    }
  }

  if (showDatePicker) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedTimestamp)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { picked ->
              val oldCal = Calendar.getInstance().apply { timeInMillis = selectedTimestamp }
              val newCal = Calendar.getInstance().apply {
                timeInMillis = picked
                set(Calendar.HOUR_OF_DAY, oldCal.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, oldCal.get(Calendar.MINUTE))
              }
              selectedTimestamp = newCal.timeInMillis
            }
            showDatePicker = false
          },
        ) {
          Text("Pilih")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}

@Composable
private fun TypeToggleButton(
  label: String,
  isSelected: Boolean,
  activeColor: Color,
  isExpense: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(12.dp),
    color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
    tonalElevation = if (isSelected) 2.dp else 0.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = if (isExpense) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
        contentDescription = null,
        tint = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
