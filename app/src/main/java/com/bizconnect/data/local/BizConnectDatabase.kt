// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The app's Room database: the 14 tables of the Milestone 3-A design.
 *
 * Version 2 has the same tables as version 1. The version was raised only so that phones which
 * already have the old test database (made before the seed data existed) delete it once and
 * create the new one with the demo data.
 */
@Database(
    entities = [
        UserEntity::class, ServiceProviderEntity::class, CompanyEntity::class, SkillEntity::class,
        ProviderSkillCrossRef::class, PortfolioItemEntity::class, ServicePackageEntity::class,
        OpportunityEntity::class, ApplicationEntity::class, SavedOpportunityCrossRef::class,
        SavedProviderCrossRef::class, ProjectRequestEntity::class, ReviewEntity::class, NotificationEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class BizConnectDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serviceProviderDao(): ServiceProviderDao
    abstract fun companyDao(): CompanyDao
    abstract fun skillDao(): SkillDao
    abstract fun servicePackageDao(): ServicePackageDao
    abstract fun portfolioDao(): PortfolioDao
    abstract fun opportunityDao(): OpportunityDao
    abstract fun applicationDao(): ApplicationDao
    abstract fun projectRequestDao(): ProjectRequestDao
    abstract fun reviewDao(): ReviewDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        const val NAME = "bizconnect.db"

        @Volatile private var instance: BizConnectDatabase? = null

        fun get(context: Context): BizConnectDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, BizConnectDatabase::class.java, NAME)
                    // Same tables in every version so far: a new version simply rebuilds the demo database.
                    .fallbackToDestructiveMigration()
                    .addCallback(SeedCallback)
                    .build().also { instance = it }
            }
    }

    /**
     * Fills the demo data when the database is empty: on the first launch, and again after a new
     * version rebuilds the tables. onOpen runs before any query, so every screen already finds its
     * data on the very first read.
     */
    private object SeedCallback : RoomDatabase.Callback() {
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            val isEmpty = db.query("SELECT COUNT(*) FROM user").use { c -> c.moveToFirst() && c.getLong(0) == 0L }
            if (isEmpty) DatabaseSeeder.seed(db, System.currentTimeMillis())
        }
    }
}
