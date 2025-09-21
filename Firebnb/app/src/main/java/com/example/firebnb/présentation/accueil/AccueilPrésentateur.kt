package com.example.firebnb.présentation.accueil

import android.icu.util.DateInterval
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.firebnb.domaine.entité.Propriete
import com.example.firebnb.domaine.dto.ProprieteDTO
import com.example.firebnb.présentation.modèle.ModèleImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AccueilPrésentateur(
    private val view: IAccueilVue
) {
    private val modèle = ModèleImpl.instance

    @RequiresApi(Build.VERSION_CODES.O)
    fun chargerPropriétésFiltrées() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val filtre = modèle.filtreActuel
                val useFilter = filtre != null && !filtre.isVide()

                val properties = if (useFilter) {
                    modèle.rechercherPropriétésParCritères(filtre!!)
                } else {
                    modèle.obtenirPropriétés()
                }

                val proprieteDTOs = properties.map { mapProprieteADTO(it) }
                withContext(Dispatchers.Main) {
                    if (proprieteDTOs.isNotEmpty()) {
                        view.afficherListPropriete(proprieteDTOs)
                    } else {
                        view.afficherErreur("Aucune propriété trouvée.")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    view.afficherErreur("Erreur : ${e.message}")
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun afficherResultatsOuProprietes(resultats: ArrayList<ProprieteDTO>?) {
        if (!resultats.isNullOrEmpty()) {
            view.afficherListPropriete(resultats)
        } else {
            accueilDemarrage()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun accueilDemarrage() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                withContext(Dispatchers.IO) {
                    chargerPropriétésFiltrées()
                }
            } catch (e: Exception) {
                view.afficherErreur("Erreur lors du chargement des propriétés.")
            }
        }
    }

    fun ProprieteSelectionnéeParId(id: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val propriete = withContext(Dispatchers.IO) {
                    modèle.obtenirProprieteParId(id.toInt())
                }
                if (propriete != null) {
                    view.navigationProprieteDetails()
                } else {
                    view.afficherErreur("Propriété non trouvée pour l'ID: $id")
                }
            } catch (e: Exception) {
                view.afficherErreur("Erreur lors de la récupération de la propriété.")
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

    private fun formatDateInterval(interval: DateInterval): String {
        val formatter = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
        val startDate = java.util.Date(interval.fromDate)
        val endDate = java.util.Date(interval.toDate)
        return "${formatter.format(startDate)} to ${formatter.format(endDate)}"
    }

    fun onRoomSelected() {
        view.navigationProprieteDetails()
    }

    fun navigation() {
        view.navigationFilterEcran()
    }
}
