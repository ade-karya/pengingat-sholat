package id.attauhid.sholatku.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.attauhid.sholatku.R
import kotlin.math.cos
import kotlin.math.sin

/**
 * Komponen visual bersama bergaya aplikasi belajar harian: kartu tebal,
 * sudut membulat, bayangan padat, dan target sentuh besar.
 */

@Composable
fun ChunkyCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    shadowColor: Color = borderColor,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(shape)
                .background(shadowColor)
        )
        if (onClick != null) {
            Surface(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = containerColor,
                border = BorderStroke(2.dp, borderColor),
                tonalElevation = 0.dp,
            ) {
                Column(Modifier.padding(contentPadding), content = content)
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = containerColor,
                border = BorderStroke(2.dp, borderColor),
                tonalElevation = 0.dp,
            ) {
                Column(Modifier.padding(contentPadding), content = content)
            }
        }
    }
}

@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    enabled: Boolean = true,
    height: Dp = 56.dp,
) {
    val shape = RoundedCornerShape(16.dp)
    val shadow = if (enabled) containerColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
    Box(modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(shape)
                .background(shadow)
        )
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(height),
            shape = shape,
            color = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            tonalElevation = 0.dp,
        ) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SoftPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color = contentColor.copy(alpha = 0.14f),
    onClick: (() -> Unit)? = null,
) {
    val shape = CircleShape
    val content: @Composable () -> Unit = {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            border = BorderStroke(1.5.dp, borderColor),
            tonalElevation = 0.dp,
        ) { content() }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            border = BorderStroke(1.5.dp, borderColor),
            tonalElevation = 0.dp,
        ) { content() }
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    strokeWidth: Dp = 7.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "progressRing",
    )
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round),
            )
            if (animated > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        content()
    }
}

@Composable
fun GameArt(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(resId),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}

/**
 * Ikon permainan dari OpenMoji di dalam koin berwarna. Dipakai untuk misi,
 * amalan, dan lencana agar progres terasa seperti perjalanan yang hidup —
 * tetap tanpa peringkat atau kompetisi antarpengguna.
 */
@Composable
fun GameBadge(
    @DrawableRes resId: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    container: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    contentDescription: String? = null,
) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(container)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        GameArt(
            resId = resId,
            modifier = Modifier.size(size * 0.74f),
            contentDescription = contentDescription,
        )
    }
}

@Composable
fun StreakBadge(
    days: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val scale by animateFloatAsState(
        targetValue = if (days > 0) 1f else 0.96f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "streakScale",
    )
    val container = if (days > 0) MaterialTheme.colorScheme.secondaryContainer
    else MaterialTheme.colorScheme.surfaceVariant
    val content = if (days > 0) MaterialTheme.colorScheme.onSecondaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant
    val contentComposable: @Composable () -> Unit = {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameArt(
                resId = R.drawable.game_fire,
                modifier = Modifier.size(19.dp),
                contentDescription = "Rangkaian ibadah",
            )
            Spacer(Modifier.width(4.dp))
            Text("$days", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
        }
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
            shape = CircleShape,
            color = container,
            contentColor = content,
            border = BorderStroke(2.dp, content.copy(alpha = 0.12f)),
            tonalElevation = 0.dp,
        ) { contentComposable() }
    } else {
        Surface(
            modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
            shape = CircleShape,
            color = container,
            contentColor = content,
            border = BorderStroke(2.dp, content.copy(alpha = 0.12f)),
            tonalElevation = 0.dp,
        ) { contentComposable() }
    }
}

/** Lencana nilai (XP) ala aplikasi belajar harian — tanpa peringkat orang lain. */
@Composable
fun XpBadge(
    xp: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val scale by animateFloatAsState(
        targetValue = if (xp > 0) 1f else 0.96f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f),
        label = "xpScale",
    )
    val content: @Composable () -> Unit = {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameArt(
                resId = R.drawable.game_gem,
                modifier = Modifier.size(18.dp),
                contentDescription = "Nilai pengalaman",
            )
            Spacer(Modifier.width(4.dp))
            Text("$xp", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
            Spacer(Modifier.width(3.dp))
            Text(
                "XP",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    val common = modifier.graphicsLayer { scaleX = scale; scaleY = scale }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = common,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
            tonalElevation = 0.dp,
        ) { content() }
    } else {
        Surface(
            modifier = common,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
            tonalElevation = 0.dp,
        ) { content() }
    }
}

