package com.example.firebnb.présentation.modèle

import com.example.firebnb.Services.PropriétéService
import com.example.firebnb.domaine.entité.Propriete
import com.example.firebnb.domaine.entité.Reservation
import com.example.firebnb.domaine.services.RéservationService
import com.example.firebnb.sourceDeDonnees.SourceDeDonnées
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.jupiter.api.Assertions.*

import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import java.time.LocalDate
import kotlin.test.Test

@RunWith(MockitoJUnitRunner::class)
class ModèleImplTests {
    private val mainThreadSurrogate = newSingleThreadContext("UI thread")

    private var mockPropriétéService : PropriétéService = Mockito.mock( PropriétéService::class.java )
    private var mockRéservationService : RéservationService = Mockito.mock( RéservationService::class.java )

    @Before
    fun setUp() = runTest {
        Dispatchers.setMain(mainThreadSurrogate)
    }

    val propriete1 = Propriete( 1, "Maison de campagne", "description1", "adresse1", longitude = 0.0, latitude = 0.0,
        nbChambre = 1, nbSallesDeBain = 2, capacitéMax = 3, prix = 500.0,"photo1.png", ArrayList(),ArrayList(),true)
    val propriete2 = Propriete( 2, "Appartement en ville", "description2", "adresse1", longitude = 0.0, latitude = 0.0,
        nbChambre = 1, nbSallesDeBain = 2, capacitéMax = 3, prix = 200.0,"photo1.png",ArrayList(),ArrayList(),true)
    val propriete3 = Propriete( 3, "Villa sur bord de mer", "adresse1", "description3" ,longitude = 0.0, latitude = 0.0,
        nbChambre = 1, nbSallesDeBain = 2, capacitéMax = 3, prix = 100.0, "photo1.png",ArrayList(),ArrayList(),true)
    var propriétés = listOf( propriete1, propriete2, propriete3 )

    val reservation1 = Reservation( 1, 1, LocalDate.now(), LocalDate.now().plusDays(1),
        LocalDate.MAX, 500.0, Reservation.Status.EN_ATTENTE,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    val reservation2 = Reservation( 2, 2, LocalDate.now(), LocalDate.now().plusDays(1),
        LocalDate.MAX, 500.0, Reservation.Status.COMPLÉTÉ,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    val reservation3 = Reservation( 3, 3, LocalDate.now(), LocalDate.now().plusDays(1),
        LocalDate.MAX, 500.0, Reservation.Status.ANNULÉ,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    val reservation4 = Reservation( 4, 4, LocalDate.now(), LocalDate.now().plusDays(1),
        LocalDate.MAX, 500.0, Reservation.Status.REFUSÉ,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    var reservations = mutableListOf( reservation1, reservation2, reservation3, reservation4 )

    @Test
    fun `étant donné un Modèle instancié lorsqu'on obtient les réservations en cours, on obtient la liste des réservations ayant un status en cours`() {
        runTest {
            val modèle = ModèleImpl.instance.apply {
                this.réservationService = mockRéservationService
            }
                val résultat_attendu = listOf(reservation1)

        Mockito.`when`(mockRéservationService.obtenirRéservationsEnCours()).thenReturn(listOf(reservation1))
        assertEquals(résultat_attendu, modèle.obtenirRéservationsEnCours())
        }
    }

    @Test
    fun `étant donné un Modèle instancié lorsqu'on obtient les réservations passé, on obtient la liste des réservations n'ayant pas le status en cours`() {
        runTest {
            val modèle = ModèleImpl.instance.apply {
                this.réservationService = mockRéservationService
            }
            val résultat_attendu = listOf(reservation2,reservation3,reservation4)

            Mockito.`when`(mockRéservationService.obtenirHistoriqueRéservations()).thenReturn(résultat_attendu)
            assertEquals(résultat_attendu, modèle.obtenirHistoriqueRéservations())
        }
    }

    @Test
    fun `étant donné un Modèle instancié lorsqu'on veut obtenir les propriétés, on obtient toutes les propriétés existante`() {
        runTest {
            val modèle = ModèleImpl.instance.apply {
                this.propriétéService = mockPropriétéService
                this.réservationService = mockRéservationService
            }
            val résultat_attendu = propriétés

            Mockito.`when`(mockPropriétéService.obtenirPropriétés()).thenReturn(résultat_attendu)
            assertEquals(résultat_attendu, modèle.obtenirPropriétés())
        }
    }

    @Test
    fun `étant donné un une réservation avec l'id 1, lorsqu'on veut obtenir cette réservation par id on obtient, la réservation comportant l'id 1'`() {
        runTest {
            val modèle = ModèleImpl.instance.apply {
                this.propriétéService = mockPropriétéService
                this.réservationService = mockRéservationService
            }
            val résultat_attendu = reservation1

            Mockito.`when`(mockRéservationService.obtenirReservationParId("1")).thenReturn(résultat_attendu)
            assertEquals(résultat_attendu, modèle.obtenirReservationParId("1"))
        }
    }

    @Test
    fun `étant donné un une propriété avec l'id 1, lorsqu'on veut obtenir cette propriété par id on obtient, la propriété comportant l'id 1'`() {
        runTest {
            val modèle = ModèleImpl.instance.apply {
                this.propriétéService = mockPropriétéService
                this.réservationService = mockRéservationService
            }
            val résultat_attendu = propriete1

            Mockito.`when`(mockPropriétéService.obtenirProprieteParId(1)).thenReturn(résultat_attendu)
            assertEquals(résultat_attendu, modèle.obtenirProprieteParId(1))
        }
    }


    @Test
    fun `étant donné un une propriété, lorsqu'on veut obtenir cette propriété sélectionné, on obtient, cette même propriété'`() {
        runTest {
            val modèle = ModèleImpl.instance.apply {
                this.propriétéService = mockPropriétéService
                this.réservationService = mockRéservationService
            }
            val résultat_attendu = propriete1

            Mockito.`when`(mockPropriétéService.obtenirPropriétéSélectionnée()).thenReturn(résultat_attendu)
            assertEquals(résultat_attendu, modèle.retournerDetailPropriété())
        }
    }

}