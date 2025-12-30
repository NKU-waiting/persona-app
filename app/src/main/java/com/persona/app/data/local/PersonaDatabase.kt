package com.persona.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.persona.app.data.model.Message
import com.persona.app.data.model.Persona
import com.persona.app.data.model.Post

@Database(
    entities = [Persona::class, Post::class, Message::class, com.persona.app.data.model.User::class],
    version = 5,  // 更新版本号（添加多用户支持）
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PersonaDatabase : RoomDatabase() {
    abstract fun personaDao(): PersonaDao
    abstract fun userDao(): com.persona.app.data.local.UserDao

    companion object {
        private val instances = mutableMapOf<String, PersonaDatabase>()
        
        @Volatile
        private var userDatabase: PersonaDatabase? = null
        
        @Volatile
        private var sharedDatabase: PersonaDatabase? = null

        /**
         * 获取指定用户的数据库实例
         * 每个用户有独立的数据库文件，实现数据隔离
         */
        fun getDatabase(context: Context, userId: String): PersonaDatabase {
            return instances.getOrPut(userId) {
                synchronized(this) {
                    Room.databaseBuilder(
                        context.applicationContext,
                        PersonaDatabase::class.java,
                        "persona_database_$userId"
                    )
                        .fallbackToDestructiveMigration()
                        .build()
                }
            }
        }
        
        /**
         * 获取用户管理数据库
         * 存储所有用户的信息
         */
        fun getUserDatabase(context: Context): PersonaDatabase {
            return userDatabase ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PersonaDatabase::class.java,
                    "persona_users_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                userDatabase = instance
                instance
            }
        }
        
        /**
         * 获取共享数据库
         * 存储所有用户共享的 Persona 和 Post（如初始的星辰、智者、冒险家）
         */
        fun getSharedDatabase(context: Context): PersonaDatabase {
            return sharedDatabase ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PersonaDatabase::class.java,
                    "persona_shared_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                sharedDatabase = instance
                instance
            }
        }
    }
}
