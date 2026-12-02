package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom SVG Vector Icon library for POH Order Admin.
 * All icons are pure ImageVector paths (24x24 Lucide-inspired geometry).
 * Zero emoji, zero bitmap icons.
 */
object PohIcons {

    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.9f,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.9f,
        builder: PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = builder
        )
    }

    private fun ImageVector.Builder.fillPath(
        builder: PathBuilder.() -> Unit
    ) {
        path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.NonZero,
            pathBuilder = builder
        )
    }

    // 1. Home
    val Home: ImageVector by lazy {
        strokeIcon("Home") {
            strokePath {
                moveTo(3f, 10.5f)
                lineTo(12f, 3f)
                lineTo(21f, 10.5f)
                moveTo(5f, 9f)
                verticalLineTo(19.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 6.5f, 21f)
                horizontalLineTo(17.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 19f, 19.5f)
                verticalLineTo(9f)
                moveTo(9.5f, 21f)
                verticalLineTo(14.5f)
                horizontalLineTo(14.5f)
                verticalLineTo(21f)
            }
        }
    }

    // 2. Receipt
    val Receipt: ImageVector by lazy {
        strokeIcon("Receipt") {
            strokePath {
                moveTo(5f, 3f)
                verticalLineTo(21f)
                lineTo(7.5f, 19.5f)
                lineTo(10f, 21f)
                lineTo(12f, 19.5f)
                lineTo(14f, 21f)
                lineTo(16.5f, 19.5f)
                lineTo(19f, 21f)
                verticalLineTo(3f)
                close()
                moveTo(8.5f, 8f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 12f)
                horizontalLineTo(15.5f)
                moveTo(8.5f, 16f)
                horizontalLineTo(12.5f)
            }
        }
    }

    // 3. Card
    val Card: ImageVector by lazy {
        strokeIcon("Card") {
            strokePath {
                moveTo(4f, 5f)
                horizontalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 22f, 7f)
                verticalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 20f, 19f)
                horizontalLineTo(4f)
                arcTo(2f, 2f, 0f, false, true, 2f, 17f)
                verticalLineTo(7f)
                arcTo(2f, 2f, 0f, false, true, 4f, 5f)
                close()
                moveTo(2f, 10f)
                horizontalLineTo(22f)
                moveTo(6f, 15f)
                horizontalLineTo(10f)
            }
        }
    }

    // 4. Box
    val Box: ImageVector by lazy {
        strokeIcon("Box") {
            strokePath {
                moveTo(12f, 2.5f)
                lineTo(20.5f, 7.2f)
                verticalLineTo(16.8f)
                lineTo(12f, 21.5f)
                lineTo(3.5f, 16.8f)
                verticalLineTo(7.2f)
                close()
                moveTo(3.5f, 7.2f)
                lineTo(12f, 12f)
                lineTo(20.5f, 7.2f)
                moveTo(12f, 12f)
                verticalLineTo(21.5f)
            }
        }
    }

    // 5. Chat
    val Chat: ImageVector by lazy {
        strokeIcon("Chat") {
            strokePath {
                moveTo(21f, 11.5f)
                arcTo(8.5f, 8.5f, 0f, false, true, 8.5f, 19.1f)
                lineTo(3f, 21f)
                lineTo(4.9f, 15.8f)
                arcTo(8.5f, 8.5f, 0f, true, true, 21f, 11.5f)
                close()
                moveTo(8.5f, 11.5f)
                horizontalLineTo(8.51f)
                moveTo(12f, 11.5f)
                horizontalLineTo(12.01f)
                moveTo(15.5f, 11.5f)
                horizontalLineTo(15.51f)
            }
        }
    }

    // 6. Money
    val Money: ImageVector by lazy {
        strokeIcon("Money") {
            strokePath {
                moveTo(3f, 6f)
                horizontalLineTo(21f)
                arcTo(1.5f, 1.5f, 0f, false, true, 22.5f, 7.5f)
                verticalLineTo(16.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 21f, 18f)
                horizontalLineTo(3f)
                arcTo(1.5f, 1.5f, 0f, false, true, 1.5f, 16.5f)
                verticalLineTo(7.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 3f, 6f)
                close()
                moveTo(12f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 9.5f)
                moveTo(5.5f, 12f)
                horizontalLineTo(5.51f)
                moveTo(18.5f, 12f)
                horizontalLineTo(18.51f)
            }
        }
    }

    // 7. Clock
    val Clock: ImageVector by lazy {
        strokeIcon("Clock") {
            strokePath {
                moveTo(12f, 2.5f)
                arcTo(9.5f, 9.5f, 0f, true, false, 12f, 21.5f)
                arcTo(9.5f, 9.5f, 0f, true, false, 12f, 2.5f)
                moveTo(12f, 7f)
                verticalLineTo(12f)
                lineTo(15.5f, 14f)
            }
        }
    }

    // 8. Store
    val Store: ImageVector by lazy {
        strokeIcon("Store") {
            strokePath {
                moveTo(3f, 9.5f)
                lineTo(4.5f, 4f)
                horizontalLineTo(19.5f)
                lineTo(21f, 9.5f)
                moveTo(3f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, false, false, 7.5f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, false, false, 12f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, false, false, 16.5f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, false, false, 21f, 9.5f)
                moveTo(4.5f, 11.5f)
                verticalLineTo(20f)
                horizontalLineTo(19.5f)
                verticalLineTo(11.5f)
                moveTo(9.5f, 20f)
                verticalLineTo(15f)
                horizontalLineTo(14.5f)
                verticalLineTo(20f)
            }
        }
    }

    // 9. User
    val User: ImageVector by lazy {
        strokeIcon("User") {
            strokePath {
                moveTo(12f, 4f)
                arcTo(4f, 4f, 0f, true, false, 12f, 12f)
                arcTo(4f, 4f, 0f, true, false, 12f, 4f)
                moveTo(4.5f, 20.5f)
                curveTo(4.5f, 16.8f, 7.8f, 14.5f, 12f, 14.5f)
                curveTo(16.2f, 14.5f, 19.5f, 16.8f, 19.5f, 20.5f)
            }
        }
    }

    // 10. Search
    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            strokePath {
                moveTo(11f, 3.5f)
                arcTo(7.5f, 7.5f, 0f, true, false, 11f, 18.5f)
                arcTo(7.5f, 7.5f, 0f, true, false, 11f, 3.5f)
                moveTo(20.5f, 20.5f)
                lineTo(16.5f, 16.5f)
            }
        }
    }

    // 11. Bag (Takeaway)
    val Bag: ImageVector by lazy {
        strokeIcon("Bag") {
            strokePath {
                moveTo(5f, 8f)
                horizontalLineTo(19f)
                lineTo(20f, 20f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18.5f, 21.5f)
                horizontalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4f, 20f)
                close()
                moveTo(8.5f, 8f)
                verticalLineTo(6.5f)
                arcTo(3.5f, 3.5f, 0f, false, true, 15.5f, 6.5f)
                verticalLineTo(8f)
            }
        }
    }

    // 12. Delivery (Truck / Scooter box)
    val Delivery: ImageVector by lazy {
        strokeIcon("Delivery") {
            strokePath {
                moveTo(2f, 6f)
                horizontalLineTo(14f)
                verticalLineTo(16.5f)
                horizontalLineTo(2f)
                close()
                moveTo(14f, 9f)
                horizontalLineTo(18.5f)
                lineTo(22f, 12.5f)
                verticalLineTo(16.5f)
                horizontalLineTo(14f)
                moveTo(6.5f, 16.5f)
                arcTo(2f, 2f, 0f, true, false, 6.5f, 20.5f)
                arcTo(2f, 2f, 0f, true, false, 6.5f, 16.5f)
                moveTo(17.5f, 16.5f)
                arcTo(2f, 2f, 0f, true, false, 17.5f, 20.5f)
                arcTo(2f, 2f, 0f, true, false, 17.5f, 16.5f)
            }
        }
    }

    // 13. DineIn (Fork & Knife)
    val DineIn: ImageVector by lazy {
        strokeIcon("DineIn") {
            strokePath {
                moveTo(5f, 3f)
                verticalLineTo(9f)
                arcTo(2.5f, 2.5f, 0f, false, false, 10f, 9f)
                verticalLineTo(3f)
                moveTo(7.5f, 3f)
                verticalLineTo(21f)
                moveTo(16.5f, 3f)
                verticalLineTo(21f)
                moveTo(16.5f, 3f)
                curveTo(19.5f, 3f, 20f, 7f, 20f, 11.5f)
                horizontalLineTo(16.5f)
            }
        }
    }

    // 14. Check
    val Check: ImageVector by lazy {
        strokeIcon("Check", strokeWidth = 2.2f) {
            strokePath(strokeWidth = 2.2f) {
                moveTo(4.5f, 12.5f)
                lineTo(9.5f, 17.5f)
                lineTo(19.5f, 6.5f)
            }
        }
    }

    // 15. X
    val X: ImageVector by lazy {
        strokeIcon("X", strokeWidth = 2.1f) {
            strokePath(strokeWidth = 2.1f) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    // 16. Bot (AI Assistant)
    val Bot: ImageVector by lazy {
        strokeIcon("Bot") {
            strokePath {
                moveTo(12f, 3f)
                verticalLineTo(7f)
                moveTo(9.5f, 3f)
                horizontalLineTo(14.5f)
                moveTo(5f, 7f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 9f)
                verticalLineTo(18f)
                arcTo(2f, 2f, 0f, false, true, 19f, 20f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 18f)
                verticalLineTo(9f)
                arcTo(2f, 2f, 0f, false, true, 5f, 7f)
                close()
                moveTo(9f, 12.5f)
                horizontalLineTo(9.05f)
                moveTo(15f, 12.5f)
                horizontalLineTo(15.05f)
                moveTo(9f, 16.5f)
                horizontalLineTo(15f)
            }
        }
    }

    // 17. Edit
    val Edit: ImageVector by lazy {
        strokeIcon("Edit") {
            strokePath {
                moveTo(14.5f, 4.5f)
                lineTo(19.5f, 9.5f)
                lineTo(9f, 20f)
                horizontalLineTo(4f)
                verticalLineTo(15f)
                close()
                moveTo(12.5f, 6.5f)
                lineTo(17.5f, 11.5f)
            }
        }
    }

    // 18. Trash
    val Trash: ImageVector by lazy {
        strokeIcon("Trash") {
            strokePath {
                moveTo(3.5f, 6f)
                horizontalLineTo(20.5f)
                moveTo(8.5f, 6f)
                verticalLineTo(4f)
                arcTo(1f, 1f, 0f, false, true, 9.5f, 3f)
                horizontalLineTo(14.5f)
                arcTo(1f, 1f, 0f, false, true, 15.5f, 4f)
                verticalLineTo(6f)
                moveTo(6f, 6f)
                lineTo(7f, 19.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 8.5f, 21f)
                horizontalLineTo(15.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 17f, 19.5f)
                lineTo(18f, 6f)
                moveTo(10f, 10.5f)
                verticalLineTo(16.5f)
                moveTo(14f, 10.5f)
                verticalLineTo(16.5f)
            }
        }
    }

    // 19. Alert
    val Alert: ImageVector by lazy {
        strokeIcon("Alert") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(21.5f, 19.5f)
                arcTo(1f, 1f, 0f, false, true, 20.6f, 21f)
                horizontalLineTo(3.4f)
                arcTo(1f, 1f, 0f, false, true, 2.5f, 19.5f)
                close()
                moveTo(12f, 9.5f)
                verticalLineTo(14f)
                moveTo(12f, 17.5f)
                horizontalLineTo(12.01f)
            }
        }
    }

    // 20. Chart
    val Chart: ImageVector by lazy {
        strokeIcon("Chart") {
            strokePath {
                moveTo(3f, 20f)
                horizontalLineTo(21f)
                moveTo(6f, 16f)
                verticalLineTo(11f)
                moveTo(10.5f, 16f)
                verticalLineTo(7f)
                moveTo(15f, 16f)
                verticalLineTo(10f)
                moveTo(19.5f, 16f)
                verticalLineTo(5f)
            }
        }
    }

    // 21. Bell
    val Bell: ImageVector by lazy {
        strokeIcon("Bell") {
            strokePath {
                moveTo(6f, 10f)
                arcTo(6f, 6f, 0f, false, true, 18f, 10f)
                curveTo(18f, 15f, 20f, 17f, 20f, 17f)
                horizontalLineTo(4f)
                curveTo(4f, 17f, 6f, 15f, 6f, 10f)
                close()
                moveTo(10f, 20f)
                arcTo(2.2f, 2.2f, 0f, false, false, 14f, 20f)
            }
        }
    }

    // 22. Logout
    val Logout: ImageVector by lazy {
        strokeIcon("Logout") {
            strokePath {
                moveTo(10f, 4f)
                horizontalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 4f, 5.5f)
                verticalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 5.5f, 20f)
                horizontalLineTo(10f)
                moveTo(15.5f, 8f)
                lineTo(20f, 12f)
                lineTo(15.5f, 16f)
                moveTo(20f, 12f)
                horizontalLineTo(9.5f)
            }
        }
    }

    // Additional Utility SVG Vector Icons (pure ImageVector, zero emoji)
    val Plus: ImageVector by lazy {
        strokeIcon("Plus", strokeWidth = 2.2f) {
            strokePath(strokeWidth = 2.2f) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val MapPin: ImageVector by lazy {
        strokeIcon("MapPin") {
            strokePath {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 19f, 15.2f, 19f, 10f)
                arcTo(7f, 7f, 0f, true, false, 5f, 10f)
                curveTo(5f, 15.2f, 12f, 21f, 12f, 21f)
                close()
                moveTo(12f, 7.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 12.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 7.5f)
            }
        }
    }

    val Navigation: ImageVector by lazy {
        strokeIcon("Navigation") {
            strokePath {
                moveTo(3f, 11.5f)
                lineTo(20.5f, 3.5f)
                lineTo(12.5f, 21f)
                lineTo(10.5f, 13.5f)
                close()
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight") {
            strokePath {
                moveTo(9f, 6f)
                lineTo(15f, 12f)
                lineTo(9f, 18f)
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokeIcon("ArrowBack") {
            strokePath {
                moveTo(19f, 12f)
                horizontalLineTo(5f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }
    }

    val Upload: ImageVector by lazy {
        strokeIcon("Upload") {
            strokePath {
                moveTo(12f, 16f)
                verticalLineTo(4f)
                moveTo(7.5f, 8.5f)
                lineTo(12f, 4f)
                lineTo(16.5f, 8.5f)
                moveTo(4f, 16.5f)
                verticalLineTo(19f)
                arcTo(1.5f, 1.5f, 0f, false, false, 5.5f, 20.5f)
                horizontalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 20f, 19f)
                verticalLineTo(16.5f)
            }
        }
    }

    val ZoomIn: ImageVector by lazy {
        strokeIcon("ZoomIn") {
            strokePath {
                moveTo(11f, 3.5f)
                arcTo(7.5f, 7.5f, 0f, true, false, 11f, 18.5f)
                arcTo(7.5f, 7.5f, 0f, true, false, 11f, 3.5f)
                moveTo(20.5f, 20.5f)
                lineTo(16.5f, 16.5f)
                moveTo(11f, 8f)
                verticalLineTo(14f)
                moveTo(8f, 11f)
                horizontalLineTo(14f)
            }
        }
    }

    val ZoomOut: ImageVector by lazy {
        strokeIcon("ZoomOut") {
            strokePath {
                moveTo(11f, 3.5f)
                arcTo(7.5f, 7.5f, 0f, true, false, 11f, 18.5f)
                arcTo(7.5f, 7.5f, 0f, true, false, 11f, 3.5f)
                moveTo(20.5f, 20.5f)
                lineTo(16.5f, 16.5f)
                moveTo(8f, 11f)
                horizontalLineTo(14f)
            }
        }
    }

    val Printer: ImageVector by lazy {
        strokeIcon("Printer") {
            strokePath {
                moveTo(7f, 8f)
                verticalLineTo(3.5f)
                horizontalLineTo(17f)
                verticalLineTo(8f)
                moveTo(5f, 16f)
                horizontalLineTo(4f)
                arcTo(1.5f, 1.5f, 0f, false, true, 2.5f, 14.5f)
                verticalLineTo(10f)
                arcTo(2f, 2f, 0f, false, true, 4.5f, 8f)
                horizontalLineTo(19.5f)
                arcTo(2f, 2f, 0f, false, true, 21.5f, 10f)
                verticalLineTo(14.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20f, 16f)
                horizontalLineTo(19f)
                moveTo(7f, 13.5f)
                horizontalLineTo(17f)
                verticalLineTo(20.5f)
                horizontalLineTo(7f)
                close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            strokePath {
                moveTo(12f, 8.5f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 15.5f)
                arcTo(3.5f, 3.5f, 0f, true, false, 12f, 8.5f)
                moveTo(12f, 3f)
                verticalLineTo(5.2f)
                moveTo(12f, 18.8f)
                verticalLineTo(21f)
                moveTo(3f, 12f)
                horizontalLineTo(5.2f)
                moveTo(18.8f, 12f)
                horizontalLineTo(21f)
                moveTo(5.6f, 5.6f)
                lineTo(7.2f, 7.2f)
                moveTo(16.8f, 16.8f)
                lineTo(18.4f, 18.4f)
                moveTo(18.4f, 5.6f)
                lineTo(16.8f, 7.2f)
                moveTo(7.2f, 16.8f)
                lineTo(5.6f, 18.4f)
            }
        }
    }

    val QrCode: ImageVector by lazy {
        strokeIcon("QrCode") {
            strokePath {
                moveTo(4f, 4f)
                horizontalLineTo(10f)
                verticalLineTo(10f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                close()
                moveTo(4f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(20f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 14f)
                horizontalLineTo(17f)
                verticalLineTo(17f)
                moveTo(17f, 20f)
                horizontalLineTo(20f)
                verticalLineTo(16f)
                moveTo(14f, 20f)
                horizontalLineTo(14.5f)
            }
        }
    }

    val Send: ImageVector by lazy {
        strokeIcon("Send") {
            strokePath {
                moveTo(21f, 3.5f)
                lineTo(14.5f, 20.5f)
                lineTo(11f, 13f)
                lineTo(3.5f, 9.5f)
                close()
                moveTo(21f, 3.5f)
                lineTo(11f, 13f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        strokeIcon("Sparkles") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(13.8f, 8.7f)
                lineTo(19.5f, 10.5f)
                lineTo(13.8f, 12.3f)
                lineTo(12f, 18f)
                lineTo(10.2f, 12.3f)
                lineTo(4.5f, 10.5f)
                lineTo(10.2f, 8.7f)
                close()
                moveTo(19f, 16f)
                verticalLineTo(20f)
                moveTo(17f, 18f)
                horizontalLineTo(21f)
            }
        }
    }

    val Grid: ImageVector by lazy {
        strokeIcon("Grid") {
            strokePath {
                moveTo(4f, 4f)
                horizontalLineTo(10f)
                verticalLineTo(10f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                close()
                moveTo(4f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(20f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 14f)
                horizontalLineTo(20f)
                verticalLineTo(20f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val Phone: ImageVector by lazy {
        strokeIcon("Phone") {
            strokePath {
                moveTo(5.5f, 4f)
                horizontalLineTo(9f)
                lineTo(10.5f, 8.5f)
                lineTo(8f, 10f)
                curveTo(9.2f, 12.5f, 11.5f, 14.8f, 14f, 16f)
                lineTo(15.5f, 13.5f)
                lineTo(20f, 15f)
                verticalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18.5f, 20f)
                curveTo(10.5f, 20f, 4f, 13.5f, 4f, 5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 5.5f, 4f)
                close()
            }
        }
    }

    val Building: ImageVector by lazy {
        strokeIcon("Building") {
            strokePath {
                moveTo(4f, 20.5f)
                horizontalLineTo(20f)
                moveTo(6f, 20.5f)
                verticalLineTo(5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 7.5f, 3.5f)
                horizontalLineTo(16.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18f, 5f)
                verticalLineTo(20.5f)
                moveTo(9.5f, 8f)
                horizontalLineTo(11f)
                moveTo(13f, 8f)
                horizontalLineTo(14.5f)
                moveTo(9.5f, 12f)
                horizontalLineTo(11f)
                moveTo(13f, 12f)
                horizontalLineTo(14.5f)
                moveTo(10.5f, 20.5f)
                verticalLineTo(16f)
                horizontalLineTo(13.5f)
                verticalLineTo(20.5f)
            }
        }
    }

    val Calendar: ImageVector by lazy {
        strokeIcon("Calendar") {
            strokePath {
                moveTo(4f, 6f)
                horizontalLineTo(20f)
                arcTo(1.5f, 1.5f, 0f, false, true, 21.5f, 7.5f)
                verticalLineTo(19f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20f, 20.5f)
                horizontalLineTo(4f)
                arcTo(1.5f, 1.5f, 0f, false, true, 2.5f, 19f)
                verticalLineTo(7.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4f, 6f)
                close()
                moveTo(2.5f, 10.5f)
                horizontalLineTo(21.5f)
                moveTo(8f, 3.5f)
                verticalLineTo(7f)
                moveTo(16f, 3.5f)
                verticalLineTo(7f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        strokeIcon("Layers") {
            strokePath {
                moveTo(12f, 3f)
                lineTo(21f, 8f)
                lineTo(12f, 13f)
                lineTo(3f, 8f)
                close()
                moveTo(3f, 12.5f)
                lineTo(12f, 17.5f)
                lineTo(21f, 12.5f)
                moveTo(3f, 16.5f)
                lineTo(12f, 21.5f)
                lineTo(21f, 16.5f)
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        strokeIcon("CheckCircle") {
            strokePath {
                moveTo(12f, 2.5f)
                arcTo(9.5f, 9.5f, 0f, true, false, 12f, 21.5f)
                arcTo(9.5f, 9.5f, 0f, true, false, 12f, 2.5f)
                moveTo(8.5f, 12.2f)
                lineTo(10.8f, 14.5f)
                lineTo(15.8f, 9.5f)
            }
        }
    }

    val Sliders: ImageVector by lazy {
        strokeIcon("Sliders") {
            strokePath {
                moveTo(4f, 7f)
                horizontalLineTo(14f)
                moveTo(18f, 7f)
                horizontalLineTo(20f)
                moveTo(16f, 5f)
                arcTo(2f, 2f, 0f, true, false, 16f, 9f)
                arcTo(2f, 2f, 0f, true, false, 16f, 5f)
                moveTo(4f, 17f)
                horizontalLineTo(7f)
                moveTo(11f, 17f)
                horizontalLineTo(20f)
                moveTo(9f, 15f)
                arcTo(2f, 2f, 0f, true, false, 9f, 19f)
                arcTo(2f, 2f, 0f, true, false, 9f, 15f)
            }
        }
    }

    val ShieldCheck: ImageVector by lazy {
        strokeIcon("ShieldCheck") {
            strokePath {
                moveTo(12f, 2.5f)
                lineTo(19.5f, 5.5f)
                verticalLineTo(11.5f)
                curveTo(19.5f, 16.2f, 16.2f, 19.6f, 12f, 21.5f)
                curveTo(7.8f, 19.6f, 4.5f, 16.2f, 4.5f, 11.5f)
                verticalLineTo(5.5f)
                close()
                moveTo(8.8f, 12f)
                lineTo(11f, 14.2f)
                lineTo(15.5f, 9.5f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            strokePath {
                moveTo(20f, 11f)
                arcTo(8f, 8f, 0f, false, false, 5.6f, 6.2f)
                moveTo(4f, 4f)
                verticalLineTo(8.5f)
                horizontalLineTo(8.5f)
                moveTo(4f, 13f)
                arcTo(8f, 8f, 0f, false, false, 18.4f, 17.8f)
                moveTo(20f, 20f)
                verticalLineTo(15.5f)
                horizontalLineTo(15.5f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        strokeIcon("Lock") {
            strokePath {
                moveTo(5f, 11f)
                horizontalLineTo(19f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20.5f, 12.5f)
                verticalLineTo(19.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 19f, 21f)
                horizontalLineTo(5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 3.5f, 19.5f)
                verticalLineTo(12.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 5f, 11f)
                close()
                moveTo(7.5f, 11f)
                verticalLineTo(7.5f)
                arcTo(4.5f, 4.5f, 0f, false, true, 16.5f, 7.5f)
                verticalLineTo(11f)
            }
        }
    }

    val Mail: ImageVector by lazy {
        strokeIcon("Mail") {
            strokePath {
                moveTo(4f, 5.5f)
                horizontalLineTo(20f)
                arcTo(1.5f, 1.5f, 0f, false, true, 21.5f, 7f)
                verticalLineTo(17f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20f, 18.5f)
                horizontalLineTo(4f)
                arcTo(1.5f, 1.5f, 0f, false, true, 2.5f, 17f)
                verticalLineTo(7f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4f, 5.5f)
                close()
                moveTo(3f, 7.5f)
                lineTo(12f, 13.5f)
                lineTo(21f, 7.5f)
            }
        }
    }

    val Eye: ImageVector by lazy {
        strokeIcon("Eye") {
            strokePath {
                moveTo(2f, 12f)
                curveTo(4.5f, 7.5f, 8f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(19.5f, 16.5f, 16f, 18.5f, 12f, 18.5f)
                curveTo(8f, 18.5f, 4.5f, 16.5f, 2f, 12f)
                close()
                moveTo(12f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 12f, 9.5f)
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        strokeIcon("EyeOff") {
            strokePath {
                moveTo(3f, 3f)
                lineTo(21f, 21f)
                moveTo(9.9f, 5.8f)
                curveTo(10.6f, 5.6f, 11.3f, 5.5f, 12f, 5.5f)
                curveTo(16f, 5.5f, 19.5f, 7.5f, 22f, 12f)
                curveTo(21.1f, 13.6f, 20f, 15f, 18.6f, 16f)
                moveTo(6.2f, 8.2f)
                curveTo(4.5f, 9.2f, 3.1f, 10.5f, 2f, 12f)
                curveTo(4.5f, 16.5f, 8f, 18.5f, 12f, 18.5f)
                curveTo(13.5f, 18.5f, 14.9f, 18.2f, 16.2f, 17.6f)
            }
        }
    }

    val Sun: ImageVector by lazy {
        strokeIcon("Sun") {
            strokePath {
                moveTo(12f, 8f)
                arcTo(4f, 4f, 0f, true, false, 12f, 16f)
                arcTo(4f, 4f, 0f, true, false, 12f, 8f)
                moveTo(12f, 2.5f)
                verticalLineTo(4.5f)
                moveTo(12f, 19.5f)
                verticalLineTo(21.5f)
                moveTo(4.93f, 4.93f)
                lineTo(6.34f, 6.34f)
                moveTo(17.66f, 17.66f)
                lineTo(19.07f, 19.07f)
                moveTo(2.5f, 12f)
                horizontalLineTo(4.5f)
                moveTo(19.5f, 12f)
                horizontalLineTo(21.5f)
                moveTo(4.93f, 19.07f)
                lineTo(6.34f, 17.66f)
                moveTo(17.66f, 6.34f)
                lineTo(19.07f, 4.93f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        strokeIcon("Moon") {
            strokePath {
                moveTo(20.5f, 14.2f)
                arcTo(8.5f, 8.5f, 0f, true, true, 9.8f, 3.5f)
                arcTo(6.8f, 6.8f, 0f, false, false, 20.5f, 14.2f)
                close()
            }
        }
    }

    val Copy: ImageVector by lazy {
        strokeIcon("Copy") {
            strokePath {
                moveTo(9f, 9f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 11f)
                verticalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                horizontalLineTo(11f)
                arcTo(2f, 2f, 0f, false, true, 9f, 19f)
                close()
                moveTo(5f, 15f)
                horizontalLineTo(4f)
                arcTo(1.5f, 1.5f, 0f, false, true, 2.5f, 13.5f)
                verticalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 4.5f, 3f)
                horizontalLineTo(13f)
                arcTo(1.5f, 1.5f, 0f, false, true, 14.5f, 4.5f)
                verticalLineTo(5.5f)
            }
        }
    }

    val Share: ImageVector by lazy {
        strokeIcon("Share") {
            strokePath {
                moveTo(18f, 3.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 18f, 8.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 18f, 3.5f)
                moveTo(6f, 9.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 6f, 14.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 6f, 9.5f)
                moveTo(18f, 15.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 18f, 20.5f)
                arcTo(2.5f, 2.5f, 0f, true, false, 18f, 15.5f)
                moveTo(8.2f, 13.2f)
                lineTo(15.8f, 17f)
                moveTo(15.8f, 7f)
                lineTo(8.2f, 10.8f)
            }
        }
    }

    val Download: ImageVector by lazy {
        strokeIcon("Download") {
            strokePath {
                moveTo(12f, 3.5f)
                verticalLineTo(15f)
                moveTo(7.5f, 10.5f)
                lineTo(12f, 15f)
                lineTo(16.5f, 10.5f)
                moveTo(4f, 16.5f)
                verticalLineTo(19f)
                arcTo(1.5f, 1.5f, 0f, false, false, 5.5f, 20.5f)
                horizontalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, false, 20f, 19f)
                verticalLineTo(16.5f)
            }
        }
    }
}
