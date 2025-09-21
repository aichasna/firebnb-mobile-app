package com.example.firebnb.présentation.détailRéservation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.firebnb.R
import com.example.firebnb.domaine.entité.Reservation

class DétailRéservationVue : Fragment(), ReservationDetailVue {
    private lateinit var présentateur: DétailRéservationPrésentateur
    private var reservationId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        présentateur = DétailRéservationPrésentateur(this)
        reservationId = arguments?.get("RESERVATION_ID")?.toString()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_detail_reservation, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        reservationId?.let {
            présentateur.chargerDetailsReservation(it)
        } ?: run {
            afficherErreur(getString(R.string.IdNonFourni))
        }

        view.findViewById<Button>(R.id.AnnulerReservationButton).setOnClickListener {
            reservationId?.let { id ->
                présentateur.supprimerReservation(id)
            }
        }
    }

    override fun afficherDetails(reservation: Reservation) {
        view?.findViewById<TextView>(R.id.propertyTitle)?.text = reservation.titre
        view?.findViewById<TextView>(R.id.propertyPrix)?.text = "${reservation.prix} $"
        view?.findViewById<TextView>(R.id.locationText)?.text = "${reservation.ville}, ${reservation.pays}"
        view?.findViewById<TextView>(R.id.dateArrivee)?.text = "Arrivée : ${reservation.dateArrivee}"
        view?.findViewById<TextView>(R.id.dateDepart)?.text = "Sortie : ${reservation.dateSortie}"

        val imageView = view?.findViewById<ImageView>(R.id.propertyImage)
        view?.let {
            if (imageView != null) {
                Glide.with(it.context)
                    .load(reservation.proprieteId)
                    .placeholder(R.drawable.image_par_defaut)
                    .error(R.drawable.image_par_defaut)
                    .into(imageView)
            }
        }

    }

    override fun afficherErreur(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    override fun afficherMessage(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

}