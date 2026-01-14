package com.ojijo.quickpay.ui.screens.payment

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// ------------------- ENTITY -------------------
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val phoneNumber: String,
    val amount: Double,
    val status: String, // "processing", "success", "failed"
    val timestamp: Long
)

// ------------------- DAO -------------------
@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): StateFlow<List<Transaction>>
}

// ------------------- DATABASE -------------------
@Database(entities = [Transaction::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}

// ------------------- DATABASE SINGLETON -------------------
object DatabaseModule {
    private var db: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return db ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "quickpay_db"
            ).build()
            db = instance
            instance
        }
    }
}

// ------------------- VIEWMODEL -------------------
class TransactionViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao = DatabaseModule.getDatabase(application).transactionDao()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> get() = _transactions

    init {
        viewModelScope.launch {
            try {
                dao.getAllTransactions().collectLatest { list ->
                    _transactions.value = list
                }
            } catch (_: Exception) {}
        }
    }

    fun addTransaction(transaction: Transaction) {
        viewModelScope.launch {
            dao.insertTransaction(transaction)
        }
    }
}

// ------------------- PAYMENT SCREEN -------------------
@Composable
fun PaymentScreen(
    viewModel: TransactionViewModel = viewModel(),
    onPaymentProcessed: (success: Boolean) -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Enter Payment Details", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Amount") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val amount = amountText.toDoubleOrNull()
                if (phone.isNotBlank() && amount != null) {
                    // Save as processing first
                    viewModel.addTransaction(
                        Transaction(
                            phoneNumber = phone,
                            amount = amount,
                            status = "processing",
                            timestamp = System.currentTimeMillis()
                        )
                    )

                    // Simulate payment success/failure
                    val success = true // replace with actual API logic

                    // Save transaction as success/failed
                    viewModel.addTransaction(
                        Transaction(
                            phoneNumber = phone,
                            amount = amount,
                            status = if (success) "success" else "failed",
                            timestamp = System.currentTimeMillis()
                        )
                    )

                    // Navigate or update UI via callback
                    onPaymentProcessed(success)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = phone.isNotBlank() && amountText.isNotBlank()
        ) {
            Text("Pay Now")
        }
    }
}
