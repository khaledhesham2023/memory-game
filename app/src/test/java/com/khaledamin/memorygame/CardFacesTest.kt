package com.khaledamin.memorygame

import com.khaledamin.memorygame.presentation.theme.getCardBack
import com.khaledamin.memorygame.presentation.theme.getCardFace
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CardFacesTest {

    private val environments = listOf(
        "desert","candy","ocean","space_planets","volcano_fire","forest","factories","snow","swamp",
        "dreams","mountains","sky_clouds"
    )

    @Test
    fun everyEnvironmentHas20DifferentFaces(){
        environments.forEach { environment ->
            val symbols = List(20) { getCardFace(environmentId = environment,it).symbol }

            assertEquals(environment, 20, symbols.toSet().size)
            assertFalse(
                "$environment is missing faces",
                symbols.any { symbol -> symbol.all { it.isDigit() }}
            )
        }
    }
@Test
    fun cardBackIsNeverAlsoAFace(){
        environments.forEach { environment ->
            val symbols = List(20){ getCardFace(environment,it).symbol}
            assertFalse(environment, getCardBack(environment) in symbols)
        }
    }
}