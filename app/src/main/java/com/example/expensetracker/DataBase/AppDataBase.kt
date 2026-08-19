package com.example.expensetracker.DataBase

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.expensetracker.Dao.TransactionDao
import com.example.expensetracker.data.transaction

@Database(entities = [transaction::class], version = 1, exportSchema = false)
abstract class AppDataBase: RoomDatabase() {

    abstract fun transactionDao() : TransactionDao

    companion object{
        @Volatile
        private var INSTANCE: AppDataBase? = null

        fun getDataBase(context: Context): AppDataBase{
            return INSTANCE ?: synchronized(this){
                val instance  = Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "app_database"
                ).build()
                INSTANCE = instance
                instance
                
            }
        }
    }


}