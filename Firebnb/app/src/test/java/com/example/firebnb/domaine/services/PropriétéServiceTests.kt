package com.example.firebnb.domaine.services
import com.example.firebnb.Services.PropriétéService
import com.example.firebnb.domaine.entité.Propriete

import org.mockito.Mock
import org.mockito.Mockito

import org.junit.jupiter.api.Assertions.assertEquals

import com.example.firebnb.sourceDeDonnees.SourceDeDonnées
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner
import java.time.LocalDate
import kotlin.test.Test

@RunWith(MockitoJUnitRunner::class)
class PropriétéServiceTests {
    @Mock( strictness = Mock.Strictness.LENIENT )
    lateinit var mockSourceDeDonnées : SourceDeDonnées

    val propriete1 = Propriete( 1, "Maison de campagne", "description1", "adresse1", longitude = 0.0, latitude = 0.0,
        nbChambre = 1, nbSallesDeBain = 2, capacitéMax = 3, prix = 500.0,"photo1.png", ArrayList(),ArrayList(),true)
    val propriete2 = Propriete( 2, "Appartement en ville", "description2", "adresse1", longitude = 0.0, latitude = 0.0,
        nbChambre = 1, nbSallesDeBain = 2, capacitéMax = 3, prix = 200.0,"photo1.png",ArrayList(),ArrayList(),true)
    val propriete3 = Propriete( 3, "Villa sur bord de mer", "adresse1", "description3" ,longitude = 0.0, latitude = 0.0,
        nbChambre = 1, nbSallesDeBain = 2, capacitéMax = 3, prix = 100.0, "photo1.png",ArrayList(),ArrayList(),true)
    var propriétés = listOf( propriete1, propriete2, propriete3 )

    @Test
    fun `étant donné une liste de propriété de la source de donnée, lorsqu'on veut obtenirs propriétés, on obtient la liste`() =
        runTest {
            val résultat_attendu = propriétés

            Mockito.`when`( mockSourceDeDonnées.obtenirPropriétés() ).thenReturn( propriétés )
            val service = PropriétéService( mockSourceDeDonnées )

            assertEquals( résultat_attendu, service.obtenirPropriétés() )
        }

        @Test
        fun `étant donné une propriété dans la source de donnée, lorsqu'on la sélecttionne , on obtient cette propriété séletionné`() =
            runTest {

                val résultat_attendu = propriete1

                Mockito.`when`( mockSourceDeDonnées.obtenirPropriétéSélectionnée() ).thenReturn( propriete1 )
                val service = PropriétéService( mockSourceDeDonnées )

                assertEquals( résultat_attendu, service.obtenirPropriétéSélectionnée() )
            }

        @Test
        fun `étant donné une propriété avec l'id 1 dans la source de donnée, lorsqu'on la sélecttionne , on obtient la propriété avec l'id 1`() =
            runTest {

                val résultat_attendu = propriete1

                Mockito.`when`( mockSourceDeDonnées.trouverPropriétéParId(1) ).thenReturn( propriete1 )
                val service = PropriétéService( mockSourceDeDonnées )

                assertEquals( résultat_attendu, service.obtenirProprieteParId(1) )
            }

    @Test
    fun `étant donné une liste de propriétés, lorsqu'on recherche les prorpiétés avec un prix maximum de 300, on obtient une liste de propriétés dont leur prix sont toute en dessous de 300`() =
        runTest {

            val résultat_attendu = listOf( propriete2, propriete3 )
            Mockito.`when`( mockSourceDeDonnées.rechercherPropriétésParCritères(capacitéMax = 3, prixParNuit = 300.0, adresse ="", dateDebut= LocalDate.now(), LocalDate.now()) ).thenReturn( listOf( propriete2, propriete3 ) )
            val service = PropriétéService( mockSourceDeDonnées )

            assertEquals( résultat_attendu, service.rechercherParCritères(3,300.0,"", LocalDate.now(),
                LocalDate.now()) )
        }
}