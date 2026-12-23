package com.ace.undercover

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedTextFieldDefaults

@Composable
fun NoirButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = true,
    accent: Color = Gold,
    fontSize: TextUnit = 14.sp
) {
    if (primary) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = Ink,
                disabledContainerColor = CardEdge,
                disabledContentColor = Muted
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                fontSize = fontSize,
                letterSpacing = 1.2.sp,
                maxLines = 1
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.height(54.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, accent),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = accent,
                disabledContentColor = Muted
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NoirCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Card,
        border = BorderStroke(1.dp, CardEdge)
    ) {
        content()
    }
}

@Composable
fun SectionLabel(text: String, color: Color = Gold) {
    Text(
        text,
        color = color,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.6.sp
    )
}

@Composable
fun ColorDot(color: Color, size: Int = 10) {
    Box(
        Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun NoirChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .clip(shape)
            .background(if (selected) Gold else Card)
            .border(1.dp, if (selected) Gold else CardEdge, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            color = if (selected) Ink else Cream,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun SmallRoundButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(CardEdge)
            .border(1.dp, Gold, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Gold, fontWeight = FontWeight.Black, fontSize = 20.sp)
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Cream, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ink,
                checkedTrackColor = Gold,
                uncheckedThumbColor = Muted,
                uncheckedTrackColor = CardEdge
            )
        )
    }
}

@Composable
fun PlayTopBar(game: UndercoverGame, subtitle: String = "") {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "UNDERCOVER",
                color = Gold,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                letterSpacing = 1.5.sp
            )
            Text(
                if (subtitle.isNotEmpty()) subtitle else "MATCH ROUND ${game.matchRound} · TURN ${game.turnNo}",
                color = Muted,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }
        val shape = RoundedCornerShape(50)
        Box(
            Modifier
                .clip(shape)
                .border(1.dp, CardEdge, shape)
                .clickable { game.requestQuit() }
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text("QUIT", color = Cream, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

fun formatTime(seconds: Int): String {
    val s = maxOf(0, seconds)
    return "%d:%02d".format(s / 60, s % 60)
}

fun shareText(context: Context, text: String) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Undercover"))
    } catch (_: Exception) {
    }
}

fun shareResultImage(
    ctx: Context,
    winner: String,
    rowLines: List<String>,
    footer: String,
    fallbackText: String
) {
    try {
        val w = 1080
        val h = 1440
        val bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
        val cv = android.graphics.Canvas(bmp)
        cv.drawColor(android.graphics.Color.parseColor("#100A1A"))
        val gold = android.graphics.Color.parseColor("#F0C060")
        val cream = android.graphics.Color.parseColor("#F5EBDD")
        val muted = android.graphics.Color.parseColor("#B6A6C9")
        val crimson = android.graphics.Color.parseColor("#C22B45")
        val border = android.graphics.Paint().apply {
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 6f
            color = gold
            isAntiAlias = true
        }
        cv.drawRoundRect(24f, 24f, (w - 24).toFloat(), (h - 24).toFloat(), 48f, 48f, border)
        val center = android.graphics.Paint.Align.CENTER
        val serif = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
        val pTitle = android.graphics.Paint().apply {
            color = gold
            textSize = 96f
            isAntiAlias = true
            typeface = serif
            textAlign = center
        }
        cv.drawText("UNDERCOVER", w / 2f, 190f, pTitle)
        val pSub = android.graphics.Paint().apply {
            color = crimson
            textSize = 42f
            isAntiAlias = true
            typeface = serif
            textAlign = center
        }
        cv.drawText("MATCH OVER", w / 2f, 268f, pSub)
        val pWin = android.graphics.Paint().apply {
            color = gold
            textSize = 54f
            isAntiAlias = true
            typeface = serif
            textAlign = center
        }
        cv.drawText(winner, w / 2f, 384f, pWin)
        val pRow = android.graphics.Paint().apply {
            color = cream
            textSize = 50f
            isAntiAlias = true
            typeface = serif
            textAlign = android.graphics.Paint.Align.LEFT
        }
        var y = 510f
        rowLines.take(8).forEach { line ->
            cv.drawText(line, 110f, y, pRow)
            y += 112f
        }
        val pFoot = android.graphics.Paint().apply {
            color = muted
            textSize = 36f
            isAntiAlias = true
            textAlign = center
        }
        cv.drawText(footer, w / 2f, (h - 110).toFloat(), pFoot)
        val pSmall = android.graphics.Paint().apply {
            color = muted
            textSize = 30f
            isAntiAlias = true
            textAlign = center
        }
        cv.drawText("PASS · DISCUSS · VOTE", w / 2f, (h - 60).toFloat(), pSmall)

        val dir = java.io.File(ctx.cacheDir, "shared")
        if (!dir.exists()) dir.mkdirs()
        val file = java.io.File(dir, "undercover-result.png")
        java.io.FileOutputStream(file).use { out ->
            bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = androidx.core.content.FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, fallbackText)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(intent, "Share result card"))
    } catch (_: Exception) {
        shareText(ctx, fallbackText)
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold,
    unfocusedBorderColor = CardEdge,
    focusedTextColor = Cream,
    unfocusedTextColor = Cream,
    cursorColor = Gold,
    focusedPlaceholderColor = Muted,
    unfocusedPlaceholderColor = Muted
)
