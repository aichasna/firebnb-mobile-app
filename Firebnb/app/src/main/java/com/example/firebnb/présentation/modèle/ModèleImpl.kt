package com.example.firebnb.présentation.modèle

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.firebnb.Services.PropriétéService
import com.example.firebnb.domaine.services.RéservationService
import com.example.firebnb.domaine.entité.Propriete
import com.example.firebnb.domaine.entité.Reservation
import com.example.firebnb.domaine.entité.FiltreClass
import com.example.firebnb.sourceDeDonnees.SourceDeDonnéesHttp
import java.time.Instant
import java.time.ZoneId

class ModèleImpl private constructor() : Modèle {
    var propriétéService: PropriétéService
    var réservationService: RéservationService
    var filtreActuel: FiltreClass? = null
    init {
        val urls = mapOf(
            "url_proprietes" to "http://idefix.dti.crosemont.quebec:9003/api/propriétés",
            "url_reservations" to "http://idefix.dti.crosemont.quebec:9003/api/utilisateurs/4/reservations",
            "url_recherche_proprietes" to "http://idefix.dti.crosemont.quebec:9003/api/propriétés/recherche",
            "url_reservation" to "http://idefix.dti.crosemont.quebec:9003/Reservation"
        )
        val sourceHTTP = SourceDeDonnéesHttp(urls)
        propriétéService = PropriétéService(source = sourceHTTP)
        réservationService = RéservationService(source = sourceHTTP)
    }
    
    companion object {
        var instance = ModèleImpl()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun obtenirRéservationsEnCours(): List<Reservation> {
        return réservationService.obtenirRéservationsEnCours()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun obtenirHistoriqueRéservations(): List<Reservation> {
        return réservationService.obtenirHistoriqueRéservations()
    }

    override suspend fun obtenirPropriétés(): List<Propriete> {
        return propriétéService.obtenirPropriétés()
    }

    override suspend fun obtenirReservationParId(id: String): Reservation? {
        return réservationService.obtenirReservationParId(id)
    }

    override suspend fun obtenirProprieteParId(id: Int): Propriete? {
        return propriétéService.obtenirProprieteParId(id)
    }

    override suspend fun retournerDetailPropriété(): Propriete? {
        val propriété = propriétéService.obtenirPropriétéSélectionnée()
        return propriété
    }

    override suspend fun ajouterRéservation(reservation: Reservation) {
        réservationService.ajouterRéservation(reservation)
    }

    override suspend fun supprimerRéservation(reservation: Reservation) {
        réservationService.supprimerRéservation(reservation)
    }

    override suspend fun appliquerFiltre(filtre: FiltreClass) {
        filtreActuel = filtre
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun rechercherPropriétésParCritères(filtre: FiltreClass): List<Propriete> {
        return propriétéService.rechercherParCritères(
            capacitéMax = filtre.nbChambre,
            prixParNuit = filtre.maxPrix,
            adresse = filtre.destination,
            dateDebut = filtre.dateArrivée?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() },
            dateFin = filtre.dateDeparture?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() }
        )
    }

}