package com.smartcampuskct.data

import com.google.android.gms.maps.model.LatLng
import com.smartcampuskct.R
import com.smartcampuskct.model.Event

object EventsRepository {

    // ⚠️ Replace these with your exact KCT coordinates if needed
    private val KCT_CENTER = LatLng(11.0293, 77.0146)

    val events: List<Event> = listOf(
        Event(
            id = "lib001",
            title = "Library Orientation",
            time = "Today, 10:00 AM – 11:00 AM",
            venue = "KCT Library",
            latLng = LatLng(11.077470331302765, 76.98966274621213),
            imageRes = R.drawable.lib_event
        ),
        Event(
            id = "aud001",
            title = "HackX CTF",
            time = "Today, 1:40 PM – 4:00 PM",
            venue = "IQUBE",
            latLng = LatLng(11.076871043198361, 76.98772637651176),
            imageRes = R.drawable.auditorium_event
        ),

        

    )

    fun getById(id: String?): Event? = events.find { it.id == id }
}
