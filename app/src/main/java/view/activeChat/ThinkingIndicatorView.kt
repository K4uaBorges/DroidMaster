package view.activeChat

import DroidMaster.apps.R
import androidx.compose.ui.res.stringResource

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import view.theme.LocalDroidMasterTheme

@Composable
fun ThinkingIndicatorView(
    modifier: Modifier = Modifier
) {

    val theme = LocalDroidMasterTheme.current

    val normalColor = theme.colors.textColor
    val highlightColor = theme.colors.tertiaryColor

    // Respeita a preferência de animações do utilizador.
    if (!theme.animations.isEnabled) {

        BasicText(
            text = stringResource(R.string.chat_thinking),
            modifier = modifier,
            style = TextStyle(
                color = normalColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )
        )

        return
    }

    // Guarda a largura real do texto em pixels.
    var textWidth by remember {
        mutableIntStateOf(0)
    }

    // Mantém a animação ativa enquanto o indicador estiver visível.
    val transition = rememberInfiniteTransition(
        label = "ThinkingAnimation"
    )

    val progress by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = theme.animations.durationMillis * 5,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "ThinkingProgress"
    )

    // Calcula a posição e a largura da zona iluminada.
    val width = textWidth.toFloat().coerceAtLeast(1f)
    val center = width * progress
    val bandWidth = width * 0.35f

    // Cria um gradiente que atravessa o texto horizontalmente.
    val brush = Brush.linearGradient(
        colors = listOf(
            normalColor,
            highlightColor,
            normalColor
        ),
        start = Offset(center - bandWidth, 0f),
        end = Offset(center + bandWidth, 0f)
    )

    BasicText(
        text = stringResource(R.string.chat_thinking),
        modifier = modifier.onSizeChanged {
            textWidth = it.width
        },
        style = TextStyle(
            brush = brush,
            fontSize = 17.sp,
            fontWeight = FontWeight.Medium
        )
    )
}
