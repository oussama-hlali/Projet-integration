package com.smartcampus.mobile.feature.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.ui.theme.Accent
import com.smartcampus.mobile.core.ui.theme.AccentBright
import com.smartcampus.mobile.core.ui.theme.GhostInk
import com.smartcampus.mobile.core.ui.theme.GrainInk
import com.smartcampus.mobile.core.ui.theme.Ink
import com.smartcampus.mobile.core.ui.theme.SplashCanvas
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private const val FADE_MS = 500
private const val SPIN_MS = 12_566 // 2π / 0.5 rad·s⁻¹, same speed as the web gem

/** Petits vecteurs purs : le rendu reste dans le Canvas Compose, sans librairie 3D. */
private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class GemFace(val a: Int, val b: Int, val c: Int, val lum: Float)

private val GEM_VERTICES = listOf(
    Vec3(0f, -1.85f, 0f),
    Vec3(0f, 1.85f, 0f),
    Vec3(1f, 0f, 0f),
    Vec3(0f, 0f, 1f),
    Vec3(-1f, 0f, 0f),
    Vec3(0f, 0f, -1f),
)

/** Les 8 faces et leur luminosité de base, copiées du splash web. */
private val GEM_FACES = listOf(
    GemFace(0, 2, 3, 0.68f),
    GemFace(0, 3, 4, 0.9f),
    GemFace(0, 4, 5, 0.28f),
    GemFace(0, 5, 2, 0.14f),
    GemFace(1, 3, 2, 0.82f),
    GemFace(1, 4, 3, 0.34f),
    GemFace(1, 5, 4, 0.16f),
    GemFace(1, 2, 5, 0.1f),
)

private fun dot(a: Vec3, b: Vec3): Float = a.x * b.x + a.y * b.y + a.z * b.z

private fun cross(a: Vec3, b: Vec3) = Vec3(
    a.y * b.z - a.z * b.y,
    a.z * b.x - a.x * b.z,
    a.x * b.y - a.y * b.x,
)

private fun normalize(v: Vec3): Vec3 {
    val length = sqrt(dot(v, v))
    return if (length == 0f) v else Vec3(v.x / length, v.y / length, v.z / length)
}

private fun rotateY(v: Vec3, c: Float, s: Float) = Vec3(
    v.x * c + v.z * s,
    v.y,
    -v.x * s + v.z * c,
)

private fun clamp(value: Float, lo: Float, hi: Float): Float = max(lo, min(hi, value))

private data class DrawnFace(
    val path: Path,
    val facing: Boolean,
    val z: Float,
    val fill: Color,
    val strokeAlpha: Float,
)

/**
 * Splash mobile aligné sur le splash web : canvas clair, ghost CAMPUS, grain,
 * plumbob 3D en rotation avec lumière et halo, titre Smart / Campus, ◆ 2026,
 * enter et particules. Le curseur custom du web n'a pas de sens sur mobile.
 */
@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onReady: (authenticated: Boolean) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var navigated by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (state.leaving) 0f else 1f,
        animationSpec = tween(FADE_MS),
    )

    LaunchedEffect(state.ready) {
        if (state.ready && !navigated) {
            navigated = true
            delay(FADE_MS.toLong())
            onReady(state.authenticated)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashCanvas)
            .alpha(alpha),
    ) {
        GhostText()
        Grain()
        Particles()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            GemWithHalos()

            Spacer(Modifier.height(24.dp))

            Title()

            Spacer(Modifier.height(8.dp))

            YearLine()

            Spacer(Modifier.height(28.dp))

            EnterButton(onClick = viewModel::enter)
        }
    }
}

@Composable
private fun BoxScope.GhostText() {
    Text(
        text = stringResource(R.string.splash_ghost),
        color = GhostInk,
        fontFamily = FontFamily.SansSerif,
        fontSize = 84.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-6).sp,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.align(Alignment.Center),
    )
}

@Composable
private fun Grain() {
    val points = remember {
        val random = Random(42)
        List(140) { random.nextFloat() to random.nextFloat() }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        points.forEach { (x, y) ->
            drawCircle(
                color = GrainInk,
                radius = 1f,
                center = Offset(x * size.width, y * size.height),
            )
        }
    }
}

@Composable
private fun Particles() {
    val colors = listOf(
        Accent,
        Color(0xFF14B8A6),
        AccentBright,
        Color(0xFF38BDF8),
        Ink,
    )
    val glyphs = listOf(
        Triple(0.14f, 0.63f, R.string.splash_particle_section),
        Triple(0.24f, 0.71f, R.string.splash_particle_star),
        Triple(0.38f, 0.66f, R.string.splash_particle_section),
        Triple(0.63f, 0.69f, R.string.splash_particle_star),
        Triple(0.76f, 0.62f, R.string.splash_particle_section),
        Triple(0.87f, 0.74f, R.string.splash_particle_star),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        glyphs.forEachIndexed { index, (x, y, glyphRes) ->
            Text(
                text = stringResource(glyphRes),
                color = colors[index % colors.size],
                fontFamily = FontFamily.Monospace,
                fontSize = (12 + (index % 3) * 2).sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.offset(x = maxWidth * x, y = maxHeight * y),
            )
        }
    }
}

