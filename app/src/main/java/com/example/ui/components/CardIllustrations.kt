package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.CardKind
import com.example.ui.theme.InkCharcoal

/**
 * Signature green bear-paw campfire logo faithful to the user's Camping card box.
 */
@Composable
fun CampingPawFlameLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val st = Stroke(
            width = size.minDimension * 0.042f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )

        // Crossed firewood logs
        val log1 = Path().apply {
            moveTo(w * 0.22f, h * 0.80f)
            lineTo(w * 0.78f, h * 0.66f)
            lineTo(w * 0.81f, h * 0.74f)
            lineTo(w * 0.25f, h * 0.88f)
            close()
        }
        val log2 = Path().apply {
            moveTo(w * 0.22f, h * 0.68f)
            lineTo(w * 0.78f, h * 0.80f)
            lineTo(w * 0.75f, h * 0.88f)
            lineTo(w * 0.19f, h * 0.76f)
            close()
        }
        drawPath(log1, Color(0xFFB35D34))
        drawPath(log1, InkCharcoal, style = st)
        drawPath(log2, Color(0xFFC76D3C))
        drawPath(log2, InkCharcoal, style = st)

        // Dark forest flame silhouette outer halo
        val outerPaw = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            cubicTo(w * 0.68f, h * 0.22f, w * 0.78f, h * 0.42f, w * 0.72f, h * 0.58f)
            cubicTo(w * 0.66f, h * 0.70f, w * 0.34f, h * 0.70f, w * 0.28f, h * 0.58f)
            cubicTo(w * 0.22f, h * 0.42f, w * 0.32f, h * 0.22f, w * 0.50f, h * 0.10f)
            close()
        }
        drawPath(outerPaw, Color(0xFF283747))
        drawPath(outerPaw, InkCharcoal, style = st)

        // Four pine-green bear-paw toe petals forming the top flame tips
        val greenLeaf = Color(0xFF68B647)
        drawOval(greenLeaf, Offset(w * 0.30f, h * 0.34f), Size(w * 0.11f, h * 0.20f))
        drawOval(greenLeaf, Offset(w * 0.39f, h * 0.20f), Size(w * 0.10f, h * 0.23f))
        drawOval(greenLeaf, Offset(w * 0.51f, h * 0.20f), Size(w * 0.10f, h * 0.23f))
        drawOval(greenLeaf, Offset(w * 0.59f, h * 0.34f), Size(w * 0.11f, h * 0.20f))

        // Inner warm orange-yellow fire core
        val orangeFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.38f)
            cubicTo(w * 0.64f, h * 0.48f, w * 0.65f, h * 0.64f, w * 0.50f, h * 0.68f)
            cubicTo(w * 0.35f, h * 0.64f, w * 0.36f, h * 0.48f, w * 0.50f, h * 0.38f)
            close()
        }
        drawPath(orangeFlame, Color(0xFFF26B2E))
        val yellowFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.49f)
            cubicTo(w * 0.58f, h * 0.56f, w * 0.58f, h * 0.65f, w * 0.50f, h * 0.67f)
            cubicTo(w * 0.42f, h * 0.65f, w * 0.42f, h * 0.56f, w * 0.50f, h * 0.49f)
            close()
        }
        drawPath(yellowFlame, Color(0xFFF7DC6F))
    }
}

/**
 * Hand-crafted flat retro vector illustrations for Attack & Protection cards
 * matching the thick charcoal outline style of the user's 4 gear card photos.
 */
@Composable
fun CardVectorIllustration(
    kind: CardKind,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        when (kind) {
            CardKind.LLUVIA -> drawLluvia()
            CardKind.ROTURA -> drawRotura()
            CardKind.ANIMAL_SALVAJE -> drawAnimal()
            CardKind.VIENTO -> drawViento()
            CardKind.LONA -> drawLona()
            CardKind.COSTURA -> drawCostura()
            CardKind.MAS_MADERA -> drawMasMadera()
            CardKind.SELLADO -> drawSellado()
            CardKind.REPELER -> drawRepeler()
            CardKind.MAPACHE -> drawMapache()
            else -> drawGenericGearDot()
        }
    }
}

private fun DrawScope.strokeStyle(widthFactor: Float = 0.045f): Stroke = Stroke(
    width = size.minDimension * widthFactor,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
)

