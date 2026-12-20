package com.dedaa.friendlyfish.ui

// ============================================================================
//  شاشة "انتهت اللعبة" — نسخة متكيّفة تدخل في أي شاشة بدون سكرول
//
//  كيف تستخدمها:
//  1. انقل هذا الملف إلى مجلد الكود في مشروعك، وغيّر سطر package أعلاه
//     ليطابق المجلد الذي وضعته فيه.
//  2. استبدل نداء شاشة النهاية القديمة بـ:
//
//       GameOverScreen(
//           score       = finalScore,
//           worms       = wormsEaten,   wormPoints   = wormsScore,
//           insects     = insectsEaten, insectPoints = insectsScore,
//           fish        = fishEaten,    fishPoints   = fishScore,
//           level       = currentLevel,
//           bestLevel   = maxLevel,
//           isNewRecord = isNewHighScore,
//           onPlayAgain = { ... },
//           onMainMenu  = { ... },
//       )
//
//  3. ضعها فوق خلفية البحر الحالية (الخلفية هنا شفافة فلا تخفي شيئاً):
//
//       Box(Modifier.fillMaxSize()) {
//           SeaBackground()          // خلفيتك الحالية
//           GameOverScreen(...)
//       }
//
//  4. لعرض صورة السمكة بدل الإيموجي، مرّر الفتحة fishContent:
//
//       fishContent = { size ->
//           Image(painterResource(R.drawable.fish), null, Modifier.size(size))
//       }
//
//  ما الذي يمنع السكرول:
//  كل المقاسات (الصورة، الخطوط، الهوامش، ارتفاع الأزرار) تُضرب في معامل
//  يُحسب من ارتفاع الشاشة الفعلي المتاح. على شاشة قصيرة أو عند تكبير الخط
//  من إعدادات النظام ينكمش كل شيء معاً بنسبة واحدة — فيبقى ظاهراً كاملاً
//  ولا يحتاج تمريراً. كما أن الشاشة تحترم أشرطة النظام فلا يختفي زر تحتها.
// ============================================================================

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TitleOrange = Color(0xFFFF5722)
private val ScoreCyan = Color(0xFF29D4F5)
private val CardNavy = Color(0xFF13263F)
private val TileNavy = Color(0xFF17304F)
private val TileBorder = Color(0xFF2E6E86)
private val Gold = Color(0xFFF2C94C)
private val BadgeOlive = Color(0xFF4C5A3A)
private val SoftWhite = Color(0xFFE6EEF5)
private val MutedWhite = Color(0xFFA8BBCC)
private val ButtonOrange = Color(0xFFF4511E)

