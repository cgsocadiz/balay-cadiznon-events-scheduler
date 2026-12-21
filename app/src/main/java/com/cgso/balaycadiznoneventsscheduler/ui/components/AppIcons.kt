package com.cgso.balaycadiznoneventsscheduler.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight vector icons so the app does not depend on material-icons-extended,
 * keeping the APK minimal while maintaining crisp 24dp stroke iconography.
 */
object AppIcons {
    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    private val stroke = SolidColor(Color.Black)

    val Dashboard: ImageVector by lazy {
        icon("Dashboard") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 3f); horizontalLineTo(9f)
                quadTo(10f, 3f, 10f, 4f); verticalLineTo(10f)
                quadTo(10f, 11f, 9f, 11f); horizontalLineTo(4f)
                quadTo(3f, 11f, 3f, 10f); verticalLineTo(4f)
                quadTo(3f, 3f, 4f, 3f); close()

                moveTo(15f, 3f); horizontalLineTo(20f)
                quadTo(21f, 3f, 21f, 4f); verticalLineTo(7f)
                quadTo(21f, 8f, 20f, 8f); horizontalLineTo(15f)
                quadTo(14f, 8f, 14f, 7f); verticalLineTo(4f)
                quadTo(14f, 3f, 15f, 3f); close()

                moveTo(15f, 12f); horizontalLineTo(20f)
                quadTo(21f, 12f, 21f, 13f); verticalLineTo(20f)
                quadTo(21f, 21f, 20f, 21f); horizontalLineTo(15f)
                quadTo(14f, 21f, 14f, 20f); verticalLineTo(13f)
                quadTo(14f, 12f, 15f, 12f); close()

