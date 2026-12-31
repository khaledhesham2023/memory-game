package com.khaledamin.memorygame.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khaledamin.memorygame.ui.theme.GameDisplayFont

@Composable
fun GameButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    buttonHeight: Dp = 64.dp,
    fontSize: TextUnit = 28.sp
) {
    val shape = CircleShape
    val outlineWidth = with(LocalDensity.current) {(3.dp * (buttonHeight / 64.dp)).toPx() }
    val textStyle = TextStyle(
        fontFamily = GameDisplayFont,
        fontWeight = FontWeight.Black,
        fontSize = fontSize,
        shadow = Shadow(
            color = Color(0xFF8A3500),
            offset = Offset(0f, 3f),
            blurRadius = 4f
        )
    )

    Box(
        modifier = modifier
            .height(buttonHeight)
            .shadow(6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFF7900),
                        Color(0xFFFFA600),
                        Color(0xFFFFC62E),
                        Color(0xFFFFE568)
                    )
                )
            )
            .border(2.dp, Color(0xFFCC6500), shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 8.dp)
                .size(10.dp)
                .background(Color.White.copy(alpha = 0.85f), CircleShape)
        )

        Text(
            text = text,
            color = Color(0xFFCE5100),
            style = textStyle.copy(
                drawStyle = Stroke(width = outlineWidth)
            ),
            modifier = Modifier.clearAndSetSemantics {}
        )

        Text(
            text = text,
            color = Color(0xFFFFE785),
            style = textStyle
        )
    }
}