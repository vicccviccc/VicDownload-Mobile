package com.vicdownload.mobile
import org.junit.Assert.*
import org.junit.Test
class LinkTest{
 @Test fun accepts(){assertEquals("YouTube",platformOf("https://youtu.be/abc"));assertEquals("TikTok",platformOf("https://vm.tiktok.com/abc"));assertEquals("Instagram",platformOf("https://www.instagram.com/reel/abc/"))}
 @Test fun rejects(){assertNull(platformOf("https://youtube.com.evil.example/a"));assertNull(platformOf("https://evil.example/?url=youtube.com"));assertNull(platformOf("http://youtube.com/watch?v=x"));assertNull(platformOf("https://user@youtube.com/watch?v=x"))}
}
