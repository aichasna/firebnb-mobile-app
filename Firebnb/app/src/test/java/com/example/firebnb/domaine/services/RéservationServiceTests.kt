package com.example.firebnb.domaine.services

import com.example.firebnb.domaine.entité.Reservation
import com.example.firebnb.sourceDeDonnees.SourceDeDonnées
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*

import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

@RunWith(MockitoJUnitRunner::class)
class RéservationServiceTests {
    @Mock( strictness = Mock.Strictness.LENIENT )
    lateinit var mockSourceDeDonnées : SourceDeDonnées

    val reservation1 = Reservation( 1, 1, LocalDate.now(), LocalDate.now().plusDays(1),LocalDate.MAX, 500.0, Reservation.Status.EN_ATTENTE,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    val reservation2 = Reservation( 2, 2, LocalDate.now(), LocalDate.now().plusDays(1),LocalDate.MAX, 500.0, Reservation.Status.COMPLÉTÉ,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    val reservation3 = Reservation( 3, 3, LocalDate.now(), LocalDate.now().plusDays(1),LocalDate.MAX, 500.0, Reservation.Status.ANNULÉ,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    val reservation4 = Reservation( 4, 4, LocalDate.now(), LocalDate.now().plusDays(1),LocalDate.MAX, 500.0, Reservation.Status.REFUSÉ,
        "nbChambre = 1", "image1.png","villeMTL","paysCanada")
    var reservations = mutableListOf( reservation1, reservation2, reservation3, reservation4 )

    @Test
    fun `étant donné les réservations en cours d'un locataire, lorsqu'on veut obtenirs toutes ces réservation, on obtient la liste des réservations en cours de ce locataire`() =
        runTest {
            val résultat_attendu = listOf( reservation1)

            Mockito.`when`( mockSourceDeDonnées.obtenirRéservations() ).thenReturn( reservations )
            val service = RéservationService( mockSourceDeDonnées )

            assertEquals( résultat_attendu, service.obtenirRéservationsEnCours() )
        }


    @Test
    fun `étant donné les réservations passé d'un locataire, lorsqu'on veut obtenirs toutes ces réservation, on obtient la liste des réservations passé de ce locataire`() =
        runTest {
            val résultat_attendu = listOf( reservation2 ,reservation3, reservation4)

            Mockito.`when`( mockSourceDeDonnées.obtenirRéservations() ).thenReturn( reservations )
            val service = RéservationService( mockSourceDeDonnées )

            assertEquals( résultat_attendu, service.obtenirHistoriqueRéservations() )
        }

    @Test
    fun `étant donné une réservation avec l'id 1, lorsqu'on recherche une réservation avec l'id 1, on obtient la réservation avec l'id 1`() =
        runTest {
            val résultat_attendu = reservation1

            Mockito.`when`( mockSourceDeDonnées.obtenirRéservationParId("1") ).thenReturn( reservation1 )
            val service = RéservationService( mockSourceDeDonnées )

            assertEquals( résultat_attendu, service.obtenirReservationParId("1") )
        }

}