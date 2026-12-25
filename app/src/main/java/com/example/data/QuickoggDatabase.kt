package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val oid: String,
    val restaurantId: String,
    val restaurantName: String,
    val itemsJson: String,
    val subtotal: Int,
    val platformFee: Int,
    val deliveryCharge: Int,
    val total: Int,
    val customerName: String,
    val phone: String,
    val busName: String,
    val seat: String,
    val boardingPoint: String,
    val deliveryStop: String,
    val routeId: String,
    val prepMin: Int,
    val travelMin: Int,
    val arriveAtMillis: Long,
    val readyByMillis: Long,
    val notes: String,
    val paymentMethod: String,
    val status: String,
    val createdAtMillis: Long,
)

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC LIMIT 30")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)
}

@Database(entities = [OrderEntity::class], version = 2, exportSchema = false)
abstract class QuickoggDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: QuickoggDatabase? = null

        fun getInstance(context: Context): QuickoggDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuickoggDatabase::class.java,
                    "quickogg_local.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}

class OrderRepository(private val orderDao: OrderDao) {
    val orders: Flow<List<OrderRecord>> = orderDao.observeOrders().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun saveOrder(order: OrderRecord) {
        orderDao.insertOrder(order.toEntity())
    }

    private fun OrderRecord.toEntity(): OrderEntity {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("qty", item.qty)
                    put("price", item.price)
                },
            )
        }
        return OrderEntity(
            oid = oid,
            restaurantId = restaurantId,
            restaurantName = restaurantName,
            itemsJson = array.toString(),
            subtotal = subtotal,
            platformFee = platformFee,
            deliveryCharge = deliveryCharge,
            total = total,
            customerName = customerName,
            phone = phone,
            busName = busName,
            seat = seat,
            boardingPoint = boardingPoint,
            deliveryStop = deliveryStop,
            routeId = routeId,
            prepMin = prepMin,
            travelMin = travelMin,
            arriveAtMillis = arriveAtMillis,
            readyByMillis = readyByMillis,
            notes = notes,
            paymentMethod = paymentMethod,
            status = status,
            createdAtMillis = createdAtMillis,
        )
    }

    private fun OrderEntity.toDomain(): OrderRecord {
        val parsedItems = mutableListOf<OrderItem>()
        runCatching {
            val array = JSONArray(itemsJson)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                parsedItems.add(
                    OrderItem(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        qty = obj.optInt("qty", 1),
                        price = obj.optInt("price", 0),
                    ),
                )
            }
        }
        return OrderRecord(
            oid = oid,
            restaurantId = restaurantId,
            restaurantName = restaurantName,
            items = parsedItems,
            subtotal = subtotal,
            platformFee = platformFee,
            deliveryCharge = deliveryCharge,
            total = total,
            customerName = customerName,
            phone = phone,
            busName = busName,
            seat = seat,
            boardingPoint = boardingPoint,
            deliveryStop = deliveryStop,
            routeId = routeId,
            prepMin = prepMin,
            travelMin = travelMin,
            arriveAtMillis = arriveAtMillis,
            readyByMillis = readyByMillis,
            notes = notes,
            paymentMethod = paymentMethod,
            status = status,
            createdAtMillis = createdAtMillis,
        )
    }
}