@Composable
private fun GemWithHalos() {
    val transition = rememberInfiniteTransition()
    val bob by transition.animateFloat(
        initialValue = 0f,
        targetValue = -14f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
    )
    val haloScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
    )
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(SPIN_MS, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
    )

    // Le spin web est 0.5 rad/s : angle = 0.5 * t, donc t = angle / 0.5.
    val t = angle / 0.5f
    val glowHue = 178f + sin((t * 0.14f).toDouble()).toFloat() * 10f

    Box(
        modifier = Modifier
            .size(220.dp)
            .graphicsLayer { translationY = bob },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .graphicsLayer {
                    scaleX = haloScale
                    scaleY = haloScale
                }
                .clip(CircleShape)
                .border(
                    BorderStroke(
                        1.5.dp,
                        Color.hsl(glowHue, 0.7f, 0.44f, alpha = 0.26f * haloAlpha),
                    ),
                    CircleShape,
                ),
        )

        Box(
            modifier = Modifier
                .size(270.dp)
                .graphicsLayer {
                    scaleX = haloScale
                    scaleY = haloScale
                }
                .clip(CircleShape)
                .border(
                    BorderStroke(
                        1.dp,
                        Color.hsl(glowHue, 0.7f, 0.44f, alpha = 0.1f * haloAlpha),
                    ),
                    CircleShape,
                ),
        )

        RotatingGem(angle, glowHue)
    }
}

/** Rotation Y, tri painter's algorithm et faces éclairées, comme dans splash.ts. */
@Composable
private fun RotatingGem(angle: Float, glowHue: Float) {
    val c = cos(angle.toDouble()).toFloat()
    val s = sin(angle.toDouble()).toFloat()
    val t = angle / 0.5f
    val glowLight = 46f + sin((t * 2.7f).toDouble()).toFloat() * 8f

    Canvas(modifier = Modifier.size(148.dp, 284.dp)) {
        fun mapX(x: Float): Float = (x + 120f) / 240f * size.width
        fun mapY(y: Float): Float = (y + 230f) / 460f * size.height

        drawCircle(
            color = Color.hsl(glowHue, 0.75f, glowLight / 100f, alpha = 0.16f),
            radius = size.minDimension * 0.42f,
            center = Offset(size.width / 2f, size.height / 2f),
        )

        val projected = GEM_VERTICES.map { vertex ->
            val rotated = rotateY(vertex, c, s)
            val fov = 7f / (7f - rotated.z)
            Offset(rotated.x * 98f * fov, rotated.y * 98f * fov)
        }

        val faces = GEM_FACES.map { face ->
            val v0 = rotateY(GEM_VERTICES[face.a], c, s)
            val v1 = rotateY(GEM_VERTICES[face.b], c, s)
            val v2 = rotateY(GEM_VERTICES[face.c], c, s)

            val e1 = Vec3(v1.x - v0.x, v1.y - v0.y, v1.z - v0.z)
            val e2 = Vec3(v2.x - v0.x, v2.y - v0.y, v2.z - v0.z)
            val normal = normalize(cross(e1, e2))

            val diffuse = clamp(dot(normal, normalize(Vec3(-0.3f, -0.55f, 1f))), 0f, 1f)
            val lit = face.lum * 0.65f + diffuse * 0.25f + 0.1f
            val lightness = clamp(lit * 82f, 10f, 91f)
            val hue = glowHue + if (face.a == 1) -9f else 0f

            val p0 = projected[face.a]
            val p1 = projected[face.b]
            val p2 = projected[face.c]
            val path = Path().apply {
                moveTo(mapX(p0.x), mapY(p0.y))
                lineTo(mapX(p1.x), mapY(p1.y))
                lineTo(mapX(p2.x), mapY(p2.y))
                close()
            }

            DrawnFace(
                path = path,
                facing = normal.z > 0.005f,
                z = (v0.z + v1.z + v2.z) / 3f,
                fill = Color.hsl(hue, 0.65f, lightness / 100f),
                strokeAlpha = 0.08f + (1f - lightness / 91f) * 0.14f,
            )
        }

        faces
            .filter { it.facing }
            .sortedByDescending { it.z }
            .forEach { face ->
                drawPath(face.path, face.fill)
                drawPath(
                    path = face.path,
                    color = Color.Black.copy(alpha = face.strokeAlpha),
                    style = Stroke(width = 1.2f),
                )
            }
    }
}

@Composable
private fun Title() {
    val transition = rememberInfiniteTransition()
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    // Dégradé 280 % qui balaie "Smart" comme le background-clip du web.
    val sweepWidth = with(LocalDensity.current) { 140.dp.toPx() }
    val startX = (shimmer * 1.2f - 0.1f) * sweepWidth
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(Ink, Ink, Accent, Ink, Ink),
        start = Offset(startX, 0f),
        end = Offset(startX + sweepWidth, 0f),
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.splash_title_smart),
            style = TextStyle(
                brush = shimmerBrush,
                fontFamily = FontFamily.SansSerif,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp,
            ),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.splash_title_campus),
            style = TextStyle(
                color = Ink,
                fontFamily = FontFamily.SansSerif,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1.2).sp,
                drawStyle = Stroke(width = 2.5f),
            ),
        )
    }
}

@Composable
private fun YearLine() {
    val transition = rememberInfiniteTransition()
    val pop by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.splash_diamond),
            color = Accent,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.graphicsLayer {
                scaleX = pop
                scaleY = pop
            },
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text = stringResource(R.string.splash_year),
            color = Ink.copy(alpha = 0.5f),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
    }
}

@Composable
private fun EnterButton(onClick: () -> Unit) {
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
    )

    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(0.dp),
        border = BorderStroke(1.5.dp, Ink),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SplashCanvas,
            contentColor = Ink,
        ),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Accent)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                    alpha = pulse
                },
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.splash_enter),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
    }
}