private fun DrawScope.drawGroundShadow(cy: Float = 0.80f, rx: Float = 0.36f, ry: Float = 0.07f) {
    drawOval(
        color = Color(0xFFA8A8A0).copy(alpha = 0.52f),
        topLeft = Offset(size.width * (0.5f - rx), size.height * (cy - ry)),
        size = Size(size.width * rx * 2f, size.height * ry * 2f),
    )
}

private fun DrawScope.drawGenericGearDot() {
    drawCircle(Color(0xFF2D6A4F), size.minDimension * 0.25f)
}

private fun DrawScope.drawLluvia() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.044f)

    val dropColor = Color(0xFF3A86C8)
    listOf(0.28f to 0.62f, 0.46f to 0.66f, 0.64f to 0.62f, 0.37f to 0.78f, 0.56f to 0.79f).forEach { (cx, cy) ->
        val drop = Path().apply {
            moveTo(w * cx, h * (cy - 0.08f))
            quadraticTo(w * (cx + 0.06f), h * (cy + 0.03f), w * cx, h * (cy + 0.07f))
            quadraticTo(w * (cx - 0.06f), h * (cy + 0.03f), w * cx, h * (cy - 0.08f))
            close()
        }
        drawPath(drop, dropColor)
        drawPath(drop, InkCharcoal, style = strokeStyle(0.025f))
    }

    val cloud = Path().apply {
        moveTo(w * 0.24f, h * 0.52f)
        cubicTo(w * 0.12f, h * 0.52f, w * 0.10f, h * 0.34f, w * 0.26f, h * 0.32f)
        cubicTo(w * 0.28f, h * 0.16f, w * 0.56f, h * 0.13f, w * 0.63f, h * 0.27f)
        cubicTo(w * 0.79f, h * 0.23f, w * 0.89f, h * 0.36f, w * 0.82f, h * 0.48f)
        cubicTo(w * 0.79f, h * 0.52f, w * 0.74f, h * 0.52f, w * 0.68f, h * 0.52f)
        close()
    }
    drawPath(cloud, Color(0xFF6B7F94))
    val cloudTop = Path().apply {
        moveTo(w * 0.26f, h * 0.34f)
        cubicTo(w * 0.30f, h * 0.19f, w * 0.54f, h * 0.16f, w * 0.62f, h * 0.29f)
        cubicTo(w * 0.74f, h * 0.26f, w * 0.82f, h * 0.34f, w * 0.78f, h * 0.42f)
        lineTo(w * 0.24f, h * 0.42f)
        close()
    }
    drawPath(cloudTop, Color(0xFF91A6BC))
    drawPath(cloud, InkCharcoal, style = st)

    val bolt = Path().apply {
        moveTo(w * 0.54f, h * 0.33f)
        lineTo(w * 0.44f, h * 0.49f)
        lineTo(w * 0.52f, h * 0.49f)
        lineTo(w * 0.46f, h * 0.63f)
        lineTo(w * 0.60f, h * 0.44f)
        lineTo(w * 0.52f, h * 0.44f)
        close()
    }
    drawPath(bolt, Color(0xFFF2D014))
    drawPath(bolt, InkCharcoal, style = strokeStyle(0.024f))
}

private fun DrawScope.drawRotura() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.044f)
    drawGroundShadow(cy = 0.82f, rx = 0.35f, ry = 0.06f)

    // Torn blue-canvas cloth patch split down the middle
    val leftCloth = Path().apply {
        moveTo(w * 0.18f, h * 0.24f)
        lineTo(w * 0.48f, h * 0.24f)
        lineTo(w * 0.40f, h * 0.38f)
        lineTo(w * 0.50f, h * 0.50f)
        lineTo(w * 0.38f, h * 0.64f)
        lineTo(w * 0.47f, h * 0.78f)
        lineTo(w * 0.18f, h * 0.78f)
        close()
    }
    val rightCloth = Path().apply {
        moveTo(w * 0.56f, h * 0.24f)
        lineTo(w * 0.82f, h * 0.24f)
        lineTo(w * 0.82f, h * 0.78f)
        lineTo(w * 0.55f, h * 0.78f)
        lineTo(w * 0.46f, h * 0.64f)
        lineTo(w * 0.58f, h * 0.50f)
        lineTo(w * 0.48f, h * 0.38f)
        close()
    }
    drawPath(leftCloth, Color(0xFF3E849C))
    drawPath(rightCloth, Color(0xFF2D6B80))
    drawPath(leftCloth, InkCharcoal, style = st)
    drawPath(rightCloth, InkCharcoal, style = st)

    // Jagged orange tear sparks
    drawLine(Color(0xFFC2410C), Offset(w * 0.46f, h * 0.32f), Offset(w * 0.54f, h * 0.36f), strokeWidth = st.width * 0.7f, cap = StrokeCap.Round)
    drawLine(Color(0xFFC2410C), Offset(w * 0.43f, h * 0.52f), Offset(w * 0.56f, h * 0.52f), strokeWidth = st.width * 0.7f, cap = StrokeCap.Round)
    drawLine(Color(0xFFC2410C), Offset(w * 0.46f, h * 0.68f), Offset(w * 0.55f, h * 0.64f), strokeWidth = st.width * 0.7f, cap = StrokeCap.Round)
}

