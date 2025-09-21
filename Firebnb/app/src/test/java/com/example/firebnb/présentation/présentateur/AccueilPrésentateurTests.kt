package com.example.firebnb.présentation.présentateur

import com.example.firebnb.domaine.entité.Propriete
import com.example.firebnb.présentation.accueil.AccueilPrésentateur
import com.example.firebnb.présentation.accueil.AccueilVue
import com.example.firebnb.présentation.accueil.IAccueilVue
import com.example.firebnb.présentation.modèle.Modèle
import com.example.firebnb.présentation.modèle.ModèleImpl
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner
import org.junit.runner.RunWith
import org.mockito.Mock

@RunWith(MockitoJUnitRunner::class)
class AccueilPrésentateurTest {

    private val testDispatcher = StandardTestDispatcher()
    @Mock
    private lateinit var mockVue: IAccueilVue

    @Mock
    private lateinit var mockModèle: Modèle

    private lateinit var présentateur: AccueilPrésentateur

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        présentateur = AccueilPrésentateur(mockVue)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `étant donné aucune propriété lorsqu'on charge, la vue affiche une erreur`() = runTest {
        Mockito.`when`(mockModèle.obtenirPropriétés()).thenReturn(emptyList())

        présentateur.chargerPropriétésFiltrées()

        testDispatcher.scheduler.advanceUntilIdle()

        Mockito.verify(mockVue).afficherErreur("Aucune propriété trouvée.")
    }

    @Test
    fun `étant donné des propriétés lorsqu'on charge, la vue affiche la liste`() = runTest {
        val propriétés = listOf(
            Propriete(1, "Maison", "Description", "Rue 1", 0.0, 0.0, 2, 1, 4, 120.0, "", arrayListOf(), listOf(), true)
        )
        Mockito.`when`(mockModèle.obtenirPropriétés()).thenReturn(propriétés)

        présentateur.chargerPropriétésFiltrées()

        advanceUntilIdle()

        Mockito.verify(mockVue).afficherListPropriete(Mockito.anyList())
    }

    @Test
    fun `étant donné une erreur lors du chargement, la vue affiche une erreur`() = runTest {
        Mockito.`when`(mockModèle.obtenirPropriétés()).thenThrow(RuntimeException("Erreur réseau"))

        présentateur.chargerPropriétésFiltrées()

        advanceUntilIdle()

        Mockito.verify(mockVue).afficherErreur("Erreur : Erreur réseau")
    }
}
