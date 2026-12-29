package com.example.my_game.fragments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.my_game.R
import com.example.my_game.models.Score
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(R.layout.fragment_map) {

    private var googleMap: GoogleMap? = null
    private var selectedScore: Score? = null

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager
            .findFragmentById(R.id.map_FCV_google)
                as SupportMapFragment
        mapFragment.getMapAsync { map ->
            googleMap = map
            selectedScore?.let {
                showLocation(it)
            }
        }
    }

    fun showLocation(score: Score) {
        selectedScore = score
        val map = googleMap ?: return
        map.clear()
        val latitude = score.latitude
        val longitude = score.longitude

        if (latitude == null || longitude == null) {
            Toast.makeText(
                requireContext(),
                "לא נשמר מיקום עבור שיא זה",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val location = LatLng(latitude, longitude)
        map.addMarker(
            MarkerOptions()
                .position(location)
                .title("Score: " + score.score)
        )
        map.moveCamera(
            CameraUpdateFactory.newLatLngZoom(
                location, 15f
            )
        )
    }

    override fun onDestroyView() {
        googleMap = null
        super.onDestroyView()
    }
}