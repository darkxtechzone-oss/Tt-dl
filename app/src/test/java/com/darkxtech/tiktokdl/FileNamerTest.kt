package com.darkxtech.tiktokdl

import com.darkxtech.tiktokdl.util.FileNamer
import com.darkxtech.tiktokdl.util.UrlUtils
import org.junit.Assert.*
import org.junit.Test

class FileNamerTest {
    @Test fun nameIsShortRandomWithExtension() {
        val a = FileNamer.random("mp4"); val b = FileNamer.random("mp4")
        assertTrue(Regex("^dx_[a-z0-9]{8}\\.mp4$").matches(a))
        assertNotEquals(a, b)
    }
    @Test fun urlChecks() {
        assertTrue(UrlUtils.isTikTok("https://www.tiktok.com/@u/video/1"))
        assertTrue(UrlUtils.isTikTok("https://vm.tiktok.com/abc"))
        assertFalse(UrlUtils.isTikTok("https://nottiktok.com/x"))
        assertFalse(UrlUtils.isHttps("http://example.com/a.mp4"))
        assertTrue(UrlUtils.isHttps("https://example.com/a.mp4"))
    }
}
