package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.game.WeaponType

/**
 * Crisp 16x8 retro pixel-art icons for all 6 weapons, drawn directly on Canvas
 * with zero bitmap allocations (1GB RAM friendly).
 */
@Composable
fun WeaponPixelArt(
    weapon: WeaponType,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cols = 16f
        val rows = 8f
        val px = minOf(size.width / cols, size.height / rows)
        val ox = (size.width - px * cols) * 0.5f
        val oy = (size.height - px * rows) * 0.5f

        fun cell(x: Int, y: Int, w: Int = 1, h: Int = 1, color: Color) {
            drawRect(
                color = color,
                topLeft = Offset(ox + x * px, oy + y * px),
                size = Size(w * px + 0.4f, h * px + 0.4f),
            )
        }

        val dark = Color(0xFF1F1633)
        val metal = Color(0xFF8C92AC)
        val light = Color(0xFFFFF5EA)
        val wood = Color(0xFFB8744B)
        val accent = weapon.color

        when (weapon) {
            WeaponType.PIXEL_PISTOL -> {
                // Retro mint-accented pistol
                cell(4, 2, 8, 2, metal)
                cell(4, 2, 8, 1, light.copy(alpha = 0.7f))
                cell(11, 2, 2, 1, accent)
                cell(4, 4, 3, 1, dark)
                cell(5, 4, 2, 3, wood)
                cell(7, 4, 1, 1, metal)
                cell(3, 2, 1, 1, dark)
            }

            WeaponType.SYNTH_SMG -> {
                // Compact 80s SMG with pink stripe & clip
                cell(2, 2, 10, 3, dark)
                cell(3, 2, 8, 2, metal)
                cell(3, 2, 8, 1, accent)
                cell(11, 3, 3, 1, metal)
                cell(13, 3, 1, 1, light)
                cell(4, 5, 2, 2, wood)
                cell(7, 5, 2, 3, accent.copy(alpha = 0.85f))
                cell(1, 2, 2, 2, dark)
            }

            WeaponType.TROPIC_SHOTGUN -> {
                // Long beach-patrol shotgun with wood stock & pump
                cell(1, 3, 3, 3, wood)
                cell(3, 3, 3, 2, wood)
                cell(6, 2, 8, 2, metal)
                cell(6, 2, 8, 1, light.copy(alpha = 0.65f))
                cell(8, 4, 4, 1, accent)
                cell(13, 2, 2, 1, accent)
                cell(5, 4, 1, 2, dark)
            }

            WeaponType.SONIC_LAUNCHER -> {
                // Chunky lavender sonic wave launcher
                cell(2, 2, 11, 4, Color(0xFF4B3570))
                cell(3, 2, 9, 1, accent)
                cell(3, 5, 9, 1, accent.copy(alpha = 0.7f))
                cell(12, 1, 2, 6, accent)
                cell(14, 2, 1, 4, light)
                cell(1, 3, 2, 2, metal)
                cell(5, 6, 2, 2, dark)
            }

            WeaponType.NEON_KATANA -> {
                // Glowing diagonal pixel blade
                cell(2, 5, 2, 2, dark)
                cell(3, 4, 2, 2, Color(0xFF4B3570))
                cell(4, 3, 2, 2, Color(0xFFFFE09E)) // guard
                cell(6, 3, 2, 1, accent)
                cell(7, 2, 3, 1, accent)
                cell(9, 1, 3, 1, light)
                cell(11, 1, 3, 1, accent)
                cell(13, 0, 2, 1, light)
            }

            WeaponType.PLASMA_RIFLE -> {
                // Mint futuristic plasma rifle with glowing coils
                cell(1, 3, 4, 2, Color(0xFF392759))
                cell(4, 2, 10, 3, metal)
                cell(5, 2, 7, 1, dark)
                cell(6, 3, 2, 1, accent)
                cell(9, 3, 2, 1, accent)
                cell(12, 3, 3, 1, light)
                cell(5, 5, 2, 2, dark)
                cell(8, 5, 2, 2, accent.copy(alpha = 0.85f))
                cell(7, 1, 3, 1, accent)
            }
        }
    }
}
