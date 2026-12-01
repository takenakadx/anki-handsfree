package com.takenakadx.handsfreecards.review

/**
 * 読み上げ言語が「自動」のとき、カードの文字から読み上げる言語を決める。
 *
 * - ひらがな・カタカナがあれば日本語
 * - ハングルがあれば韓国語
 * - 漢字だけなら日本語（中国語のデッキは設定で「中国語」を選ぶ）
 * - アルファベットだけなら英語
 * - 数字や記号だけなら日本語
 */
object LanguageDetector {

    fun resolve(choice: SpeechLanguage, text: String): SpeechLanguage =
        if (choice == SpeechLanguage.AUTO) detect(text) else choice

    fun detect(text: String): SpeechLanguage {
        var kana = 0
        var hangul = 0
        var han = 0
        var latin = 0
        for (ch in text) {
            when (Character.UnicodeBlock.of(ch)) {
                Character.UnicodeBlock.HIRAGANA,
                Character.UnicodeBlock.KATAKANA,
                Character.UnicodeBlock.KATAKANA_PHONETIC_EXTENSIONS,
                -> kana++

                // 半角カナと全角英字が同じブロックに入っている
                Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS ->
                    if (ch in 'ｦ'..'ﾟ') kana++ else if (ch.isLetter()) latin++

                Character.UnicodeBlock.HANGUL_SYLLABLES,
                Character.UnicodeBlock.HANGUL_JAMO,
                Character.UnicodeBlock.HANGUL_COMPATIBILITY_JAMO,
                -> hangul++

                Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS,
                Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A,
                -> han++

                else -> if (ch in 'a'..'z' || ch in 'A'..'Z' || (ch.isLetter() && ch.code in 0x00C0..0x024F)) latin++
            }
        }
        return when {
            kana > 0 -> SpeechLanguage.JAPANESE
            hangul > 0 -> SpeechLanguage.KOREAN
            han > 0 -> SpeechLanguage.JAPANESE
            latin > 0 -> SpeechLanguage.ENGLISH
            else -> SpeechLanguage.JAPANESE
        }
    }
}