                moveTo(4f, 15f); horizontalLineTo(9f)
                quadTo(10f, 15f, 10f, 16f); verticalLineTo(20f)
                quadTo(10f, 21f, 9f, 21f); horizontalLineTo(4f)
                quadTo(3f, 21f, 3f, 20f); verticalLineTo(16f)
                quadTo(3f, 15f, 4f, 15f); close()
            }
        }
    }

    val Calendar: ImageVector by lazy {
        icon("Calendar") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 4f); horizontalLineTo(19f)
                quadTo(21f, 4f, 21f, 6f); verticalLineTo(19f)
                quadTo(21f, 21f, 19f, 21f); horizontalLineTo(5f)
                quadTo(3f, 21f, 3f, 19f); verticalLineTo(6f)
                quadTo(3f, 4f, 5f, 4f); close()
                moveTo(16f, 2f); verticalLineTo(6f)
                moveTo(8f, 2f); verticalLineTo(6f)
                moveTo(3f, 10f); horizontalLineTo(21f)
            }
        }
    }

    val Payments: ImageVector by lazy {
        icon("Payments") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 6f); horizontalLineTo(21f)
                quadTo(22f, 6f, 22f, 7f); verticalLineTo(17f)
                quadTo(22f, 18f, 21f, 18f); horizontalLineTo(3f)
                quadTo(2f, 18f, 2f, 17f); verticalLineTo(7f)
                quadTo(2f, 6f, 3f, 6f); close()
                moveTo(2f, 10f); horizontalLineTo(22f)
                moveTo(6f, 14f); horizontalLineTo(10f)
            }
        }
    }

    val Team: ImageVector by lazy {
        icon("Team") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(16f, 21f); verticalLineTo(19f)
                quadTo(16f, 15.5f, 12f, 15.5f); horizontalLineTo(6f)
                quadTo(2f, 15.5f, 2f, 19f); verticalLineTo(21f)
                moveTo(9f, 11f)
                arcTo(4f, 4f, 0f, true, true, 9.01f, 11f)
                moveTo(22f, 21f); verticalLineTo(19f)
                quadTo(22f, 16f, 19f, 15.6f)
                moveTo(16f, 3.3f)
                quadTo(19f, 4.2f, 19f, 7f)
                quadTo(19f, 9.8f, 16f, 10.7f)
            }
        }
    }

    val Add: ImageVector by lazy {
        icon("Add") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); verticalLineTo(19f)
                moveTo(5f, 12f); horizontalLineTo(19f)
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        icon("ArrowBack") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 12f); horizontalLineTo(5f)
                moveTo(12f, 19f); lineTo(5f, 12f); lineTo(12f, 5f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        icon("ChevronLeft") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 18f); lineTo(9f, 12f); lineTo(15f, 6f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 18f); lineTo(15f, 12f); lineTo(9f, 6f)
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 19f)
                arcTo(8f, 8f, 0f, true, true, 11.01f, 19f)
                moveTo(21f, 21f); lineTo(16.65f, 16.65f)
            }
        }
    }

    val Close: ImageVector by lazy {
        icon("Close") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(18f, 6f); lineTo(6f, 18f)
                moveTo(6f, 6f); lineTo(18f, 18f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        icon("Edit") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 20f); horizontalLineTo(21f)
                moveTo(16.5f, 3.5f)
                lineTo(20.5f, 7.5f)
                lineTo(7f, 21f)
                horizontalLineTo(3f)
                verticalLineTo(17f)
                close()
            }
        }
    }

    val Delete: ImageVector by lazy {
        icon("Delete") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 6f); horizontalLineTo(21f)
                moveTo(8f, 6f); verticalLineTo(4f); horizontalLineTo(16f); verticalLineTo(6f)
                moveTo(19f, 6f); verticalLineTo(20f); quadTo(19f, 21f, 18f, 21f); horizontalLineTo(6f)
                quadTo(5f, 21f, 5f, 20f); verticalLineTo(6f)
                moveTo(10f, 11f); verticalLineTo(17f)
                moveTo(14f, 11f); verticalLineTo(17f)
            }
        }
    }

    val Clock: ImageVector by lazy {
        icon("Clock") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 21f)
                arcTo(9f, 9f, 0f, true, true, 12.01f, 21f)
                moveTo(12f, 7f); verticalLineTo(12f); lineTo(15.5f, 14f)
            }
        }
    }

    val Building: ImageVector by lazy {
        icon("Building") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 21f); horizontalLineTo(21f)
                moveTo(5f, 21f); verticalLineTo(7f); lineTo(12f, 3f); lineTo(19f, 7f); verticalLineTo(21f)
                moveTo(9f, 21f); verticalLineTo(15f); horizontalLineTo(15f); verticalLineTo(21f)
                moveTo(9f, 10f); horizontalLineTo(10f)
                moveTo(14f, 10f); horizontalLineTo(15f)
            }
        }
    }

    val Warning: ImageVector by lazy {
        icon("Warning") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); lineTo(22f, 20f); horizontalLineTo(2f); close()
                moveTo(12f, 10f); verticalLineTo(14f)
                moveTo(12f, 17f); horizontalLineTo(12.01f)
            }
        }
    }

    val Check: ImageVector by lazy {
        icon("Check") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20f, 6f); lineTo(9f, 17f); lineTo(4f, 12f)
            }
        }
    }

    val Logout: ImageVector by lazy {
        icon("Logout") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 21f); horizontalLineTo(5f)
                quadTo(3f, 21f, 3f, 19f); verticalLineTo(5f)
                quadTo(3f, 3f, 5f, 3f); horizontalLineTo(9f)
                moveTo(16f, 17f); lineTo(21f, 12f); lineTo(16f, 7f)
                moveTo(21f, 12f); horizontalLineTo(9f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        icon("Lock") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 11f); horizontalLineTo(19f)
                quadTo(20f, 11f, 20f, 12f); verticalLineTo(20f)
                quadTo(20f, 21f, 19f, 21f); horizontalLineTo(5f)
                quadTo(4f, 21f, 4f, 20f); verticalLineTo(12f)
                quadTo(4f, 11f, 5f, 11f); close()
                moveTo(7f, 11f); verticalLineTo(7f)
                arcTo(5f, 5f, 0f, true, true, 17f, 7f); verticalLineTo(11f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        icon("Sun") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 16f)
                arcTo(4f, 4f, 0f, true, true, 12.01f, 16f)
                moveTo(12f, 2f); verticalLineTo(4f)
                moveTo(12f, 20f); verticalLineTo(22f)
                moveTo(4.93f, 4.93f); lineTo(6.34f, 6.34f)
                moveTo(17.66f, 17.66f); lineTo(19.07f, 19.07f)
                moveTo(2f, 12f); horizontalLineTo(4f)
                moveTo(20f, 12f); horizontalLineTo(22f)
                moveTo(4.93f, 19.07f); lineTo(6.34f, 17.66f)
                moveTo(17.66f, 6.34f); lineTo(19.07f, 4.93f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        icon("Moon") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12.8f)
                arcTo(9f, 9f, 0f, true, true, 11.2f, 3f)
                arcTo(7f, 7f, 0f, false, false, 21f, 12.8f)
                close()
            }
        }
    }

    val Phone: ImageVector by lazy {
        icon("Phone") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 2f); horizontalLineTo(16f)
                quadTo(18f, 2f, 18f, 4f); verticalLineTo(20f)
                quadTo(18f, 22f, 16f, 22f); horizontalLineTo(8f)
                quadTo(6f, 22f, 6f, 20f); verticalLineTo(4f)
                quadTo(6f, 2f, 8f, 2f); close()
                moveTo(11f, 18f); horizontalLineTo(13f)
            }
        }
    }

    val ViewCards: ImageVector by lazy {
        icon("ViewCards") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 5f); horizontalLineTo(20f)
                quadTo(21f, 5f, 21f, 6f); verticalLineTo(10f)
                quadTo(21f, 11f, 20f, 11f); horizontalLineTo(4f)
                quadTo(3f, 11f, 3f, 10f); verticalLineTo(6f)
                quadTo(3f, 5f, 4f, 5f); close()
                moveTo(4f, 14f); horizontalLineTo(20f)
                quadTo(21f, 14f, 21f, 15f); verticalLineTo(19f)
                quadTo(21f, 20f, 20f, 20f); horizontalLineTo(4f)
                quadTo(3f, 20f, 3f, 19f); verticalLineTo(15f)
                quadTo(3f, 14f, 4f, 14f); close()
            }
        }
    }

    val Timeline: ImageVector by lazy {
        icon("Timeline") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 4f); verticalLineTo(20f)
                moveTo(10f, 7f); horizontalLineTo(20f)
                moveTo(10f, 12f); horizontalLineTo(17f)
                moveTo(10f, 17f); horizontalLineTo(20f)
                moveTo(6f, 7f); arcTo(1.5f, 1.5f, 0f, true, true, 6.01f, 7f)
                moveTo(6f, 12f); arcTo(1.5f, 1.5f, 0f, true, true, 6.01f, 12f)
                moveTo(6f, 17f); arcTo(1.5f, 1.5f, 0f, true, true, 6.01f, 17f)
            }
        }
    }

    val PieChart: ImageVector by lazy {
        icon("PieChart") {
            path(stroke = stroke, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21.21f, 15.89f)
                arcTo(10f, 10f, 0f, true, true, 8f, 2.83f)
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, false, false, 12f, 2f)
                verticalLineTo(12f)
                close()
            }
        }
    }
}
