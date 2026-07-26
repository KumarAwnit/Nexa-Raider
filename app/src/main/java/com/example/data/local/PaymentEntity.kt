package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val rideId: String? = null,
    val amount: Double,
    val paymentMethod: String = "Nexa Wallet",
    val type: String = "RIDE_PAYMENT", // RIDE_PAYMENT, WALLET_TOPUP
    val status: String = "COMPLETED",
    val timestamp: Long = System.currentTimeMillis()
)
