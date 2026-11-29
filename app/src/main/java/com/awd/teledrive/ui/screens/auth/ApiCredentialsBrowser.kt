package com.awd.teledrive.ui.screens.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import com.awd.teledrive.R

/**
 * my.telegram.org — যেখান থেকে ব্যবহারকারী নিজের Telegram API ID / API hash
 * বানায় — অ্যাপের ভেতর থেকেই খোলে।
 *
 * Custom Tabs বেছে নেওয়া হয়েছে WebView-এর বদলে, কারণ:
 *  - Telegram-এর লগইন (ফোন নম্বর + কোড) আর CAPTCHA সিস্টেম ব্রাউজারের
 *    ইঞ্জিনেই চলে — অ্যাপ কখনো ব্যবহারকারীর Telegram পাসওয়ার্ড/কোড
 *    দেখে না, ছোঁয় না, লগও করে না। পেজের ভেতরের কিছুই অ্যাপ পড়ে না।
 *  - ট্যাবের উপরে নিজে থেকেই বন্ধ (X) বোতাম থাকে, আর সিস্টেম Back
 *    চাপলেও সরাসরি লগইন স্ক্রিনে ফেরা যায়।
 *  - my.telegram.org Telegram অ্যাপের deep-link ডোমেইন নয় (Telegram
 *    অ্যাপ শুধু t.me / telegram.me দাবি করে), তাই পেজটা সবসময়
 *    ব্রাউজারেই খোলে — Telegram অ্যাপ ইনস্টল থাকলেও।
 * WebView নিলে লগইন পেজটা অ্যাপের ভেতরে হোস্ট হতো — সেটাই এড়ানো হলো।
 */
private const val MY_TELEGRAM_ORG_URL = "https://my.telegram.org"

/** Login-এর গাঢ় ব্যাকগ্রাউন্ডের সাথে মিলিয়ে Custom Tab-এর টুলবারের রং। */
private val CUSTOM_TAB_TOOLBAR_COLOR = 0xFF0A101D.toInt()

/**
 * my.telegram.org Custom Tab-এ খোলে। Custom Tabs সাপোর্ট করা ব্রাউজার
 * না থাকলে আগের মতো বাইরের ব্রাউজারে খোলে; ডিভাইসে কোনো ব্রাউজারই
 * না থাকলে ক্র্যাশ না করে Toast দেখায়। লগইন স্ক্রিনে যা টাইপ করা
 * আছে তা এই রাউন্ড-ট্রিপে মোছে না (LoginContent-এর ঘরগুলো
 * rememberSaveable দিয়ে রাখা)।
 */
fun openMyTelegramOrg(context: Context) {
    val uri = Uri.parse(MY_TELEGRAM_ORG_URL)
    val opened = runCatching {
        CustomTabsIntent.Builder()
            .setToolbarColor(CUSTOM_TAB_TOOLBAR_COLOR)
            .setShowTitle(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_OFF)
            .build()
            .launchUrl(context, uri)
    }.isSuccess
    if (opened) return
    // Fallback: আগের মতো বাইরের ব্রাউজারে খোলা।
    val fallbackOpened = runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }.isSuccess
    if (!fallbackOpened) {
        Toast.makeText(
            context,
            context.getString(R.string.login_api_browser_unavailable),
            Toast.LENGTH_LONG
        ).show()
    }
}
