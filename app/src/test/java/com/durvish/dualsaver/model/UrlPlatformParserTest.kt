package com.durvish.dualsaver.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlPlatformParserTest {

    @Test
    fun `detects youtube watch shorts and youtu_be urls`() {
        assertEquals(
            Platform.YOUTUBE,
            UrlPlatformParser.detectPlatform("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        )
        assertEquals(
            Platform.YOUTUBE,
            UrlPlatformParser.detectPlatform("https://youtu.be/dQw4w9WgXcQ?si=abc")
        )
        assertEquals(
            Platform.YOUTUBE,
            UrlPlatformParser.detectPlatform("https://youtube.com/shorts/abc12345")
        )
        assertEquals(
            Platform.YOUTUBE,
            UrlPlatformParser.detectPlatform("https://m.youtube.com/watch?v=abc")
        )
    }

    @Test
    fun `detects facebook reels watch and fb_watch urls`() {
        assertEquals(
            Platform.FACEBOOK,
            UrlPlatformParser.detectPlatform("https://www.facebook.com/reel/1234567890")
        )
        assertEquals(
            Platform.FACEBOOK,
            UrlPlatformParser.detectPlatform("https://fb.watch/xyz123/")
        )
        assertEquals(
            Platform.FACEBOOK,
            UrlPlatformParser.detectPlatform("https://m.facebook.com/watch/?v=998877")
        )
        assertEquals(
            Platform.FACEBOOK,
            UrlPlatformParser.detectPlatform("https://www.facebook.com/share/v/12345/")
        )
    }

    @Test
    fun `extracts first url from share text`() {
        val shared = "Watch this cool video! https://youtu.be/abc123_XYZ?feature=shared."
        assertEquals("https://youtu.be/abc123_XYZ?feature=shared", UrlPlatformParser.extractFirstUrl(shared))
        assertTrue(UrlPlatformParser.isValidSupportedUrl(shared))
        assertEquals(Platform.YOUTUBE, UrlPlatformParser.detectPlatform(shared))
    }

    @Test
    fun `rejects unsupported or empty urls`() {
        assertEquals(Platform.UNKNOWN, UrlPlatformParser.detectPlatform(""))
        assertEquals(Platform.UNKNOWN, UrlPlatformParser.detectPlatform("https://example.com/video"))
        assertFalse(UrlPlatformParser.isValidSupportedUrl("not a url"))
        assertFalse(UrlPlatformParser.isValidSupportedUrl("https://vimeo.com/12345"))
    }

    @Test
    fun `builds expected format selectors for quality chips`() {
        assertEquals(
            "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best",
            DownloadQuality.BEST_MP4.buildVideoFormatSelector()
        )
        assertEquals(
            "bestvideo[height<=1080][ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best",
            DownloadQuality.MP4_1080.buildVideoFormatSelector()
        )
        assertEquals(
            "bestvideo[height<=720][ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best",
            DownloadQuality.MP4_720.buildVideoFormatSelector()
        )
        assertEquals(
            "bestvideo[height<=480][ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best",
            DownloadQuality.MP4_480.buildVideoFormatSelector()
        )
        assertNull(DownloadQuality.MP3.buildVideoFormatSelector())
    }
}
