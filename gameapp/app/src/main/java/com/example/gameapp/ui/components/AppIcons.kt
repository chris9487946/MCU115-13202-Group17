package com.example.gameapp.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight built-in Material-style vector icons so the app stays
 * self-contained without adding material-icons-extended as a dependency.
 */
object AppIcons {

    val Home: ImageVector by lazy {
        ImageVector.Builder("Home", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 20f); verticalLineToRelative(-6f); horizontalLineToRelative(4f)
                verticalLineToRelative(6f); horizontalLineToRelative(5f); verticalLineToRelative(-8f)
                horizontalLineToRelative(3f); lineTo(12f, 3f); lineTo(2f, 12f)
                horizontalLineToRelative(3f); verticalLineToRelative(8f); close()
            }
        }.build()
    }

    val Star: ImageVector by lazy {
        ImageVector.Builder("Star", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 17.27f); lineTo(18.18f, 21f); lineToRelative(-1.64f, -7.03f)
                lineTo(22f, 9.24f); lineToRelative(-7.19f, -0.61f); lineTo(12f, 2f)
                lineTo(9.19f, 8.63f); lineTo(2f, 9.24f); lineToRelative(5.46f, 4.73f)
                lineTo(5.82f, 21f); close()
            }
        }.build()
    }

    val StarOutline: ImageVector by lazy {
        ImageVector.Builder("StarOutline", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(22f, 9.24f); lineToRelative(-7.19f, -0.62f); lineTo(12f, 2f)
                lineTo(9.19f, 8.63f); lineTo(2f, 9.24f); lineToRelative(5.46f, 4.73f)
                lineTo(5.82f, 21f); lineTo(12f, 17.27f); lineTo(18.18f, 21f)
                lineToRelative(-1.63f, -7.03f); lineTo(22f, 9.24f); close()
                moveTo(12f, 15.4f); lineToRelative(-3.76f, 2.27f); lineToRelative(1f, -4.28f)
                lineToRelative(-3.32f, -2.88f); lineToRelative(4.38f, -0.38f)
                lineTo(12f, 6.1f); lineToRelative(1.71f, 4.04f); lineToRelative(4.38f, 0.38f)
                lineToRelative(-3.32f, 2.88f); lineToRelative(1f, 4.28f); lineTo(12f, 15.4f); close()
            }
        }.build()
    }

    val Heart: ImageVector by lazy {
        ImageVector.Builder("Heart", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 21.35f); lineToRelative(-1.45f, -1.32f)
                curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
                curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
                curveToRelative(1.74f, 0f, 3.41f, 0.81f, 4.5f, 2.09f)
                curveTo(13.09f, 3.81f, 14.76f, 3f, 16.5f, 3f)
                curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
                curveToRelative(0f, 3.78f, -3.4f, 6.86f, -8.55f, 11.54f)
                lineTo(12f, 21.35f); close()
            }
        }.build()
    }

    val HeartOutline: ImageVector by lazy {
        ImageVector.Builder("HeartOutline", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineJoin = StrokeJoin.Round,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 20.5f); lineToRelative(-1.2f, -1.1f)
                curveTo(6.1f, 15.1f, 3f, 12.3f, 3f, 8.7f)
                curveTo(3f, 6.0f, 5.1f, 4f, 7.7f, 4f)
                curveToRelative(1.6f, 0f, 3.2f, 0.8f, 4.3f, 2.1f)
                curveTo(13.1f, 4.8f, 14.7f, 4f, 16.3f, 4f)
                curveTo(18.9f, 4f, 21f, 6.0f, 21f, 8.7f)
                curveToRelative(0f, 3.6f, -3.1f, 6.4f, -7.8f, 10.7f)
                lineTo(12f, 20.5f); close()
            }
        }.build()
    }

    val Comment: ImageVector by lazy {
        ImageVector.Builder("Comment", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 2f); horizontalLineTo(4f)
                curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(12f)
                curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(14f)
                lineToRelative(4f, 4f); verticalLineTo(4f)
                curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
                moveTo(8f, 11f); horizontalLineTo(6f); verticalLineTo(9f); horizontalLineToRelative(2f); close()
                moveTo(13f, 11f); horizontalLineToRelative(-2f); verticalLineTo(9f); horizontalLineToRelative(2f); close()
                moveTo(18f, 11f); horizontalLineToRelative(-2f); verticalLineTo(9f); horizontalLineToRelative(2f); close()
            }
        }.build()
    }

    val Person: ImageVector by lazy {
        ImageVector.Builder("Person", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 12f)
                curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
                reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
                reflectiveCurveToRelative(-4f, 1.79f, -4f, 4f)
                reflectiveCurveToRelative(1.79f, 4f, 4f, 4f); close()
                moveTo(12f, 14f)
                curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
                verticalLineToRelative(2f); horizontalLineToRelative(16f); verticalLineToRelative(-2f)
                curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f); close()
            }
        }.build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder("Search", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.5f, 14f); horizontalLineToRelative(-0.79f); lineToRelative(-0.28f, -0.27f)
                curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
                curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
                reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
                reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
                curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
                lineToRelative(0.27f, 0.28f); verticalLineToRelative(0.79f)
                lineToRelative(5f, 4.99f); lineTo(20.49f, 19f); lineToRelative(-4.99f, -5f); close()
                moveTo(9.5f, 14f)
                curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
                reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
                reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
                reflectiveCurveTo(11.99f, 14f, 9.5f, 14f); close()
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder("Close", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 6.41f); lineTo(17.59f, 5f); lineTo(12f, 10.59f)
                lineTo(6.41f, 5f); lineTo(5f, 6.41f); lineTo(10.59f, 12f)
                lineTo(5f, 17.59f); lineTo(6.41f, 19f); lineTo(12f, 13.41f)
                lineTo(17.59f, 19f); lineTo(19f, 17.59f); lineTo(13.41f, 12f); close()
            }
        }.build()
    }

    val Back: ImageVector by lazy {
        ImageVector.Builder("Back", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(15.41f, 7.41f); lineTo(14f, 6f); lineToRelative(-6f, 6f)
                lineToRelative(6f, 6f); lineToRelative(1.41f, -1.41f); lineTo(10.83f, 12f); close()
            }
        }.build()
    }

    val ArrowDropDown: ImageVector by lazy {
        ImageVector.Builder("ArrowDropDown", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 10f); lineToRelative(5f, 5f); lineToRelative(5f, -5f); close()
            }
        }.build()
    }

    val Grid: ImageVector by lazy {
        ImageVector.Builder("Grid", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 4f); horizontalLineToRelative(6f); verticalLineToRelative(6f); horizontalLineTo(4f); close()
                moveTo(14f, 4f); horizontalLineToRelative(6f); verticalLineToRelative(6f); horizontalLineToRelative(-6f); close()
                moveTo(4f, 14f); horizontalLineToRelative(6f); verticalLineToRelative(6f); horizontalLineTo(4f); close()
                moveTo(14f, 14f); horizontalLineToRelative(6f); verticalLineToRelative(6f); horizontalLineToRelative(-6f); close()
            }
        }.build()
    }

    val Gamepad: ImageVector by lazy {
        ImageVector.Builder("Gamepad", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(7.5f, 6f); horizontalLineToRelative(9f)
                curveTo(19.54f, 6f, 22f, 8.46f, 22f, 11.5f)
                lineToRelative(-0.8f, 4.9f)
                curveTo(20.9f, 18.1f, 19.4f, 19.3f, 17.7f, 19.3f)
                curveToRelative(-1.1f, 0f, -2.1f, -0.5f, -2.8f, -1.4f)
                lineTo(13.6f, 16f); horizontalLineToRelative(-3.2f); lineToRelative(-1.3f, 1.9f)
                curveTo(8.4f, 18.8f, 7.4f, 19.3f, 6.3f, 19.3f)
                curveToRelative(-1.7f, 0f, -3.2f, -1.2f, -3.5f, -2.9f)
                lineTo(2f, 11.5f); curveTo(2f, 8.46f, 4.46f, 6f, 7.5f, 6f); close()
                // D-pad cutout
                moveTo(7.5f, 9.2f); horizontalLineToRelative(1.4f); verticalLineToRelative(1.6f)
                horizontalLineToRelative(1.6f); verticalLineToRelative(1.4f); horizontalLineTo(8.9f)
                verticalLineToRelative(1.6f); horizontalLineTo(7.5f); verticalLineToRelative(-1.6f)
                horizontalLineTo(5.9f); verticalLineToRelative(-1.4f); horizontalLineToRelative(1.6f); close()
                // Buttons cutout
                moveTo(15.5f, 10.1f)
                curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
                reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
                reflectiveCurveToRelative(0.45f, -1f, 1f, -1f); close()
                moveTo(17.8f, 12.1f)
                curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
                reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
                reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
                reflectiveCurveToRelative(0.45f, -1f, 1f, -1f); close()
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f); lineToRelative(4.5f, 4.5f); lineTo(19f, 7.5f)
            }
        }.build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder("Play", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 5f); verticalLineToRelative(14f); lineToRelative(11f, -7f); close()
            }
        }.build()
    }

    val Globe: ImageVector by lazy {
        ImageVector.Builder("Globe", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round
            ) {
                // Outer circle
                moveTo(12f, 3f)
                curveToRelative(4.97f, 0f, 9f, 4.03f, 9f, 9f)
                reflectiveCurveToRelative(-4.03f, 9f, -9f, 9f)
                reflectiveCurveToRelative(-9f, -4.03f, -9f, -9f)
                reflectiveCurveToRelative(4.03f, -9f, 9f, -9f); close()
                // Meridian
                moveTo(12f, 3f)
                curveToRelative(2.5f, 2.5f, 3.8f, 5.7f, 3.8f, 9f)
                reflectiveCurveToRelative(-1.3f, 6.5f, -3.8f, 9f)
                moveTo(12f, 3f)
                curveToRelative(-2.5f, 2.5f, -3.8f, 5.7f, -3.8f, 9f)
                reflectiveCurveToRelative(1.3f, 6.5f, 3.8f, 9f)
                // Equator
                moveTo(3.5f, 12f); horizontalLineToRelative(17f)
            }
        }.build()
    }

    val Info: ImageVector by lazy {
        ImageVector.Builder("Info", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
                reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f); close()
                moveTo(11f, 7f); horizontalLineToRelative(2f); verticalLineToRelative(2f); horizontalLineToRelative(-2f); close()
                moveTo(11f, 11f); horizontalLineToRelative(2f); verticalLineToRelative(6f); horizontalLineToRelative(-2f); close()
            }
        }.build()
    }

    val Clock: ImageVector by lazy {
        ImageVector.Builder("Clock", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                curveToRelative(4.97f, 0f, 9f, 4.03f, 9f, 9f)
                reflectiveCurveToRelative(-4.03f, 9f, -9f, 9f)
                reflectiveCurveToRelative(-9f, -4.03f, -9f, -9f)
                reflectiveCurveToRelative(4.03f, -9f, 9f, -9f); close()
                moveTo(12f, 7f); verticalLineToRelative(5f); lineToRelative(3.5f, 2f)
            }
        }.build()
    }

    val Email: ImageVector by lazy {
        ImageVector.Builder("Email", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(4f, 4f); horizontalLineToRelative(16f)
                curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f); verticalLineToRelative(12f)
                curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f); horizontalLineTo(4f)
                curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f); verticalLineTo(6f)
                curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f); close()
                moveTo(12f, 13f); lineTo(4f, 8f); verticalLineTo(18f); horizontalLineToRelative(16f)
                verticalLineTo(8f); lineTo(12f, 13f); close()
                moveTo(12f, 11f); lineTo(20f, 6f); horizontalLineTo(4f); close()
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder("Lock", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                moveTo(18f, 8f); horizontalLineToRelative(-1f); verticalLineTo(6f)
                curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f)
                reflectiveCurveTo(7f, 3.24f, 7f, 6f); verticalLineToRelative(2f); horizontalLineTo(6f)
                curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(10f)
                curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(12f)
                curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(10f)
                curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f); close()
                moveTo(9f, 6f); curveToRelative(0f, -1.66f, 1.34f, -3f, 3f, -3f)
                reflectiveCurveToRelative(3f, 1.34f, 3f, 3f); verticalLineToRelative(2f); horizontalLineTo(9f); close()
                moveTo(12f, 13f); curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
                reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f); reflectiveCurveToRelative(-2f, -0.9f, -2f, -2f)
                reflectiveCurveToRelative(0.9f, -2f, 2f, -2f); close()
            }
        }.build()
    }

    val Eye: ImageVector by lazy {
        ImageVector.Builder("Eye", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(2f, 12f)
                curveToRelative(2.2f, -4.5f, 6f, -7f, 10f, -7f)
                reflectiveCurveToRelative(7.8f, 2.5f, 10f, 7f)
                curveToRelative(-2.2f, 4.5f, -6f, 7f, -10f, 7f)
                reflectiveCurveToRelative(-7.8f, -2.5f, -10f, -7f); close()
                moveTo(12f, 9.5f)
                curveToRelative(1.38f, 0f, 2.5f, 1.12f, 2.5f, 2.5f)
                reflectiveCurveToRelative(-1.12f, 2.5f, -2.5f, 2.5f)
                reflectiveCurveToRelative(-2.5f, -1.12f, -2.5f, -2.5f)
                reflectiveCurveToRelative(1.12f, -2.5f, 2.5f, -2.5f); close()
            }
        }.build()
    }

    val EyeOff: ImageVector by lazy {
        ImageVector.Builder("EyeOff", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 3f); lineTo(21f, 21f)
                moveTo(10.5f, 10.7f); curveToRelative(-0.8f, 0.8f, -0.8f, 2.1f, 0f, 2.9f)
                curveToRelative(0.8f, 0.8f, 2.1f, 0.8f, 2.9f, 0f)
                moveTo(6.2f, 6.4f); curveTo(4.4f, 7.6f, 3f, 9.6f, 2f, 12f)
                curveToRelative(2.2f, 4.5f, 6f, 7f, 10f, 7f)
                curveToRelative(1.9f, 0f, 3.8f, -0.6f, 5.4f, -1.6f)
                moveTo(9.8f, 5.2f); curveTo(10.5f, 5.1f, 11.3f, 5f, 12f, 5f)
                curveToRelative(4f, 0f, 7.8f, 2.5f, 10f, 7f)
                curveToRelative(-0.6f, 1.3f, -1.4f, 2.4f, -2.4f, 3.4f)
            }
        }.build()
    }

    val Send: ImageVector by lazy {
        ImageVector.Builder("Send", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(2.01f, 21f); lineTo(23f, 12f); lineTo(2.01f, 3f)
                lineTo(2f, 10f); lineToRelative(15f, 2f); lineToRelative(-15f, 2f); close()
            }
        }.build()
    }

    val Delete: ImageVector by lazy {
        ImageVector.Builder("Delete", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f); curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(8f)
                curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f); verticalLineTo(7f); horizontalLineTo(6f); close()
                moveTo(19f, 4f); horizontalLineToRelative(-3.5f); lineToRelative(-1f, -1f); horizontalLineToRelative(-5f)
                lineToRelative(-1f, 1f); horizontalLineTo(5f); verticalLineToRelative(2f); horizontalLineToRelative(14f); close()
            }
        }.build()
    }

    val Sync: ImageVector by lazy {
        ImageVector.Builder("Sync", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 11f); curveToRelative(-0.5f, -4.2f, -4f, -7.5f, -8.3f, -7.5f)
                curveToRelative(-2.7f, 0f, -5.2f, 1.3f, -6.7f, 3.4f)
                moveTo(4f, 4f); verticalLineToRelative(3.5f); horizontalLineToRelative(3.5f)
                moveTo(4f, 13f); curveToRelative(0.5f, 4.2f, 4f, 7.5f, 8.3f, 7.5f)
                curveToRelative(2.7f, 0f, 5.2f, -1.3f, 6.7f, -3.4f)
                moveTo(20f, 20f); verticalLineToRelative(-3.5f); horizontalLineToRelative(-3.5f)
            }
        }.build()
    }

    val Logout: ImageVector by lazy {
        ImageVector.Builder("Logout", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 7f); lineToRelative(-1.41f, 1.41f); lineTo(18.17f, 11f); horizontalLineTo(8f)
                verticalLineToRelative(2f); horizontalLineToRelative(10.17f); lineToRelative(-2.58f, 2.58f)
                lineTo(17f, 17f); lineToRelative(5f, -5f); close()
                moveTo(4f, 5f); horizontalLineToRelative(8f); verticalLineTo(3f); horizontalLineTo(4f)
                curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f); verticalLineToRelative(14f)
                curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f); horizontalLineToRelative(8f)
                verticalLineToRelative(-2f); horizontalLineTo(4f); close()
            }
        }.build()
    }

    val Wifi: ImageVector by lazy {
        ImageVector.Builder("Wifi", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(2f, 9f); curveToRelative(5.5f, -5.2f, 14.5f, -5.2f, 20f, 0f)
                moveTo(5.5f, 12.7f); curveToRelative(3.6f, -3.5f, 9.4f, -3.5f, 13f, 0f)
                moveTo(9f, 16.2f); curveToRelative(1.7f, -1.6f, 4.3f, -1.6f, 6f, 0f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 18.2f)
                curveToRelative(0.75f, 0f, 1.35f, 0.6f, 1.35f, 1.35f)
                reflectiveCurveToRelative(-0.6f, 1.35f, -1.35f, 1.35f)
                reflectiveCurveToRelative(-1.35f, -0.6f, -1.35f, -1.35f)
                reflectiveCurveToRelative(0.6f, -1.35f, 1.35f, -1.35f); close()
            }
        }.build()
    }

    val WifiOff: ImageVector by lazy {
        ImageVector.Builder("WifiOff", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(3f, 3f); lineTo(21f, 21f)
                moveTo(2f, 9f); curveToRelative(1.9f, -1.8f, 4.2f, -3.1f, 6.6f, -3.6f)
                moveTo(12.6f, 5.1f); curveToRelative(3.4f, 0.2f, 6.8f, 1.5f, 9.4f, 3.9f)
                moveTo(5.5f, 12.7f); curveToRelative(1.1f, -1f, 2.3f, -1.8f, 3.6f, -2.2f)
                moveTo(15.2f, 10.6f); curveToRelative(1.2f, 0.5f, 2.3f, 1.2f, 3.3f, 2.1f)
                moveTo(9f, 16.2f); curveToRelative(1.7f, -1.6f, 4.3f, -1.6f, 6f, 0f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 18.2f)
                curveToRelative(0.75f, 0f, 1.35f, 0.6f, 1.35f, 1.35f)
                reflectiveCurveToRelative(-0.6f, 1.35f, -1.35f, 1.35f)
                reflectiveCurveToRelative(-1.35f, -0.6f, -1.35f, -1.35f)
                reflectiveCurveToRelative(0.6f, -1.35f, 1.35f, -1.35f); close()
            }
        }.build()
    }

    val Sparkle: ImageVector by lazy {
        ImageVector.Builder("Sparkle", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                lineTo(14.6f, 9.4f)
                lineTo(22f, 12f)
                lineTo(14.6f, 14.6f)
                lineTo(12f, 22f)
                lineTo(9.4f, 14.6f)
                lineTo(2f, 12f)
                lineTo(9.4f, 9.4f); close()
            }
        }.build()
    }
}