@Composable
fun GameOverScreen(
    score: Int,
    worms: Int,
    wormPoints: Int,
    insects: Int,
    insectPoints: Int,
    fish: Int,
    fishPoints: Int,
    level: Int,
    bestLevel: Int,
    isNewRecord: Boolean,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit,
    modifier: Modifier = Modifier,
    fishContent: (@Composable (Dp) -> Unit)? = null,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            // معامل التصغير: 1.0 على شاشة مريحة، وينزل تدريجياً حتى 0.60
            // على الشاشات القصيرة أو عند تكبير خط النظام.
            val designHeight = 780f
            val raw = maxHeight.value / designHeight
            val k = raw.coerceIn(0.60f, 1.05f)

            // مساحة إضافية مطلوبة عند ظهور شارة الرقم القياسي.
            val tight = maxHeight.value < (if (isNewRecord) 740f else 660f)
            val s = if (tight) (k * 0.92f).coerceAtLeast(0.55f) else k

            fun d(v: Float): Dp = (v * s).dp
            fun t(v: Float): TextUnit = (v * s).sp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = d(20f), vertical = d(10f)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                // ---------------------------------------------------- السمكة
                if (fishContent != null) {
                    fishContent(d(104f))
                } else {
                    Text(text = "🐠", fontSize = t(72f))
                }

                // ---------------------------------------------------- العنوان
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "انتهت اللعبة!",
                        style = TextStyle(
                            fontSize = t(34f),
                            fontWeight = FontWeight.Bold,
                            color = TitleOrange,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(Modifier.height(d(6f)))
                    Text(
                        text = "لقد نفدت طاقتك بالكامل!",
                        style = TextStyle(
                            fontSize = t(14f),
                            color = MutedWhite,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                // ---------------------------------------------------- البطاقة
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(d(18f)))
                        .background(CardNavy)
                        .padding(horizontal = d(14f), vertical = d(14f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "النتيجة النهائية",
                        style = TextStyle(fontSize = t(13f), color = MutedWhite),
                    )
                    Spacer(Modifier.height(d(2f)))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "💎", fontSize = t(26f))
                        Spacer(Modifier.width(d(8f)))
                        Text(
                            text = score.toString(),
                            style = TextStyle(
                                fontSize = t(40f),
                                fontWeight = FontWeight.Bold,
                                color = ScoreCyan,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }

                    Spacer(Modifier.height(d(10f)))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.12f)),
                    )
                    Spacer(Modifier.height(d(10f)))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(d(8f)),
                    ) {
                        StatTile(Modifier.weight(1f), "🐟", fish, "أسماك", fishPoints, s)
                        StatTile(Modifier.weight(1f), "🪰", insects, "حشرات", insectPoints, s)
                        StatTile(Modifier.weight(1f), "🪱", worms, "ديدان", wormPoints, s)
                    }

                    Spacer(Modifier.height(d(10f)))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "المستوى $level",
                            style = TextStyle(
                                fontSize = t(13f),
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite,
                            ),
                            maxLines = 1,
                        )
                        Text(
                            text = "🥇 المستوى الأقصى $bestLevel",
                            style = TextStyle(fontSize = t(13f), color = SoftWhite),
                            maxLines = 1,
                        )
                    }

                    if (isNewRecord) {
                        Spacer(Modifier.height(d(10f)))
                        Text(
                            text = "🎉 رقم قياسي جديد! 🏆",
                            style = TextStyle(fontSize = t(13f), color = Gold),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .clip(RoundedCornerShape(d(8f)))
                                .background(BadgeOlive)
                                .padding(horizontal = d(14f), vertical = d(7f)),
                        )
                    }
                }

                // ---------------------------------------------------- الأزرار
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(d(8f)),
                ) {
                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(d(52f)),
                        shape = RoundedCornerShape(d(12f)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ButtonOrange,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text(
                            text = "🔄 العب مجدداً",
                            style = TextStyle(fontSize = t(17f), fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    OutlinedButton(
                        onClick = onMainMenu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(d(50f)),
                        shape = RoundedCornerShape(d(12f)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftWhite),
                    ) {
                        Text(
                            text = "🏠 القائمة الرئيسية",
                            style = TextStyle(fontSize = t(16f), fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    modifier: Modifier,
    emoji: String,
    count: Int,
    label: String,
    points: Int,
    s: Float,
) {
    fun d(v: Float): Dp = (v * s).dp
    fun t(v: Float): TextUnit = (v * s).sp

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(d(12f)))
            .background(TileNavy)
            .border(1.dp, TileBorder, RoundedCornerShape(d(12f)))
            .padding(vertical = d(8f), horizontal = d(4f)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = emoji, fontSize = t(18f))
        Text(
            text = count.toString(),
            style = TextStyle(
                fontSize = t(22f),
                fontWeight = FontWeight.Bold,
                color = Color.White,
            ),
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = label,
            style = TextStyle(fontSize = t(11f), color = MutedWhite),
            maxLines = 1,
            softWrap = false,
        )
        Text(
            text = "$points نقطة",
            style = TextStyle(fontSize = t(11f), fontWeight = FontWeight.Bold, color = Gold),
            maxLines = 1,
            softWrap = false,
        )
    }
}
