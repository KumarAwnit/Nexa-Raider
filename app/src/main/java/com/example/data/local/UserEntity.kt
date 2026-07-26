package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class UserRole {
    USER,
    DRIVER,
    ADMIN
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = "usr_default_001",
    val name: String = "Awnit Sharma",
    val email: String = "awnitkumarjkiapt14@gmail.com",
    val phone: String = "+91 98765 43210",
    val role: UserRole = UserRole.ADMIN,
    val walletBalance: Double = 250.00,
    val rating: Double = 4.95,
    val homeAddress: String = "742 Tech Park Blvd, Cyber Hub",
    val workAddress: String = "Nexa Command HQ, Suite 100",
    val emergencyContact: String = "+91 91100 00000",
    val preferredVehicleTier: String = "Comfort"
)
