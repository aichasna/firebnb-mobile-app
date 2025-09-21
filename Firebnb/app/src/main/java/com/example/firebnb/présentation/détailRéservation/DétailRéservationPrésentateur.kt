package com.example.firebnb.présentation.détailRéservation

import com.example.firebnb.présentation.modèle.ModèleImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DétailRéservationPrésentateur(
    private val vue: ReservationDetailVue,
) {
    private val modèle = ModèleImpl.instance

    fun chargerDetailsReservation(reservationId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val reservation = modèle.obtenirReservationParId(reservationId)
                withContext(Dispatchers.Main) {
                    if (reservation != null) {
                        vue.afficherDetails(reservation)
                    } else {
                        vue.afficherErreur("Réservation non trouvée")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    vue.afficherErreur("Erreur lors du chargement : ${e.message}")
                }
            }
        }
    }

    fun supprimerReservation(reservationId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val reservation = modèle.obtenirReservationParId(reservationId)
                if (reservation != null) {
                    modèle.supprimerRéservation(reservation)
                    withContext(Dispatchers.Main) {
                        vue.afficherMessage("Réservation annulée")
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        vue.afficherErreur("Réservation non trouvée")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    vue.afficherErreur("Erreur lors de la suppression : ${e.message}")
                }
            }
        }
    }
}