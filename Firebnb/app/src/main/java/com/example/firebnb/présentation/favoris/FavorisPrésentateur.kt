package com.example.firebnb.présentation.favoris

import android.icu.util.DateInterval
import com.example.firebnb.domaine.entité.Propriete
import com.example.firebnb.domaine.dto.ProprieteDTO
import com.example.firebnb.sourceDeDonnees.DatabaseHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavorisPrésentateur(
    private val view: FavorisVue
) {
    private lateinit var databaseHelper: DatabaseHelper

    fun getDatabaseHelper() {
        databaseHelper = DatabaseHelper(view.getDatabaseHelper())
    }

    fun accueilDemarrage() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                withContext(Dispatchers.IO) {
                    databaseHelper.supprimerLesDoublons()
                }
                val favoris = withContext(Dispatchers.IO) {
                    databaseHelper.obtenirsFavoris()
                }
                val favorisDTOs = favoris.map { mapProprieteADTO(it) }
                view.afficherFavoris(favorisDTOs)
            } catch (e: Exception) {
                view.afficherErreur("Erreur lors du chargement des favoris : ${e.message}")
            }
        }
    }

    private fun mapProprieteADTO(propriete: Propriete): ProprieteDTO {
        return ProprieteDTO(
            id = propriete.id.toString(),
            titre = propriete.titre,
            adresse = propriete.adresse,
            longitude = propriete.longitude.toString(),
            latitude = propriete.latitude.toString(),
            description = propriete.description,
            prix = propriete.prix.toString(),
            nbChambre = propriete.nbChambre.toString(),
            capaciteMax = propriete.capacitéMax.toString(),
            nbSallesDeBain = propriete.nbSallesDeBain.toString(),
            photo = propriete.photo,
            equipements = propriete.equipements.joinToString(","),
            dateDisponible = propriete.dateDisponible.joinToString(",") {
                formatDateInterval(it)
            },
            animauxAcceptes = propriete.animauxAcceptes
        )
    }

    fun supprimerFavoris(id: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                databaseHelper.supprimerFavoris(id)
                withContext(Dispatchers.Main) {
                    view.notifierItemSupprimé(id)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.afficherErreur("Erreur lors de la suppression : ${e.message}")
                }
            }
        }
    }

    private fun formatDateInterval(interval: DateInterval): String {
        val formatter = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
        val startDate = java.util.Date(interval.fromDate)
        val endDate = java.util.Date(interval.toDate)
        return "${formatter.format(startDate)} to ${formatter.format(endDate)}"
    }
}
