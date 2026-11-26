package com.example.app_corpaliv_grupo12.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

data class Feriado(val fecha: String, val nombre: String)

class FeriadosRepository {
    suspend fun proximoFeriado(): Feriado? = withContext(Dispatchers.IO) {
        runCatching {
            val year = LocalDate.now().year
            val connection = URL("https://date.nager.at/api/v3/PublicHolidays/$year/CL").openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                val holidays = JSONArray(connection.inputStream.bufferedReader().use { it.readText() })
                (0 until holidays.length()).map { holidays.getJSONObject(it) }
                    .firstOrNull { LocalDate.parse(it.getString("date")) >= LocalDate.now() }
                    ?.let { Feriado(it.getString("date"), it.getString("localName")) }
            } finally { connection.disconnect() }
        }.getOrNull()
    }
}
