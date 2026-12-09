package dev.oscarsoria.ensayo.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `setlists` (
                `id` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `date` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                `deleted` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `setlist_songs` (
                `setlistId` TEXT NOT NULL,
                `songId` TEXT NOT NULL,
                `position` INTEGER NOT NULL,
                `semitones` INTEGER NOT NULL,
                PRIMARY KEY(`setlistId`, `songId`),
                FOREIGN KEY(`setlistId`) REFERENCES `setlists`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(`songId`) REFERENCES `songs`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_setlist_songs_songId` ON `setlist_songs` (`songId`)"
        )
    }
}
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE songs ADD COLUMN pendingSync INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE setlists ADD COLUMN pendingSync INTEGER NOT NULL DEFAULT 0")
        // Todo lo que ya había en el móvil nunca se ha subido: lo marcamos como pendiente
        db.execSQL("UPDATE songs SET pendingSync = 1")
        db.execSQL("UPDATE setlists SET pendingSync = 1")
    }
}

// Dos tablas nuevas para los setlists que me comparten. No tocan nada de lo que ya había.
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `shared_setlists` (
                `id` TEXT NOT NULL,
                `name` TEXT NOT NULL,
                `date` INTEGER,
                `updatedAt` INTEGER NOT NULL,
                `ownerName` TEXT NOT NULL,
                `songCount` INTEGER NOT NULL,
                `canEdit` INTEGER NOT NULL,
                PRIMARY KEY(`id`)
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `shared_songs` (
                `setlistId` TEXT NOT NULL,
                `songId` TEXT NOT NULL,
                `position` INTEGER NOT NULL,
                `semitones` INTEGER NOT NULL,
                `title` TEXT NOT NULL,
                `artist` TEXT NOT NULL,
                `musicalKey` TEXT NOT NULL,
                `bpm` INTEGER,
                `content` TEXT NOT NULL,
                PRIMARY KEY(`setlistId`, `songId`),
                FOREIGN KEY(`setlistId`) REFERENCES `shared_setlists`(`id`)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }
}