/**
 * Brown bear happily munching on a bag of camping snacks (for OSO HAMBRIENTO / ANIMAL_SALVAJE).
 */
private fun DrawScope.drawAnimal() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.042f)
    val bearBrown = Color(0xFF8A5532)
    val bearDark = Color(0xFF6B3F22)
    val snoutTan = Color(0xFFE7C79E)
    drawGroundShadow(cy = 0.86f, rx = 0.36f, ry = 0.06f)

    // Round bear ears
    drawCircle(bearBrown, w * 0.11f, Offset(w * 0.28f, h * 0.21f))
    drawCircle(InkCharcoal, w * 0.11f, Offset(w * 0.28f, h * 0.21f), style = st)
    drawCircle(snoutTan, w * 0.055f, Offset(w * 0.28f, h * 0.21f))

    drawCircle(bearBrown, w * 0.11f, Offset(w * 0.72f, h * 0.21f))
    drawCircle(InkCharcoal, w * 0.11f, Offset(w * 0.72f, h * 0.21f), style = st)
    drawCircle(snoutTan, w * 0.055f, Offset(w * 0.72f, h * 0.21f))

    // Bear body sitting behind snack bag
    drawOval(bearDark, Offset(w * 0.21f, h * 0.48f), Size(w * 0.58f, h * 0.39f))
    drawOval(InkCharcoal, Offset(w * 0.21f, h * 0.48f), Size(w * 0.58f, h * 0.39f), style = st)

    // Bear head
    drawOval(bearBrown, Offset(w * 0.22f, h * 0.20f), Size(w * 0.56f, h * 0.39f))
    drawOval(InkCharcoal, Offset(w * 0.22f, h * 0.20f), Size(w * 0.56f, h * 0.39f), style = st)

    // Snout
    drawOval(snoutTan, Offset(w * 0.35f, h * 0.37f), Size(w * 0.30f, h * 0.18f))
    drawOval(InkCharcoal, Offset(w * 0.35f, h * 0.37f), Size(w * 0.30f, h * 0.18f), style = strokeStyle(0.028f))

    // Happy eyes & button nose
    drawCircle(InkCharcoal, w * 0.036f, Offset(w * 0.38f, h * 0.33f))
    drawCircle(InkCharcoal, w * 0.036f, Offset(w * 0.62f, h * 0.33f))
    drawCircle(Color(0xFFFFFFFF), w * 0.013f, Offset(w * 0.37f, h * 0.318f))
    drawCircle(Color(0xFFFFFFFF), w * 0.013f, Offset(w * 0.61f, h * 0.318f))
    drawOval(InkCharcoal, Offset(w * 0.45f, h * 0.40f), Size(w * 0.10f, h * 0.06f))

    // Open happy munching mouth + tiny snack chip
    drawOval(Color(0xFF422119), Offset(w * 0.44f, h * 0.47f), Size(w * 0.12f, h * 0.065f))
    drawOval(Color(0xFFF2B63D), Offset(w * 0.48f, h * 0.48f), Size(w * 0.09f, h * 0.048f))
    drawOval(InkCharcoal, Offset(w * 0.48f, h * 0.48f), Size(w * 0.09f, h * 0.048f), style = strokeStyle(0.018f))

    // Crinkled orange-gold snack bag hugged in front of the bear
    val bag = Path().apply {
        moveTo(w * 0.33f, h * 0.56f)
        lineTo(w * 0.67f, h * 0.56f)
        lineTo(w * 0.63f, h * 0.85f)
        lineTo(w * 0.37f, h * 0.85f)
        close()
    }
    drawPath(bag, Color(0xFFF2A922))
    drawRoundRect(Color(0xFFE0522E), Offset(w * 0.36f, h * 0.65f), Size(w * 0.28f, h * 0.12f), CornerRadius(w * 0.03f))
    drawPath(bag, InkCharcoal, style = st)

    // Snacks peeking out of top of bag
    drawOval(Color(0xFFD99A4E), Offset(w * 0.39f, h * 0.52f), Size(w * 0.10f, h * 0.07f))
    drawOval(Color(0xFFE9C46A), Offset(w * 0.50f, h * 0.52f), Size(w * 0.11f, h * 0.07f))

    // Bear paws gripping the snack bag
    drawOval(bearBrown, Offset(w * 0.24f, h * 0.64f), Size(w * 0.16f, h * 0.12f))
    drawOval(InkCharcoal, Offset(w * 0.24f, h * 0.64f), Size(w * 0.16f, h * 0.12f), style = strokeStyle(0.032f))
    drawOval(bearBrown, Offset(w * 0.60f, h * 0.64f), Size(w * 0.16f, h * 0.12f))
    drawOval(InkCharcoal, Offset(w * 0.60f, h * 0.64f), Size(w * 0.16f, h * 0.12f), style = strokeStyle(0.032f))

    // Flying snack crumbs
    drawCircle(Color(0xFFF2B63D), w * 0.022f, Offset(w * 0.19f, h * 0.49f))
    drawCircle(Color(0xFFD99A4E), w * 0.018f, Offset(w * 0.80f, h * 0.47f))
    drawCircle(Color(0xFFE9C46A), w * 0.02f, Offset(w * 0.77f, h * 0.56f))
}

