package com.korchagin.presentation.models

import androidx.compose.runtime.Immutable
import com.korchagin.domain_main.models.ElementDomainModel

@Immutable
data class ElementModel(
    val title: String = "",
    val image: String = "",
    val description: String = "",
    val blockDescription: String = "",
    val progress10: String = "",
    val progress20: String = "",
    val progress30: String = "",
    val progress40: String = "",
    val progress50: String = "",
    val progress60: String = "",
    val progress70: String = "",
    val progress80: String = "",
    val progress90: String = "",
    val progress100: String = "",
    val videoUrl: String = "",
    val videoRutube: String = ""
)
fun ElementDomainModel.toElementModel(): ElementModel {
    return ElementModel(
        title = title,
        image = image,
        description = description,
        blockDescription = blockDescription,
        progress10 = progress10,
        progress20 = progress20,
        progress30 = progress30,
        progress40 = progress40,
        progress50 = progress50,
        progress60 = progress60,
        progress70 = progress70,
        progress80 = progress80,
        progress90 = progress90,
        progress100 = progress100,
        videoUrl = videoUrl,
        videoRutube = videoRutube
    )
}