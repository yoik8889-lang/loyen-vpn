package com.v2ray.ang.ui.loyen.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Minimal monoline SF-style icons (zero emojis used for UI chrome). */
object LoyenIcons {
    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.85f,
        builder: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(builder).build()

    val Home: ImageVector by lazy {
        strokeIcon("LoyenHome") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 10.5f); lineTo(12f, 3f); lineTo(21f, 10.5f)
                lineTo(21f, 20f); curveTo(21f, 20.55f, 20.55f, 21f, 20f, 21f)
                lineTo(14.5f, 21f); lineTo(14.5f, 14.5f); lineTo(9.5f, 14.5f)
                lineTo(9.5f, 21f); lineTo(4f, 21f); curveTo(3.45f, 21f, 3f, 20.55f, 3f, 20f); close()
            }
        }
    }

    val Globe: ImageVector by lazy {
        strokeIcon("LoyenGlobe") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, true, -0.01f, 0f); close()
                moveTo(3.5f, 9.2f); lineTo(20.5f, 9.2f)
                moveTo(3.5f, 14.8f); lineTo(20.5f, 14.8f)
                moveTo(12f, 3f); curveTo(8.5f, 7f, 8.5f, 17f, 12f, 21f)
                moveTo(12f, 3f); curveTo(15.5f, 7f, 15.5f, 17f, 12f, 21f)
            }
        }
    }

    val Plans: ImageVector by lazy {
        strokeIcon("LoyenPlans") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 5f); lineTo(19f, 5f); curveTo(20.1f, 5f, 21f, 5.9f, 21f, 7f)
                lineTo(21f, 17f); curveTo(21f, 18.1f, 20.1f, 19f, 19f, 19f)
                lineTo(5f, 19f); curveTo(3.9f, 19f, 3f, 18.1f, 3f, 17f)
                lineTo(3f, 7f); curveTo(3f, 5.9f, 3.9f, 5f, 5f, 5f); close()
                moveTo(3f, 10f); lineTo(21f, 10f)
                moveTo(7f, 15f); lineTo(11f, 15f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("LoyenSettings") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 9f); arcToRelative(3f, 3f, 0f, true, true, -0.01f, 0f); close()
                moveTo(12f, 2.5f); lineTo(12f, 5f)
                moveTo(12f, 19f); lineTo(12f, 21.5f)
                moveTo(2.5f, 12f); lineTo(5f, 12f)
                moveTo(19f, 12f); lineTo(21.5f, 12f)
                moveTo(5.3f, 5.3f); lineTo(7.1f, 7.1f)
                moveTo(16.9f, 16.9f); lineTo(18.7f, 18.7f)
                moveTo(18.7f, 5.3f); lineTo(16.9f, 7.1f)
                moveTo(7.1f, 16.9f); lineTo(5.3f, 18.7f)
                moveTo(12f, 6f); arcToRelative(6f, 6f, 0f, true, true, -0.01f, 0f); close()
            }
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("LoyenPlus") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val Bolt: ImageVector by lazy {
        strokeIcon("LoyenBolt") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(13f, 2f); lineTo(4f, 13.5f); lineTo(12f, 13.5f); lineTo(11f, 22f); lineTo(20f, 10.5f); lineTo(12f, 10.5f); close()
            }
        }
    }

    val Link: ImageVector by lazy {
        strokeIcon("LoyenLink") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round) {
                moveTo(10f, 13f); curveTo(11.1f, 14.5f, 13.2f, 15f, 14.8f, 14f); lineTo(18.4f, 10.4f)
                curveTo(19.9f, 8.9f, 19.9f, 6.4f, 18.4f, 4.9f); curveTo(16.9f, 3.4f, 14.4f, 3.4f, 12.9f, 4.9f); lineTo(11.2f, 6.6f)
                moveTo(14f, 11f); curveTo(12.9f, 9.5f, 10.8f, 9f, 9.2f, 10f); lineTo(5.6f, 13.6f)
                curveTo(4.1f, 15.1f, 4.1f, 17.6f, 5.6f, 19.1f); curveTo(7.1f, 20.6f, 9.6f, 20.6f, 11.1f, 19.1f); lineTo(12.8f, 17.4f)
            }
        }
    }

    val QrScan: ImageVector by lazy {
        strokeIcon("LoyenQrScan") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 8f); lineTo(3f, 5f); curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f); lineTo(8f, 3f)
                moveTo(16f, 3f); lineTo(19f, 3f); curveTo(20.1f, 3f, 21f, 3.9f, 21f, 5f); lineTo(21f, 8f)
                moveTo(21f, 16f); lineTo(21f, 19f); curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f); lineTo(16f, 21f)
                moveTo(8f, 21f); lineTo(5f, 21f); curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f); lineTo(3f, 16f)
                moveTo(7f, 12f); lineTo(17f, 12f)
            }
        }
    }

    val Gallery: ImageVector by lazy {
        strokeIcon("LoyenGallery") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 3f); lineTo(19f, 3f); curveTo(20.1f, 3f, 21f, 3.9f, 21f, 5f)
                lineTo(21f, 19f); curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f)
                lineTo(5f, 21f); curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f)
                lineTo(3f, 5f); curveTo(3f, 3.9f, 3.9f, 3f, 5f, 3f); close()
                moveTo(8.5f, 8.5f); arcToRelative(1.2f, 1.2f, 0f, true, true, -0.01f, 0f); close()
                moveTo(21f, 15.5f); lineTo(16f, 10.5f); lineTo(6f, 21f)
            }
        }
    }

    val Code: ImageVector by lazy {
        strokeIcon("LoyenCode") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(16f, 18f); lineTo(22f, 12f); lineTo(16f, 6f)
                moveTo(8f, 6f); lineTo(2f, 12f); lineTo(8f, 18f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("LoyenSearch") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round) {
                moveTo(11f, 4f); arcToRelative(7f, 7f, 0f, true, true, -0.01f, 0f); close()
                moveTo(20f, 20f); lineTo(16.2f, 16.2f)
            }
        }
    }

    val StarOutline: ImageVector by lazy {
        strokeIcon("LoyenStarOutline") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); lineTo(14.8f, 8.7f); lineTo(21f, 9.6f); lineTo(16.5f, 14f)
                lineTo(17.6f, 20.2f); lineTo(12f, 17.3f); lineTo(6.4f, 20.2f); lineTo(7.5f, 14f)
                lineTo(3f, 9.6f); lineTo(9.2f, 8.7f); close()
            }
        }
    }

    val StarFilled: ImageVector by lazy {
        strokeIcon("LoyenStarFilled") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); lineTo(14.8f, 8.7f); lineTo(21f, 9.6f); lineTo(16.5f, 14f)
                lineTo(17.6f, 20.2f); lineTo(12f, 17.3f); lineTo(6.4f, 20.2f); lineTo(7.5f, 14f)
                lineTo(3f, 9.6f); lineTo(9.2f, 8.7f); close()
            }
        }
    }

    val ArrowDown: ImageVector by lazy {
        strokeIcon("LoyenArrowDown") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(6f, 13f); lineTo(12f, 19f); lineTo(18f, 13f)
            }
        }
    }

    val ArrowUp: ImageVector by lazy {
        strokeIcon("LoyenArrowUp") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 19f); lineTo(12f, 5f)
                moveTo(6f, 11f); lineTo(12f, 5f); lineTo(18f, 11f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("LoyenRefresh") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12f); arcToRelative(9f, 9f, 0f, true, true, -2.6f, -6.36f)
                lineTo(21f, 8f)
                moveTo(21f, 3f); lineTo(21f, 8f); lineTo(16f, 8f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("LoyenTrash") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
                moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        strokeIcon("LoyenEdit") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 20f); lineTo(8f, 19f); lineTo(19f, 8f); lineTo(16f, 5f); lineTo(5f, 16f); close()
                moveTo(14f, 7f); lineTo(17f, 10f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("LoyenCheck") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12.5f); lineTo(9.8f, 17.5f); lineTo(19.5f, 6.5f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        strokeIcon("LoyenShield") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); lineTo(20f, 6f); lineTo(20f, 12f)
                curveTo(20f, 16.6f, 16.5f, 19.9f, 12f, 21f)
                curveTo(7.5f, 19.9f, 4f, 16.6f, 4f, 12f); lineTo(4f, 6f); close()
            }
        }
    }

    val Send: ImageVector by lazy {
        strokeIcon("LoyenSend") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 3f); lineTo(14f, 21f); lineTo(10.5f, 13.5f); lineTo(3f, 10f); close()
                moveTo(21f, 3f); lineTo(10.5f, 13.5f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        strokeIcon("LoyenBell") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 9f); curveTo(18f, 5.7f, 15.3f, 3f, 12f, 3f); curveTo(8.7f, 3f, 6f, 5.7f, 6f, 9f)
                lineTo(6f, 15f); lineTo(4f, 17f); lineTo(20f, 17f); lineTo(18f, 15f); close()
                moveTo(10f, 20f); curveTo(10.6f, 21f, 13.4f, 21f, 14f, 20f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        strokeIcon("LoyenPalette") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); arcToRelative(9f, 9f, 0f, true, false, 0f, 18f)
                curveTo(13.8f, 21f, 14.2f, 19.6f, 13.5f, 18.2f)
                curveTo(12.9f, 17f, 13.8f, 15.5f, 15.2f, 15.5f); lineTo(18f, 15.5f)
                curveTo(20.1f, 15.5f, 21f, 13.8f, 21f, 12f)
                curveTo(21f, 7f, 17f, 3f, 12f, 3f); close()
            }
        }
    }

    val Sliders: ImageVector by lazy {
        strokeIcon("LoyenSliders") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
                moveTo(9f, 5f); lineTo(9f, 9f)
                moveTo(15f, 10f); lineTo(15f, 14f)
                moveTo(11f, 15f); lineTo(11f, 19f)
            }
        }
    }

    val Info: ImageVector by lazy {
        strokeIcon("LoyenInfo") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 3f); arcToRelative(9f, 9f, 0f, true, true, -0.01f, 0f); close()
                moveTo(12f, 11f); lineTo(12f, 16.5f)
                moveTo(12f, 7.6f); lineTo(12f, 7.8f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("LoyenClose") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val ChevronEnd: ImageVector by lazy {
        strokeIcon("LoyenChevronEnd") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        strokeIcon("LoyenCopy") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 9f); lineTo(20f, 9f); lineTo(20f, 20f); lineTo(9f, 20f); close()
                moveTo(5f, 15f); lineTo(4f, 15f); lineTo(4f, 4f); lineTo(15f, 4f); lineTo(15f, 5f)
            }
        }
    }
}
