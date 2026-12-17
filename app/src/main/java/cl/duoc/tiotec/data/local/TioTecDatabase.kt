package cl.duoc.tiotec.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base de datos principal de Room en SQLite para TíoTec Preventivo (Actividad 2.5 / IE 2.3.1).
 * Centraliza la persistencia relacional con patrón Singleton.
 * Incluye [MIGRATION_2_3] para añadir la columna `respuestasSerializadas` en `evaluaciones`
 * preservando las evaluaciones e historial local al actualizar desde la versión 2 a la 3.
 */
@Database(
    entities = [
        DispositivoEntity::class,
        AccionChecklistEntity::class,
        EvaluacionEntity::class,
        SolicitudAsistenciaEntity::class,
        DiagnosticoHardwareEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class TioTecDatabase : RoomDatabase() {

    abstract fun tioTecDao(): TioTecDao
    abstract fun diagnosticoHardwareDao(): DiagnosticoHardwareDao

    companion object {
        /**
         * Migra el esquema de Room v2 -> v3 agregando `respuestasSerializadas` con valor por defecto
         * vacío, preservando todos los registros locales existentes de evaluaciones y demás tablas.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE evaluaciones ADD COLUMN respuestasSerializadas TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        @Volatile
        private var INSTANCE: TioTecDatabase? = null

        fun getInstance(context: Context): TioTecDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TioTecDatabase::class.java,
                    "tiotec_database.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
