package app.handlingslistan.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "lists")
data class ShoppingListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
    /** Whether the "checked items" section is collapsed. */
    val checkedCollapsed: Boolean = false,
    /** The last sort applied ([SortMode] name), or null when items are in added order. */
    val activeSort: String? = null,
)

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("listId")],
)
data class ItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val name: String,
    val quantity: String? = null,
    val unit: String? = null,
    /** [app.handlingslistan.domain.Category] name. */
    val category: String,
    val checked: Boolean = false,
    /** Position in the list. New items get the highest value; sorting rewrites it. */
    val sortOrder: Long,
    val addedAt: Long,
    val checkedAt: Long? = null,
)

/** Every item name ever added, for suggestions and for remembering a manually chosen type. */
@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val nameKey: String,
    val name: String,
    val category: String?,
    val uses: Int,
    val lastUsed: Long,
)

data class ListSummary(
    @Embedded val list: ShoppingListEntity,
    val total: Int,
    val checkedCount: Int,
)

enum class SortMode { ADDED, TYPE, ALPHABETICAL }
