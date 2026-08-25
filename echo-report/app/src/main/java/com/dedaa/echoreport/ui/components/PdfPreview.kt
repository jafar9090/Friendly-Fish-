package com.dedaa.echoreport.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.dedaa.echoreport.pdf.EchoPrinter
import com.dedaa.echoreport.ui.theme.Muted
import com.dedaa.echoreport.ui.theme.PaperGrey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Live A4 preview: exactly the pages that will come out of the printer. */
@Composable
fun PdfPreview(
    file: File?,
    stamp: Long,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(PaperGrey),
    ) {
        val density = LocalDensity.current
        val targetWidthPx = with(density) { (maxWidth - 32.dp).toPx() }.toInt().coerceIn(200, 2200)
        var pages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
        var loading by remember { mutableStateOf(false) }

        LaunchedEffect(file, stamp, targetWidthPx) {
            if (file == null) {
                pages = emptyList()
                return@LaunchedEffect
            }
            loading = true
            pages = withContext(Dispatchers.IO) {
                val count = EchoPrinter.pageCount(file)
                (0 until count).mapNotNull { EchoPrinter.renderPage(file, it, targetWidthPx) }
            }
            loading = false
        }

        when {
            pages.isNotEmpty() -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                pages.forEach { bitmap ->
                    Surface(
                        shape = RoundedCornerShape(2.dp),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "المعاينة ستظهر هنا",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted,
                )
            }
        }
    }
}
