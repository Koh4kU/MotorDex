package com.example.motordex

import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlin.math.roundToInt


@Serializable
class Album(var name: String, private var _list: MutableList<Card>){
    var list:MutableList<Card>
    get() = _list
    set(value) { _list = value }

    @Transient
    val starComparator = Comparator<Card> { p0, p1 -> p0.estrellas.compareTo(p1.estrellas) }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun add(value: Card){
        _list.addLast(value)
        _list.sortWith(starComparator)
    }

}