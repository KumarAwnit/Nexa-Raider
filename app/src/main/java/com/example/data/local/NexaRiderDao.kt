package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NexaRiderDao {

    // User Operations
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUser(userId: String = "usr_default_001"): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("UPDATE users SET walletBalance = walletBalance + :amount WHERE id = :userId")
    suspend fun topUpWallet(userId: String = "usr_default_001", amount: Double)

    @Query("UPDATE users SET walletBalance = walletBalance - :amount WHERE id = :userId AND walletBalance >= :amount")
    suspend fun deductWallet(userId: String = "usr_default_001", amount: Double): Int

    // Driver Operations
    @Query("SELECT * FROM drivers WHERE id = :driverId")
    fun getDriver(driverId: String = "drv_001"): Flow<DriverEntity?>

    @Query("SELECT * FROM drivers")
    fun getAllDrivers(): Flow<List<DriverEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverEntity)

    @Query("UPDATE drivers SET status = :status WHERE id = :driverId")
    suspend fun updateDriverStatus(driverId: String, status: DriverStatus)

    @Query("UPDATE drivers SET totalEarnings = totalEarnings + :amount, totalTrips = totalTrips + 1 WHERE id = :driverId")
    suspend fun addDriverEarnings(driverId: String, amount: Double)

    // Ride Operations
    @Query("SELECT * FROM rides ORDER BY timestamp DESC")
    fun getAllRides(): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE userId = :userId ORDER BY timestamp DESC")
    fun getUserRides(userId: String = "usr_default_001"): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE status IN ('REQUESTED', 'ACCEPTED', 'DRIVER_ARRIVING', 'IN_PROGRESS') ORDER BY timestamp DESC LIMIT 1")
    fun getActiveRide(): Flow<RideEntity?>

    @Query("SELECT * FROM rides WHERE status = 'REQUESTED' ORDER BY timestamp DESC")
    fun getPendingRideRequests(): Flow<List<RideEntity>>

    @Query("SELECT * FROM rides WHERE id = :rideId")
    suspend fun getRideById(rideId: String): RideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRide(ride: RideEntity)

    @Query("UPDATE rides SET status = :status WHERE id = :rideId")
    suspend fun updateRideStatus(rideId: String, status: RideStatus)

    @Query("UPDATE rides SET userRating = :rating, userFeedback = :feedback WHERE id = :rideId")
    suspend fun rateRide(rideId: String, rating: Int, feedback: String)

    // Payment Operations
    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    fun getAllPayments(): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)
}
