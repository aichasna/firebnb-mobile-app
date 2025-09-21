package com.example.firebnb.présentation.réservation

import android.os.Bundle
import com.example.firebnb.domaine.entité.Reservation

interface RéservationVue {
    fun afficherRéservations(reservations: List<Reservation>)
    fun notifierItemInséré(position: Int)
    fun notifierItemSupprimé(position: Int)
    fun afficherErreur(message: String)
    fun naviguerVersDétails(bundle: Bundle)

}