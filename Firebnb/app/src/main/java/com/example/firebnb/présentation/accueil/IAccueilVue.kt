package com.example.firebnb.présentation.accueil

import com.example.firebnb.domaine.dto.ProprieteDTO

interface IAccueilVue {
    fun afficherListPropriete(valeur: List<ProprieteDTO>)
    fun navigationProprieteDetails()
    fun navigationFilterEcran()
    fun afficherErreur(message: String)
}