/**
 * Sneaky bandit raccoon ("Pequeño ladrón") with dark eye mask, striped tail,
 * and stolen golden sparkle card corner (for MAPACHE).
 */
private fun DrawScope.drawMapache() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.042f)
    drawGroundShadow(cy = 0.84f, rx = 0.36f, ry = 0.06f)

    // Bushy striped tail curving up behind the right side
    val tail = Path().apply {
        moveTo(w * 0.62f, h * 0.74f)
        cubicTo(w * 0.92f, h * 0.72f, w * 0.94f, h * 0.42f, w * 0.80f, h * 0.36f)
        cubicTo(w * 0.70f, h * 0.32f, w * 0.64f, h * 0.44f, w * 0.66f, h * 0.58f)
        close()
    }
    drawPath(tail, Color(0xFF9E9B95))
    drawLine(Color(0xFF2B2D3A), Offset(w * 0.74f, h * 0.41f), Offset(w * 0.86f, h * 0.47f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawLine(Color(0xFF2B2D3A), Offset(w * 0.72f, h * 0.56f), Offset(w * 0.86f, h * 0.61f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawPath(tail, InkCharcoal, style = st)

    // Pointy raccoon ears
    val earL = Path().apply {
        moveTo(w * 0.22f, h * 0.38f)
        lineTo(w * 0.20f, h * 0.16f)
        lineTo(w * 0.38f, h * 0.27f)
        close()
    }
    val earR = Path().apply {
        moveTo(w * 0.70f, h * 0.38f)
        lineTo(w * 0.72f, h * 0.16f)
        lineTo(w * 0.54f, h * 0.27f)
        close()
    }
    drawPath(earL, Color(0xFF8C8980))
    drawPath(earR, Color(0xFF8C8980))
    drawPath(earL, InkCharcoal, style = st)
    drawPath(earR, InkCharcoal, style = st)
    drawCircle(Color(0xFFF1E6CC), w * 0.048f, Offset(w * 0.26f, h * 0.27f))
    drawCircle(Color(0xFFF1E6CC), w * 0.048f, Offset(w * 0.66f, h * 0.27f))

    // Round raccoon head
    drawOval(Color(0xFFA7A298), Offset(w * 0.14f, h * 0.25f), Size(w * 0.64f, h * 0.46f))
    drawOval(InkCharcoal, Offset(w * 0.14f, h * 0.25f), Size(w * 0.64f, h * 0.46f), style = st)

    // Iconic bandit eye mask
    drawRoundRect(Color(0xFF232634), Offset(w * 0.18f, h * 0.39f), Size(w * 0.56f, h * 0.16f), CornerRadius(w * 0.09f))

    // Mischievous bright eyes
    drawCircle(Color(0xFFFBF3DC), w * 0.062f, Offset(w * 0.34f, h * 0.47f))
    drawCircle(Color(0xFFFBF3DC), w * 0.062f, Offset(w * 0.58f, h * 0.47f))
    drawCircle(Color(0xFFF2D014), w * 0.032f, Offset(w * 0.355f, h * 0.47f))
    drawCircle(Color(0xFFF2D014), w * 0.032f, Offset(w * 0.595f, h * 0.47f))
    drawCircle(InkCharcoal, w * 0.016f, Offset(w * 0.355f, h * 0.47f))
    drawCircle(InkCharcoal, w * 0.016f, Offset(w * 0.595f, h * 0.47f))

    // Cream snout & shiny black nose
    drawOval(Color(0xFFF3E6C3), Offset(w * 0.32f, h * 0.54f), Size(w * 0.28f, h * 0.18f))
    drawOval(InkCharcoal, Offset(w * 0.32f, h * 0.54f), Size(w * 0.28f, h * 0.18f), style = strokeStyle(0.028f))
    drawOval(InkCharcoal, Offset(w * 0.405f, h * 0.57f), Size(w * 0.11f, h * 0.075f))

    // Stolen golden mini-card peeking in raccoon's sneaky paw
    val stolenCard = Path().apply {
        moveTo(w * 0.12f, h * 0.62f)
        lineTo(w * 0.30f, h * 0.58f)
        lineTo(w * 0.36f, h * 0.80f)
        lineTo(w * 0.18f, h * 0.84f)
        close()
    }
    drawPath(stolenCard, Color(0xFFF2D014))
    drawPath(stolenCard, InkCharcoal, style = strokeStyle(0.03f))
    drawOval(Color(0xFF232634), Offset(w * 0.22f, h * 0.69f), Size(w * 0.14f, h * 0.10f))
    drawOval(InkCharcoal, Offset(w * 0.22f, h * 0.69f), Size(w * 0.14f, h * 0.10f), style = strokeStyle(0.024f))

    // Sneaky sparkle above stolen card
    drawCircle(Color(0xFFF2D014), w * 0.026f, Offset(w * 0.12f, h * 0.51f))
}

private fun DrawScope.drawViento() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.052f)
    val windBlue = Color(0xFF5FA6C4)
    val windDeep = Color(0xFF397691)

    // Upper swirling gust ribbon
    val gustTop = Path().apply {
        moveTo(w * 0.14f, h * 0.34f)
        lineTo(w * 0.62f, h * 0.34f)
        cubicTo(w * 0.78f, h * 0.34f, w * 0.78f, h * 0.16f, w * 0.62f, h * 0.16f)
        cubicTo(w * 0.54f, h * 0.16f, w * 0.50f, h * 0.22f, w * 0.52f, h * 0.27f)
    }
    drawPath(gustTop, InkCharcoal, style = Stroke(width = st.width * 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(gustTop, windBlue, style = Stroke(width = st.width * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Middle long rushing gust ribbon
    val gustMid = Path().apply {
        moveTo(w * 0.10f, h * 0.52f)
        lineTo(w * 0.76f, h * 0.52f)
        cubicTo(w * 0.90f, h * 0.52f, w * 0.90f, h * 0.37f, w * 0.78f, h * 0.37f)
    }
    drawPath(gustMid, InkCharcoal, style = Stroke(width = st.width * 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(gustMid, windDeep, style = Stroke(width = st.width * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Lower curling gust ribbon
    val gustLow = Path().apply {
        moveTo(w * 0.20f, h * 0.69f)
        lineTo(w * 0.58f, h * 0.69f)
        cubicTo(w * 0.72f, h * 0.69f, w * 0.72f, h * 0.84f, w * 0.58f, h * 0.84f)
        cubicTo(w * 0.51f, h * 0.84f, w * 0.48f, h * 0.79f, w * 0.50f, h * 0.75f)
    }
    drawPath(gustLow, InkCharcoal, style = Stroke(width = st.width * 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(gustLow, windBlue, style = Stroke(width = st.width * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Two small blown leaves drifting in the wind
    val leaf1 = Path().apply {
        moveTo(w * 0.28f, h * 0.20f)
        quadraticTo(w * 0.36f, h * 0.14f, w * 0.42f, h * 0.22f)
        quadraticTo(w * 0.34f, h * 0.28f, w * 0.28f, h * 0.20f)
        close()
    }
    drawPath(leaf1, Color(0xFFE07A38))
    drawPath(leaf1, InkCharcoal, style = strokeStyle(0.025f))

    val leaf2 = Path().apply {
        moveTo(w * 0.74f, h * 0.72f)
        quadraticTo(w * 0.83f, h * 0.64f, w * 0.88f, h * 0.73f)
        quadraticTo(w * 0.80f, h * 0.80f, w * 0.74f, h * 0.72f)
        close()
    }
    drawPath(leaf2, Color(0xFF52B788))
    drawPath(leaf2, InkCharcoal, style = strokeStyle(0.025f))
}

private fun DrawScope.drawLona() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.044f)
    drawGroundShadow(cy = 0.82f, rx = 0.38f, ry = 0.06f)

    // Deflected raindrops above tarp
    drawCircle(Color(0xFF3A86C8), w * 0.032f, Offset(w * 0.28f, h * 0.16f))
    drawCircle(Color(0xFF3A86C8), w * 0.032f, Offset(w * 0.52f, h * 0.11f))
    drawCircle(Color(0xFF3A86C8), w * 0.032f, Offset(w * 0.74f, h * 0.17f))

    // Angled waterproof canvas tarp pitched with grommets
    val canopy = Path().apply {
        moveTo(w * 0.50f, h * 0.26f)
        quadraticTo(w * 0.26f, h * 0.34f, w * 0.10f, h * 0.52f)
        lineTo(w * 0.30f, h * 0.58f)
        quadraticTo(w * 0.50f, h * 0.44f, w * 0.70f, h * 0.58f)
        lineTo(w * 0.90f, h * 0.52f)
        quadraticTo(w * 0.74f, h * 0.34f, w * 0.50f, h * 0.26f)
        close()
    }
    drawPath(canopy, Color(0xFF1A8F86))
    val stripe = Path().apply {
        moveTo(w * 0.50f, h * 0.27f)
        lineTo(w * 0.38f, h * 0.48f)
        lineTo(w * 0.62f, h * 0.48f)
        close()
    }
    drawPath(stripe, Color(0xFFE9C46A))
    drawPath(stripe, InkCharcoal, style = strokeStyle(0.025f))
    drawPath(canopy, InkCharcoal, style = st)

    // Guy lines and wooden stakes
    drawLine(Color(0xFF7A5130), Offset(w * 0.12f, h * 0.53f), Offset(w * 0.07f, h * 0.78f), strokeWidth = st.width * 0.65f, cap = StrokeCap.Round)
    drawLine(Color(0xFF7A5130), Offset(w * 0.88f, h * 0.53f), Offset(w * 0.93f, h * 0.78f), strokeWidth = st.width * 0.65f, cap = StrokeCap.Round)
    drawLine(Color(0xFF7A5130), Offset(w * 0.26f, h * 0.56f), Offset(w * 0.26f, h * 0.80f), strokeWidth = st.width * 0.95f, cap = StrokeCap.Round)
    drawLine(Color(0xFF7A5130), Offset(w * 0.74f, h * 0.56f), Offset(w * 0.74f, h * 0.80f), strokeWidth = st.width * 0.95f, cap = StrokeCap.Round)

    // Brass grommets
    drawCircle(Color(0xFFF2D014), w * 0.032f, Offset(w * 0.16f, h * 0.50f))
    drawCircle(Color(0xFFF2D014), w * 0.032f, Offset(w * 0.84f, h * 0.50f))
}

private fun DrawScope.drawCostura() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.042f)
    drawGroundShadow(cy = 0.82f, rx = 0.36f, ry = 0.06f)

    // Sturdy canvas patch base
    drawRoundRect(Color(0xFFD4A36A), Offset(w * 0.20f, h * 0.28f), Size(w * 0.60f, h * 0.48f), CornerRadius(w * 0.09f))
    drawRoundRect(InkCharcoal, Offset(w * 0.20f, h * 0.28f), Size(w * 0.60f, h * 0.48f), CornerRadius(w * 0.09f), style = st)

    // Reinforced stitched X seams in teal & cream
    drawLine(Color(0xFF0F766E), Offset(w * 0.34f, h * 0.40f), Offset(w * 0.66f, h * 0.64f), strokeWidth = st.width * 1.15f, cap = StrokeCap.Round)
    drawLine(Color(0xFF0F766E), Offset(w * 0.66f, h * 0.40f), Offset(w * 0.34f, h * 0.64f), strokeWidth = st.width * 1.15f, cap = StrokeCap.Round)

    // Stitches along top & bottom border
    listOf(0.30f, 0.43f, 0.57f, 0.70f).forEach { cx ->
        drawLine(Color(0xFFFBF3DC), Offset(w * cx, h * 0.33f), Offset(w * cx, h * 0.38f), strokeWidth = st.width * 0.55f, cap = StrokeCap.Round)
        drawLine(Color(0xFFFBF3DC), Offset(w * cx, h * 0.66f), Offset(w * cx, h * 0.71f), strokeWidth = st.width * 0.55f, cap = StrokeCap.Round)
    }

    // Gleaming diagonal sewing needle
    drawLine(Color(0xFFD0DCE6), Offset(w * 0.16f, h * 0.70f), Offset(w * 0.84f, h * 0.18f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    drawLine(InkCharcoal, Offset(w * 0.16f, h * 0.70f), Offset(w * 0.84f, h * 0.18f), strokeWidth = st.width * 0.55f, cap = StrokeCap.Round)
    // Thread trail loop from needle eye
    val thread = Path().apply {
        moveTo(w * 0.78f, h * 0.23f)
        cubicTo(w * 0.90f, h * 0.30f, w * 0.92f, h * 0.46f, w * 0.76f, h * 0.50f)
    }
    drawPath(thread, Color(0xFF0F766E), style = Stroke(width = st.width * 0.65f, cap = StrokeCap.Round))
}

private fun DrawScope.drawMasMadera() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.042f)
    drawGroundShadow(cy = 0.83f, rx = 0.40f, ry = 0.07f)

    // Helper log renderer
    fun drawLog(cx: Float, cy: Float, lw: Float, lh: Float, bark: Color) {
        drawRoundRect(bark, Offset(w * (cx - lw / 2f), h * (cy - lh / 2f)), Size(w * lw, h * lh), CornerRadius(w * 0.07f))
        drawRoundRect(InkCharcoal, Offset(w * (cx - lw / 2f), h * (cy - lh / 2f)), Size(w * lw, h * lh), CornerRadius(w * 0.07f), style = st)
        // Pale cut wood ring end on the right
        val rx = w * lh * 0.46f
        val endX = w * (cx + lw / 2f) - rx * 1.1f
        val endY = h * (cy - lh / 2f) + h * 0.01f
        drawOval(Color(0xFFE9C99B), Offset(endX, endY), Size(rx * 2f * 0.95f, h * lh - h * 0.02f))
        drawOval(InkCharcoal, Offset(endX, endY), Size(rx * 2f * 0.95f, h * lh - h * 0.02f), style = strokeStyle(0.03f))
        drawCircle(Color(0xFFA97542), w * 0.02f, Offset(endX + rx * 0.95f, h * cy))
    }

    // Bottom 2 stacked firewood logs
    drawLog(cx = 0.36f, cy = 0.70f, lw = 0.44f, lh = 0.18f, bark = Color(0xFF7A4B2A))
    drawLog(cx = 0.64f, cy = 0.70f, lw = 0.44f, lh = 0.18f, bark = Color(0xFF8C5A32))
    // Top 2 logs
    drawLog(cx = 0.42f, cy = 0.52f, lw = 0.44f, lh = 0.18f, bark = Color(0xFF9C6644))
    drawLog(cx = 0.58f, cy = 0.35f, lw = 0.38f, lh = 0.17f, bark = Color(0xFF7A4B2A))

    // Warm '+' flame badge on upper left
    drawCircle(Color(0xFFF26B2E), w * 0.11f, Offset(w * 0.24f, h * 0.24f))
    drawCircle(InkCharcoal, w * 0.11f, Offset(w * 0.24f, h * 0.24f), style = strokeStyle(0.028f))
    drawLine(Color(0xFFFBF3DC), Offset(w * 0.24f, h * 0.18f), Offset(w * 0.24f, h * 0.30f), strokeWidth = st.width * 0.85f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFBF3DC), Offset(w * 0.18f, h * 0.24f), Offset(w * 0.30f, h * 0.24f), strokeWidth = st.width * 0.85f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSellado() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.042f)
    drawGroundShadow(cy = 0.83f, rx = 0.34f, ry = 0.06f)

    // Airtight glass canister body
    drawRoundRect(Color(0xFFBCE6EE), Offset(w * 0.26f, h * 0.34f), Size(w * 0.48f, h * 0.45f), CornerRadius(w * 0.10f))
    // Snacks visible inside jar
    drawOval(Color(0xFFD99A4E), Offset(w * 0.32f, h * 0.50f), Size(w * 0.15f, h * 0.11f))
    drawOval(Color(0xFF9C6644), Offset(w * 0.48f, h * 0.55f), Size(w * 0.16f, h * 0.11f))
    drawOval(Color(0xFFE9C46A), Offset(w * 0.35f, h * 0.63f), Size(w * 0.26f, h * 0.10f))
    // Gloss stripe
    drawRoundRect(Color(0xFFFFFFFF).copy(alpha = 0.65f), Offset(w * 0.31f, h * 0.39f), Size(w * 0.08f, h * 0.33f), CornerRadius(w * 0.04f))
    drawRoundRect(InkCharcoal, Offset(w * 0.26f, h * 0.34f), Size(w * 0.48f, h * 0.45f), CornerRadius(w * 0.10f), style = st)

    // Tight rubber teal seal lid
    drawRoundRect(Color(0xFF0F766E), Offset(w * 0.23f, h * 0.23f), Size(w * 0.54f, h * 0.14f), CornerRadius(w * 0.05f))
    drawRoundRect(InkCharcoal, Offset(w * 0.23f, h * 0.23f), Size(w * 0.54f, h * 0.14f), CornerRadius(w * 0.05f), style = st)

    // Metal bail clasp locking the lid!
    drawRoundRect(Color(0xFFF2D014), Offset(w * 0.42f, h * 0.16f), Size(w * 0.16f, h * 0.24f), CornerRadius(w * 0.04f))
    drawRoundRect(InkCharcoal, Offset(w * 0.42f, h * 0.16f), Size(w * 0.16f, h * 0.24f), CornerRadius(w * 0.04f), style = strokeStyle(0.03f))
}

private fun DrawScope.drawRepeler() {
    val w = size.width
    val h = size.height
    val st = strokeStyle(0.044f)
    drawGroundShadow(cy = 0.82f, rx = 0.32f, ry = 0.06f)

    val shield = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        lineTo(w * 0.80f, h * 0.26f)
        cubicTo(w * 0.80f, h * 0.56f, w * 0.68f, h * 0.72f, w * 0.50f, h * 0.82f)
        cubicTo(w * 0.32f, h * 0.72f, w * 0.20f, h * 0.56f, w * 0.20f, h * 0.26f)
        close()
    }
    drawPath(shield, Color(0xFF0F766E))
    val leftHalf = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        lineTo(w * 0.20f, h * 0.26f)
        cubicTo(w * 0.20f, h * 0.56f, w * 0.32f, h * 0.72f, w * 0.50f, h * 0.82f)
        close()
    }
    drawPath(leftHalf, Color(0xFF1EA096))
    drawPath(shield, InkCharcoal, style = st)

    val inner = Path().apply {
        moveTo(w * 0.50f, h * 0.23f)
        lineTo(w * 0.71f, h * 0.32f)
        cubicTo(w * 0.71f, h * 0.54f, w * 0.62f, h * 0.66f, w * 0.50f, h * 0.73f)
        cubicTo(w * 0.38f, h * 0.66f, w * 0.29f, h * 0.54f, w * 0.29f, h * 0.32f)
        close()
    }
    drawPath(inner, Color(0xFFFBF3DC))
    drawPath(inner, InkCharcoal, style = strokeStyle(0.025f))

    val star = Path().apply {
        moveTo(w * 0.50f, h * 0.34f)
        lineTo(w * 0.54f, h * 0.45f)
        lineTo(w * 0.65f, h * 0.47f)
        lineTo(w * 0.56f, h * 0.54f)
        lineTo(w * 0.59f, h * 0.65f)
        lineTo(w * 0.50f, h * 0.58f)
        lineTo(w * 0.41f, h * 0.65f)
        lineTo(w * 0.44f, h * 0.54f)
        lineTo(w * 0.35f, h * 0.47f)
        lineTo(w * 0.46f, h * 0.45f)
        close()
    }
    drawPath(star, Color(0xFFF2D014))
    drawPath(star, InkCharcoal, style = strokeStyle(0.022f))
}
