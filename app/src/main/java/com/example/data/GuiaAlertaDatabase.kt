package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EmergencyContact::class,
        UserProfile::class,
        QuickPhrase::class,
        AlertEventLog::class
    ],
    version = 6,
    exportSchema = false
)
abstract class GuiaAlertaDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun quickPhraseDao(): QuickPhraseDao
    abstract fun alertEventLogDao(): AlertEventLogDao

    companion object {
        @Volatile
        private var INSTANCE: GuiaAlertaDatabase? = null

        fun getDatabase(context: Context): GuiaAlertaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GuiaAlertaDatabase::class.java,
                    "guia_alerta_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun prepopulatePhrases(dao: QuickPhraseDao) {
            if (dao.getCount() == 0) {
                val defaultPhrases = listOf(
                    QuickPhrase(
                        category = "Travessia",
                        title = "Ajuda para Atravessar",
                        spokenText = "Olá, preciso de ajuda para atravessar a rua em segurança, por favor.",
                        iconName = "walk"
                    ),
                    QuickPhrase(
                        category = "Travessia",
                        title = "Aguardando Semáforo",
                        spokenText = "Por favor, o sinal está verde para pedestres?",
                        iconName = "traffic"
                    ),
                    QuickPhrase(
                        category = "Orientação",
                        title = "Onde fica o ponto de ônibus?",
                        spokenText = "Com licença, onde fica o ponto de ônibus ou estação mais próxima?",
                        iconName = "bus"
                    ),
                    QuickPhrase(
                        category = "Orientação",
                        title = "Estou perdido(a)",
                        spokenText = "Olá, estou desorientado e preciso de ajuda para encontrar meu caminho.",
                        iconName = "map"
                    ),
                    QuickPhrase(
                        category = "Orientação",
                        title = "Qual o nome desta rua?",
                        spokenText = "Por favor, você poderia me informar o nome desta rua ou local de referência?",
                        iconName = "pin"
                    ),
                    QuickPhrase(
                        category = "Saúde / Socorro",
                        title = "Estou passando mal",
                        spokenText = "Atenção, estou passando mal! Por favor, chame socorro médico de emergência ou o SAMU 192!",
                        iconName = "health"
                    ),
                    QuickPhrase(
                        category = "Saúde / Socorro",
                        title = "Deficiente Visual",
                        spokenText = "Olá, sou deficiente visual e necessito de auxílio para me locomover.",
                        iconName = "eye"
                    ),
                    QuickPhrase(
                        category = "Saúde / Socorro",
                        title = "Deficiente Auditivo (Escreva)",
                        spokenText = "Sou deficiente auditivo. Por favor, digite no meu celular ou aponte com gestos.",
                        iconName = "ear"
                    ),
                    QuickPhrase(
                        category = "Comunicação",
                        title = "Ligue para meu Responsável",
                        spokenText = "Por favor, ligue para o meu contato de emergência cadastrado no meu celular.",
                        iconName = "call"
                    ),
                    QuickPhrase(
                        category = "Comunicação",
                        title = "Muito obrigado(a)!",
                        spokenText = "Muito obrigado pela sua ajuda e atenção!",
                        iconName = "heart"
                    )
                )
                dao.insertAll(defaultPhrases)
            }
        }
    }
}
