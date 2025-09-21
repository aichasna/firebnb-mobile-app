package com.example.firebnb.sourceDeDonnees

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.firebnb.domaine.entité.Propriete
import com.example.firebnb.domaine.entité.Reservation
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import okhttp3.Headers
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.lang.reflect.Type
import java.net.URLEncoder
import java.time.LocalDate

class LocalDateSerializer : JsonSerializer<LocalDate> {
    override fun serialize(src: LocalDate?, typeOfSrc: Type?, context: JsonSerializationContext?): JsonElement {
        return JsonPrimitive(src?.toString())
    }
}

class SourceDeDonnéesHttp(private val urls: Map<String, String>) :SourceDeDonnées{

    private val client = OkHttpClient()
    private var proprieteSelectionnee: Propriete? = null
    val token = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCIsImtpZCI6ImVHbldON1gtaDlqeGVGUVhfQ1ZqciJ9.eyJodHRwOi8vaWRlZml4LmR0aS5jcm9zZW1vbnQucXVlYmVjOjkwMDMvL3JvbGVzIjpbIlJPTEVfTG9jYXRhaXJlIl0sImh0dHA6Ly9pZGVmaXguZHRpLmNyb3NlbW9udC5xdWViZWM6OTAwMy8vZW1haWwiOiJjbGFpcmUubGVmZXZyZUBleGFtcGxlLmNvbSIsImlzcyI6Imh0dHBzOi8vZGV2LWYzZmQ1bTJnNHF0MG41ejMudXMuYXV0aDAuY29tLyIsInN1YiI6ImF1dGgwfDY3NTM5OTk2MDU4NzNkY2E5YTNlMDE2NiIsImF1ZCI6WyJodHRwOi8vaWRlZml4LmR0aS5jcm9zZW1vbnQucXVlYmVjOjkwMDMvIiwiaHR0cHM6Ly9kZXYtZjNmZDVtMmc0cXQwbjV6My51cy5hdXRoMC5jb20vdXNlcmluZm8iXSwiaWF0IjoxNzM0NzQ1NDQ4LCJleHAiOjE3MzQ4MzE4NDgsInNjb3BlIjoib3BlbmlkIHByb2ZpbGUgZW1haWwgYWRkcmVzcyBwaG9uZSIsImd0eSI6InBhc3N3b3JkIiwiYXpwIjoicDBic1NYTU82OXBIWlFqdzZDem1NaER0UGRxV1pObVIiLCJwZXJtaXNzaW9ucyI6W119.pv9LVAAQGyFGL21hRYCV5rzYr4yaalPNdwUAK_ADFyn3vRlGgL5F6b53NAHPyeCNBsp_tFQt31E2D_1ik7F8y8zXByumMdMsAraWdN3f93gFb7OpPo1wt-Gee5gVEA9rfzuK4XOgmnMypSgjcj8Zo7Uk94VOEKRNEHo6DhzH6_uAvlqzqFvC8EkRwzJKT19-bb8-8Vz2J7zEKZq2ai6_EWUDebMeOaVH74HVX_SdKvKTvYd1YJbxqeTuMwuCQR6I5YQ_9G8jwHhx0g8xE_Nlvn5ZZfx8DJ0DLbjiKqhSI-iqQlvJBddZOIAOPFEx-6bZc_ZxB4jI_Kuj7A916G9K6A"
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun obtenirRéservations(): List<Reservation> {
        try {
            val headers = Headers.Builder()
                .add("Authorization", "Bearer " + token)
                .build()

            val request = Request.Builder()
                .url(urls["url_reservations"]!!)
                .headers( headers )
                .get()
                .build()

            val response = client.newCall(request).execute()

            if (response.code != 200) {
                throw SourceDeDonnéesException("Erreur : ${response.code}")
            }

            val responseBody = response.body?.string()
                ?: throw SourceDeDonnéesException("Pas de données reçues")

            return DécodeurJson.décoderJsonVersListeReservations(responseBody)
        } catch (e: IOException) {
            throw SourceDeDonnéesException(e.message ?: "Erreur inconnue")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun ajouterRéservation(reservation: Reservation) {
        val url = urls["url_creation_reservation"] ?: throw SourceDeDonnéesException("URL de création de réservation non définie")

        val headers = Headers.Builder()
            .add("Authorization", "Bearer $token")
            .add("Content-Type", "application/json")
            .build()

        val gson = GsonBuilder()
            .registerTypeAdapter(LocalDate::class.java, LocalDateSerializer())
            .create()

        val reservationJson = gson.toJson(reservation)

        val requestBody = reservationJson.toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url(url)
            .headers(headers)
            .post(requestBody)
            .build()

        val response = client.newCall(request).execute()

        if (!response.isSuccessful) {
            val errorBody = response.body?.string()
            throw SourceDeDonnéesException("Erreur lors de la création de la réservation: ${response.code}")
        }

        val responseBody = response.body?.string()
            ?: throw SourceDeDonnéesException("Pas de données reçues lors de la création de la réservation")

    }

    override suspend fun supprimerRéservation(reservation: Reservation) {
        try {
            val url = "${urls["url_reservation"]}/${reservation.id}"
            val headers = Headers.Builder()
                .add("Authorization", "Bearer " + token)
                .build()
            val request = Request.Builder()
                .url(url)
                .headers(headers)
                .delete()
                .build()

            val response = client.newCall(request).execute()

            if (response.code != 204) {
                throw SourceDeDonnéesException("Erreur lors de la suppression : ${response.code}")
            }
        } catch (e: IOException) {
            throw SourceDeDonnéesException(e.message ?: "Erreur inconnue")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @Throws(SourceDeDonnéesException::class)
    override suspend fun obtenirPropriétés(): List<Propriete> {
        try {

            val headers = Headers.Builder()
                .add("Authorization", "Bearer " + token)
                .build()
            val request = Request.Builder()
                .url(urls["url_proprietes"]!!)
                .headers( headers )
                .get()
                .build()

            val response = client.newCall(request).execute()

            if (response.code != 200) {
                throw SourceDeDonnéesException("Erreur : ${response.code}")
            }

            val responseBody = response.body?.string()
                ?: throw SourceDeDonnéesException("Pas de données reçues")

            return DécodeurJson.décoderJsonVersListeProprietes(responseBody)
        } catch (e: IOException) {
            throw SourceDeDonnéesException(e.message ?: "Erreur inconnue")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun trouverPropriétéParId(id: Int): Propriete? {
        try {
            val url = "${urls["url_proprietes"]}/$id"
            val headers = Headers.Builder()
                .add("Authorization", "Bearer " + token)
                .build()
            val request = Request.Builder()
                .url(url)
                .headers(headers)
                .get()
                .build()

            val response = client.newCall(request).execute()

            if (response.code == 404) {
                return null
            } else if (response.code != 200) {
                throw SourceDeDonnéesException("Erreur : ${response.code}")
            }

            val responseBody = response.body?.string()
                ?: throw SourceDeDonnéesException("Pas de données reçues")

            val propriete = DécodeurJson.décoderJsonVersPropriete(responseBody)
            proprieteSelectionnee = propriete
            return proprieteSelectionnee
        } catch (e: IOException) {
            throw SourceDeDonnéesException(e.message ?: "Erreur inconnue")
        }
    }

    override suspend fun trouverPropriété(propriete: Propriete): Propriete? {
        proprieteSelectionnee = propriete
        return proprieteSelectionnee    }

    override suspend fun obtenirPropriétéSélectionnée(): Propriete? {
        return proprieteSelectionnee
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun obtenirRéservationParId(id: String): Reservation? {
        try {
            val url = "${urls["url_reservations"]}/$id"
            val headers = Headers.Builder()
                .add("Authorization", "Bearer " + token)
                .build()
            val request = Request.Builder()
                .url(url)
                .headers(headers)
                .get()
                .build()

            val response = client.newCall(request).execute()

            if (response.code == 404) {
                return null
            } else if (response.code != 200) {
                throw SourceDeDonnéesException("Erreur : ${response.code}")
            }

            val responseBody = response.body?.string()
                ?: throw SourceDeDonnéesException("Pas de données reçues")

            return DécodeurJson.décoderJsonVersReservation(responseBody)
        } catch (e: IOException) {
            throw SourceDeDonnéesException(e.message ?: "Erreur inconnue")
        }
    }
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun rechercherPropriétésParCritères(
        capacitéMax: Int?,
        prixParNuit: Double?,
        adresse: String?,
        dateDebut: LocalDate?,
        dateFin: LocalDate?
    ): List<Propriete> {
        try {
            val baseUrl = "http://idefix.dti.crosemont.quebec:9003/api/propriétés/recherche"

            val queryParams = mutableListOf<String>()
            capacitéMax?.let { queryParams.add("capacitéMax=$it") }
            prixParNuit?.let { queryParams.add("prixParNuit=$it") }
            adresse?.let { queryParams.add("adresse=${URLEncoder.encode(it, "UTF-8")}") }
            dateDebut?.let { queryParams.add("dateDebut=$it") }
            dateFin?.let { queryParams.add("dateFin=$it") }

            val finalUrl = "$baseUrl?${queryParams.joinToString("&")}"

            Log.d("SourceDeDonnéesHttp", "Requête URL : $finalUrl")

            val headers = Headers.Builder()
                .add("Authorization", "Bearer $token")
                .build()

            val request = Request.Builder()
                .url(finalUrl)
                .headers(headers)
                .get()
                .build()

            val response = client.newCall(request).execute()

            if (response.code != 200) {
                val errorMessage = response.body?.string()
                Log.e("SourceDeDonnéesHttp", "Erreur HTTP ${response.code} : $errorMessage")
                throw SourceDeDonnéesException("Erreur API : ${response.code}")
            }

            val responseBody = response.body?.string()
                ?: throw SourceDeDonnéesException("Pas de données reçues")

            return DécodeurJson.décoderJsonVersListeProprietes(responseBody)
        } catch (e: IOException) {
            throw SourceDeDonnéesException(e.message ?: "Erreur inconnue")
        }
    }
}