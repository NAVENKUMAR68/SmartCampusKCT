package com.smartcampuskct.model

import com.google.android.gms.maps.model.LatLng

data class Event(
    val id: String,
    val title: String,
    val time: String,
    val venue: String,
    val latLng: LatLng,
    val imageRes: Int? = null // optional drawable resource
)
