package app.handlingslistan.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {
    @Query(
        """
        SELECT lists.*,
            (SELECT COUNT(*) FROM items WHERE items.listId = lists.id) AS total,
            (SELECT COUNT(*) FROM items WHERE items.listId = lists.id AND items.checked = 1) AS checkedCount
        FROM lists ORDER BY createdAt ASC
        """,
    )
    fun observeListSummaries(): Flow<List<ListSummary>>

    @Query("SELECT * FROM lists WHERE id = :id")
    fun observeList(id: Long): Flow<ShoppingListEntity?>

    @Query("SELECT * FROM lists WHERE id = :id")
    suspend fun getList(id: Long): ShoppingListEntity?

    @Insert
    suspend fun insertList(list: ShoppingListEntity): Long

    @Query("UPDATE lists SET name = :name WHERE id = :id")
    suspend fun renameList(id: Long, name: String)

    @Query("UPDATE lists SET checkedCollapsed = :collapsed WHERE id = :id")
    suspend fun setCheckedCollapsed(id: Long, collapsed: Boolean)

    @Query("UPDATE lists SET activeSort = :sort WHERE id = :id")
    suspend fun setActiveSort(id: Long, sort: String?)

    @Query("DELETE FROM lists WHERE id = :id")
    suspend fun deleteList(id: Long)

    @Query("SELECT * FROM items WHERE listId = :listId")
    fun observeItems(listId: Long): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE listId = :listId")
    suspend fun getItems(listId: Long): List<ItemEntity>

    @Query("SELECT MAX(sortOrder) FROM items WHERE listId = :listId")
    suspend fun maxSortOrder(listId: Long): Long?

    @Insert
    suspend fun insertItem(item: ItemEntity): Long

    @Update
    suspend fun updateItem(item: ItemEntity)

    @Update
    suspend fun updateItems(items: List<ItemEntity>)

    @Query("UPDATE items SET checked = :checked, checkedAt = :checkedAt WHERE id = :id")
    suspend fun setChecked(id: Long, checked: Boolean, checkedAt: Long?)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteItem(id: Long)

    @Query("DELETE FROM items WHERE listId = :listId")
    suspend fun deleteItemsOfList(listId: Long)

    @Query("DELETE FROM items WHERE listId = :listId AND checked = 1")
    suspend fun deleteChecked(listId: Long)

    @Query("SELECT * FROM history")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE nameKey = :key")
    suspend fun getHistory(key: String): HistoryEntity?

    @Upsert
    suspend fun upsertHistory(history: HistoryEntity)
}
