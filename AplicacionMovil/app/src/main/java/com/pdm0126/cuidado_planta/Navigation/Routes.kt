package com.pdm0126.cuidado_planta.Navigation

object Routes {
    const val MENU = "menu"

    const val ARG_ORCHID_ID = "orchidId"
    const val PLANT = "plant/{$ARG_ORCHID_ID}"

    fun plant(orchidId: String) = "plant/$orchidId"
}