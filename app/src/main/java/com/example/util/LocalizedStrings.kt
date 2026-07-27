package com.example.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

val LocalAppLanguage = staticCompositionLocalOf { "system" }

object Strings {
    fun get(key: String, lang: String): String {
        val actualLang = if (lang == "system") Locale.getDefault().language else lang
        val isFa = actualLang == "fa"
        return when (key) {
            "app_name" -> if (isFa) "ویبات موزیک" else "Vibeat Music"
            "settings" -> if (isFa) "تنظیمات" else "Settings"
            "appearance_theme" -> if (isFa) "پوسته ظاهری" else "Appearance Theme"
            "dark_theme" -> if (isFa) "تم تاریک" else "Dark Theme"
            "light_theme" -> if (isFa) "تم روشن" else "Light Theme"
            "follow_system" -> if (isFa) "پیروی از سیستم" else "Follow System"
            "system_default" -> if (isFa) "زبان پیش‌فرض سیستم (پیش‌فرض)" else "System Default Language"
            "language" -> if (isFa) "زبان برنامه" else "Application Language"
            "english" -> if (isFa) "انگلیسی (English)" else "English"
            "persian" -> if (isFa) "فارسی (Persian)" else "Persian (فارسی)"
            "dynamic_theme" -> if (isFa) "تم پویا بر اساس کاور آلبوم" else "Album Art Dynamic Theming"
            "dynamic_theme_desc" -> if (isFa) "تغییر رنگ‌های رابط کاربری بر اساس آلبوم در حال پخش" else "Adapt Now Playing interface colors to current song artwork"
            "rescan_music" -> if (isFa) "اسکن مجدد آهنگ‌های دستگاه" else "Force Rescan Local Music"
            "home" -> if (isFa) "خانه" else "Home"
            "search" -> if (isFa) "جستجو" else "Search"
            "vibemix" -> if (isFa) "وایب‌میکس" else "VibeMix"
            "library" -> if (isFa) "کتابخانه" else "Library"
            "playlists" -> if (isFa) "لیست‌های پخش" else "Playlists"
            "quick_access" -> if (isFa) "دسترسی سریع" else "Quick Access"
            "favorites" -> if (isFa) "علاقه‌مندی‌ها" else "Favorites"
            "recent" -> if (isFa) "اخیر" else "Recent"
            "recently_played" -> if (isFa) "پخش‌شده‌های اخیر" else "Recently Played"
            "top_played" -> if (isFa) "پربازدیدترین‌ها" else "Top Played"
            "folders" -> if (isFa) "پوشه‌ها" else "Folders"
            "albums" -> if (isFa) "آلبوم‌ها" else "Albums"
            "create_mix" -> if (isFa) "ساخت میکس هوشمند" else "Create AI Mix"
            "playing_ai_mix" -> if (isFa) "در حال پخش میکس هوشمند" else "PLAYING AI MIX"
            "playing_from_library" -> if (isFa) "در حال پخش از کتابخانه" else "PLAYING FROM LIBRARY"
            "energy" -> if (isFa) "انرژی" else "Energy"
            "mood" -> if (isFa) "حس و حال" else "Mood"
            "speed" -> if (isFa) "سرعت پخش" else "Playback Speed"
            "sleep_timer" -> if (isFa) "تایمر خواب" else "Sleep Timer"
            "add_to_playlist" -> if (isFa) "افزودن به لیست پخش" else "Add to Playlist"
            "lyrics" -> if (isFa) "متن ترانه" else "Lyrics"
            "queue" -> if (isFa) "صف پخش" else "Queue"
            "equalizer" -> if (isFa) "اکولایزر" else "Equalizer"
            "delete_song" -> if (isFa) "حذف آهنگ" else "Delete Song"
            "cancel" -> if (isFa) "لغو" else "Cancel"
            "delete" -> if (isFa) "حذف" else "Delete"
            "search_placeholder" -> if (isFa) "جستجوی آهنگ، خواننده، آلبوم..." else "Search songs, artists, albums..."
            "vibe_ai_suite" -> if (isFa) "مجموعه هوش مصنوعی پیشرفته VibeAI" else "VibeAI Super Intelligence Engine"
            "vibe_ai_suite_subtitle" -> if (isFa) "الگوریتم‌های پیشرفته دی‌جی • هارمونیک • ساختار هوشمند" else "Human DJ Algorithms • Harmonic Transitions • Smart DNA"
            "vibe_ai_banner_desc" -> if (isFa) "میکس اختصاصی بر اساس انرژی و حس و حال موزیک‌های شما" else "Auto-curated DJ set using local music energy & mood"
            "offline_ai" -> if (isFa) "موتور هوش مصنوعی ویبات" else "VIBEAI ENGINE"
            "select_seed_songs" -> if (isFa) "انتخاب آهنگ‌های شروع (چندتایی)" else "Select Seed Songs (Multi-Select)"
            "seed_songs_desc" -> if (isFa) "آهنگ‌های دلخواه را برای قرارگیری در میکس جدید انتخاب کنید" else "Pick multiple songs to include/seed your new AI Mix"
            "create_playlist" -> if (isFa) "ایجاد لیست پخش جدید" else "Create New Playlist"
            "no_songs_found" -> if (isFa) "هیچ آهنگی یافت نشد" else "No songs found"
            "mix_album" -> if (isFa) "میکس آلبوم" else "Mix Album"
            "mix_album_desc" -> if (isFa) "انتخاب آلبوم یا لیست برای میکس هوشمند دی‌جی" else "Select an album or playlist to generate a seamless AI mix"
            "style_crossover" -> if (isFa) "ترکیب سبک‌های مختلف" else "Style Crossover"
            "style_crossover_desc" -> if (isFa) "اجازه به دی‌جی هوش مصنوعی برای ترکیب سبک‌ها (مثلاً پاپ + رپ)" else "Allow AI DJ to blend different musical styles together"
            "smart_dj_engine" -> if (isFa) "موتور دی‌جی و ریمیکس هوشمند ویبات" else "Vibeat AI DJ & Remix Engine"
            "folder_vibemix" -> if (isFa) "وایب‌میکس پوشه" else "Folder VibeMix"
            "vibemix_folder_desc" -> if (isFa) "میکس پیوسته آهنگ‌های این پوشه" else "Create seamless AI mix from songs in this folder"
            "about" -> if (isFa) "درباره برنامه" else "About Vibeat"
            "artists" -> if (isFa) "خواننده‌ها" else "Artists"
            "genres" -> if (isFa) "سبک‌ها" else "Genres"
            "all_songs" -> if (isFa) "همه آهنگ‌ها" else "All Songs"
            "scan_complete" -> if (isFa) "اسکن تکمیل شد" else "Scan Complete"
            "play_all" -> if (isFa) "پخش همه" else "Play All"
            "shuffle_all" -> if (isFa) "پخش تصادفی" else "Shuffle All"
            "duration" -> if (isFa) "مدت زمان" else "Duration"
            "minutes" -> if (isFa) "دقیقه" else "Minutes"
            "media_library" -> if (isFa) "کتابخانه رسانه و اسکنر" else "Media Library & Scanner"
            
            // New AI Remix & Analysis strings
            "ai_remix" -> if (isFa) "ریمیکس هوشمند AI" else "AI Remix Studio"
            "ai_remix_desc" -> if (isFa) "ریمیکس زنده و تغییر سبک آهنگ با الگوریتم‌های هوش مصنوعی" else "Real-time AI style flip & DJ remixing"
            "remix_club" -> if (isFa) "کلاب اگستندد (Club Extended)" else "Club Extended Mix"
            "remix_nightcore" -> if (isFa) "نایت‌کور / تند (Speed Up)" else "Nightcore / Speed Up"
            "remix_lofi" -> if (isFa) "چیل لوفای (Chill Lo-Fi Flip)" else "Chill Lo-Fi Flip"
            "remix_bassboost" -> if (isFa) "بیس بوست سنگین (VIP Bass Boost)" else "VIP Bass Boosted"
            "remix_slowed" -> if (isFa) "کند + ریورب (Slowed + Reverb)" else "Slowed + Reverb"
            "remix_synthwave" -> if (isFa) "سینث‌ویو ۸۰s (Synthwave Flip)" else "80s Synthwave Flip"
            "remix_original" -> if (isFa) "نسخه اصلی (Original)" else "Original Audio"
            "ai_song_analysis" -> if (isFa) "تحلیل پیشرفته ساختار و کلید هارمونیک" else "Deep Song Analysis & Harmonic Key"
            "gemini_insights" -> if (isFa) "تحلیل عمیق هوش مصنوعی" else "VibeAI Music Insights"
            "asking_gemini" -> if (isFa) "در حال تحلیل هوشمند موزیک..." else "Analyzing song with VibeAI..."
            "get_gemini_review" -> if (isFa) "تحلیل عمیق موزیک" else "Get VibeAI Song Analysis"
            "harmonic_key" -> if (isFa) "کلید هارمونیک" else "Harmonic Key"
            "spectral_balance" -> if (isFa) "تعادل فرکانسی" else "Frequency Balance"
            "section_breakdown" -> if (isFa) "بخش‌های ساختار موزیک" else "Song Structural Sections"
            "dj_crossfade_points" -> if (isFa) "نقاط میکس پیوسته دی‌جی" else "Optimal DJ Mix-In/Out Points"
            else -> key
        }
    }
}

@Composable
@ReadOnlyComposable
fun stringRes(key: String): String {
    val lang = LocalAppLanguage.current
    return Strings.get(key, lang)
}
