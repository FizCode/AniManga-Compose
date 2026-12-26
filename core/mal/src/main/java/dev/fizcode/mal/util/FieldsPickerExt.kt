package dev.fizcode.mal.util


/** Joins [fields] into the value of the MyAnimeList `fields` parameter, e.g. `mean,status`. */
fun fieldsPicker(vararg fields: String): String =
    fields.joinToString(",")