/** Lencana permata — mata uang progres aplikasi (bukan pahala), tanpa peringkat. */
@Composable
fun GemsBadge(
    gems: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(gems) {
        if (gems > 0) {
            pulse.animateTo(1.18f, tween(110))
            pulse.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f))
        }
    }
    val content: @Composable () -> Unit = {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameArt(
                resId = R.drawable.game_gem,
                modifier = Modifier.size(18.dp),
                contentDescription = "Permata",
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "$gems",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = BeeInk,
            )
            Spacer(Modifier.width(3.dp))
            Text(
                "permata",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = BeeInk.copy(alpha = 0.65f),
            )
        }
    }
    val common = modifier.graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = common,
            shape = CircleShape,
            color = BeeSoft,
            contentColor = BeeInk,
            border = BorderStroke(2.dp, BeeGold.copy(alpha = 0.55f)),
            tonalElevation = 0.dp,
        ) { content() }
    } else {
        Surface(
            modifier = common,
            shape = CircleShape,
            color = BeeSoft,
            contentColor = BeeInk,
            border = BorderStroke(2.dp, BeeGold.copy(alpha = 0.55f)),
            tonalElevation = 0.dp,
        ) { content() }
    }
}

@Composable
fun CheckCircle(
    checked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 520f),
        label = "checkScale",
    )
    val container by androidx.compose.animation.animateColorAsState(
        targetValue = when {
            checked -> MaterialTheme.colorScheme.primary
            enabled -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(220),
        label = "checkContainer",
    )
    val border by androidx.compose.animation.animateColorAsState(
        targetValue = when {
            checked -> MaterialTheme.colorScheme.primary
            enabled -> MaterialTheme.colorScheme.outline
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        animationSpec = tween(220),
        label = "checkBorder",
    )
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(size).graphicsLayer { scaleX = scale; scaleY = scale },
        shape = CircleShape,
        color = container,
        border = BorderStroke(2.5.dp, border),
        tonalElevation = 0.dp,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AnimatedVisibility(
                visible = checked,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Sudah ditunaikan",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(size * 0.56f),
                )
            }
            if (!checked) {
                if (enabled) {
                    Box(
                        Modifier.size(size * 0.24f).clip(CircleShape)
                            .background(border.copy(alpha = 0.22f))
                    )
                } else {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Belum masuk waktu",
                        tint = border,
                        modifier = Modifier.size(size * 0.40f),
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenHeader(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Column(modifier.fillMaxWidth()) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
        ) {
            Text(
                eyebrow.uppercase(),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(Modifier.height(9.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Black,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun IconMedallion(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    size: Dp = 42.dp,
    contentDescription: String? = null,
) {
    Box(
        modifier.size(size).clip(CircleShape).background(container)
            .border(1.5.dp, tint.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
fun TimePill(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun Tag(
    text: String,
    container: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = container,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.10f)),
    ) {
        Text(
            text.uppercase(),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    ChunkyCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                IconMedallion(icon, size = 34.dp)
                Spacer(Modifier.width(10.dp))
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    Text(
        text = text,
        modifier = modifier.fillMaxWidth(),
        textAlign = TextAlign.End,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = fontSize,
        lineHeight = fontSize * 1.75f,
        color = color,
    )
}

@Composable
fun QuoteBlock(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
            )
            Spacer(Modifier.width(9.dp))
            Text(
                "“$text”",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontStyle = FontStyle.Italic,
            )
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    ChunkyCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconMedallion(icon, size = 38.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun InfoNote(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(11.dp), verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Ledakan kecil saat misi harian selesai. Ringan, satu kali, tanpa aset. */
@Composable
fun ConfettiBurst(trigger: Any?, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger == null) return@LaunchedEffect
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
    }
    val colors = listOf(BrandGreen, LeafGreen, Mango, Coral, BerryBlue, Lavender)
    Canvas(modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val center = Offset(size.width * 0.5f, size.height * 0.42f)
        repeat(22) { i ->
            val angle = (i * 360f / 22f + 11f) * (Math.PI / 180.0)
            val spread = size.minDimension * (0.10f + 0.42f * p)
            val x = center.x + cos(angle).toFloat() * spread
            val y = center.y + sin(angle).toFloat() * spread + p * p * 54f
            drawCircle(
                color = colors[i % colors.size],
                radius = (4.2f - p * 1.8f).dp.toPx(),
                center = Offset(x, y),
                alpha = (1f - p).coerceIn(0f, 1f),
            )
        }
    }
}

/** Animasi masuk lembut untuk daftar yang bertambah. */
@Composable
fun AppearAnimation(content: @Composable () -> Unit) {
    androidx.compose.animation.AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(220)) + androidx.compose.animation.expandVertically(tween(220)),
        content = { content() },
    )
}

@Composable
fun ExpandChevron(expanded: Boolean, tint: Color = MaterialTheme.colorScheme.primary) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "chevron",
    )
    Icon(
        Icons.Filled.KeyboardArrowDown,
        contentDescription = if (expanded) "Tutup" else "Buka",
        tint = tint,
        modifier = Modifier.size(24.dp).graphicsLayer { rotationZ = rotation },
    )
}
