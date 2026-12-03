package com.opallive.core.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight vector icons for OpalLive Bootstrap design-system components.
 * Built with [ImageVector.Builder] to avoid extra icon-pack dependencies.
 */
object OpalIcons {
    val ArrowBack: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "ArrowBack",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    fill = SolidColor(Color.Black),
                    pathFillType = PathFillType.NonZero,
                ) {
                    moveTo(20f, 11f)
                    horizontalLineTo(7.83f)
                    lineToRelative(5.59f, -5.59f)
                    lineTo(12f, 4f)
                    lineToRelative(-8f, 8f)
                    lineToRelative(8f, 8f)
                    lineToRelative(1.41f, -1.41f)
                    lineTo(7.83f, 13f)
                    horizontalLineTo(20f)
                    verticalLineToRelative(-2f)
                    close()
                }
            }.build()
    }

    val Notifications: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Notifications",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(18f, 8f)
                    arcToRelative(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = false, -12f, 0f)
                    curveToRelative(0f, 7f, -3f, 9f, -3f, 9f)
                    horizontalLineToRelative(18f)
                    reflectiveCurveToRelative(-3f, -2f, -3f, -9f)
                    moveTo(13.73f, 21f)
                    arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -3.46f, 0f)
                }
            }.build()
    }

    val Chat: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Chat",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(21f, 11.5f)
                    arcToRelative(8.38f, 8.38f, 0f, isMoreThanHalf = false, isPositiveArc = true, -0.9f, 3.8f)
                    arcToRelative(8.5f, 8.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, -7.6f, 4.7f)
                    arcToRelative(8.38f, 8.38f, 0f, isMoreThanHalf = false, isPositiveArc = true, -3.8f, -0.9f)
                    lineTo(3f, 21f)
                    lineToRelative(1.9f, -5.7f)
                    arcToRelative(8.38f, 8.38f, 0f, isMoreThanHalf = false, isPositiveArc = true, -0.9f, -3.8f)
                    arcToRelative(8.5f, 8.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 4.7f, -7.6f)
                    arcToRelative(8.38f, 8.38f, 0f, isMoreThanHalf = false, isPositiveArc = true, 3.8f, -0.9f)
                    horizontalLineToRelative(0.5f)
                    arcToRelative(8.48f, 8.48f, 0f, isMoreThanHalf = false, isPositiveArc = true, 8f, 8f)
                    close()
                }
            }.build()
    }

    val VideoCamera: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "VideoCamera",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    fill = SolidColor(Color.Black),
                    pathFillType = PathFillType.NonZero,
                ) {
                    moveTo(15f, 8f)
                    verticalLineToRelative(8f)
                    horizontalLineTo(5f)
                    verticalLineTo(8f)
                    horizontalLineToRelative(10f)
                    moveToRelative(1f, -2f)
                    horizontalLineTo(4f)
                    arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, -1f, 1f)
                    verticalLineToRelative(10f)
                    arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, 1f, 1f)
                    horizontalLineToRelative(12f)
                    arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, 1f, -1f)
                    verticalLineToRelative(-3.5f)
                    lineToRelative(4f, 4f)
                    verticalLineToRelative(-11f)
                    lineToRelative(-4f, 4f)
                    verticalLineTo(7f)
                    arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, -1f, -1f)
                    close()
                }
            }.build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "ChevronRight",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2.2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(9f, 6f)
                    lineToRelative(6f, 6f)
                    lineToRelative(-6f, 6f)
                }
            }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Lock",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(7f, 11f)
                    verticalLineTo(7f)
                    arcToRelative(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 10f, 0f)
                    verticalLineToRelative(4f)
                    moveTo(5f, 11f)
                    horizontalLineToRelative(14f)
                    verticalLineToRelative(10f)
                    horizontalLineTo(5f)
                    close()
                }
            }.build()
    }

    val Calendar: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Calendar",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(5f, 4f)
                    horizontalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 2f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, -2f)
                    verticalLineTo(6f)
                    arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, -2f)
                    close()
                    moveTo(16f, 2f)
                    verticalLineToRelative(4f)
                    moveTo(8f, 2f)
                    verticalLineToRelative(4f)
                    moveTo(3f, 10f)
                    horizontalLineToRelative(18f)
                }
            }.build()
    }

    val Clock: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Clock",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(12f, 2f)
                    arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0f, 20f)
                    arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0f, -20f)
                    moveTo(12f, 6f)
                    verticalLineToRelative(6f)
                    lineToRelative(4f, 2f)
                }
            }.build()
    }

    val MoreVert: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "MoreVert",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 8f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
                    reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
                    reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
                    close()
                    moveTo(12f, 10f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
                    reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
                    reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
                    close()
                    moveTo(12f, 16f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
                    reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
                    reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
                    close()
                }
            }.build()
    }

    val Add: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Add",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2.2f,
                    strokeLineCap = StrokeCap.Round,
                ) {
                    moveTo(12f, 5f)
                    verticalLineToRelative(14f)
                    moveTo(5f, 12f)
                    horizontalLineToRelative(14f)
                }
            }.build()
    }

    val Library: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Library",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(4f, 6f)
                    horizontalLineToRelative(16f)
                    verticalLineToRelative(13f)
                    horizontalLineTo(4f)
                    close()
                    moveTo(8f, 3f)
                    horizontalLineToRelative(8f)
                    moveTo(9f, 11f)
                    lineToRelative(6f, 2.5f)
                    lineTo(9f, 16f)
                    close()
                }
            }.build()
    }

    val Profile: ImageVector by lazy {
        ImageVector
            .Builder(
                name = "Profile",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply {
                path(
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.8f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                ) {
                    moveTo(12f, 12f)
                    arcToRelative(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0f, -8f)
                    arcToRelative(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0f, 8f)
                    moveTo(4f, 20f)
                    curveToRelative(0f, -3.5f, 3.5f, -5.5f, 8f, -5.5f)
                    reflectiveCurveToRelative(8f, 2f, 8f, 5.5f)
                }
            }.build()
    }
}
