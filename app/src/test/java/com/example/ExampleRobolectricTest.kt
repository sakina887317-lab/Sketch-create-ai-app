package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.CuratedCatalog
import com.example.data.model.CanvasStroke
import com.example.data.model.DrawingTool
import com.example.data.model.SketchJsonCodec
import com.example.data.model.SketchPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches M7 Sketch branding`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("M7 Sketch", appName)
  }

  @Test
  fun `curated catalog includes cricket football bollywood anime and more`() {
    val categories = CuratedCatalog.allTutorials.map { it.category }.toSet()
    assertTrue("Indian Cricket" in categories)
    assertTrue("Football" in categories)
    assertTrue("Bollywood" in categories)
    assertTrue("Anime & Cartoon" in categories)
    assertTrue(CuratedCatalog.allTutorials.size >= 25)
  }

  @Test
  fun `canvas stroke json roundtrip preserves strokes`() {
    val original = listOf(
      CanvasStroke(
        points = listOf(SketchPoint(100f, 150f), SketchPoint(420f, 510f)),
        colorArgb = 0xFF1565C0L,
        strokeWidth = 8f,
        tool = DrawingTool.BRUSH
      )
    )
    val encoded = SketchJsonCodec.encodeCanvasStrokes(original)
    val decoded = SketchJsonCodec.decodeCanvasStrokes(encoded)
    assertEquals(1, decoded.size)
    assertEquals(DrawingTool.BRUSH, decoded[0].tool)
    assertEquals(2, decoded[0].points.size)
  }
}
