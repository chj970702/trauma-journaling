package com.deeplink.trauma_journaling.biz.constant

enum class MoodWeather(
        val range: IntRange,
        val weather: String,        // 마음날씨
        val feedback: String        // 피드백
) {
    SUNNY(85..100, "맑음", "마음이 전반적으로 안정적이었어요. 일상 속에서 작은 여유와 만족감을 잘 지켜냈네요."),
    PARTLY_SUNNY(70..84, "약한 햇살", "대체로 평온한 시간을 보내고 계시네요. 가끔은 흔들렸지만, 전체적으로 균형을 잘 유지했어요."),
    CLOUDY(55..69, "흐림","마음이 조금 흐렸던 시간이었어요. 피로나 걱정이 있었지만, 스스로를 지켜내려는 흔적이 보여요."),
    RAIN(40..54, "비","요즘 마음이 꽤 무겁게 느껴졌을지도 몰라요. 그럼에도 불구하고 이 시간을 잘 견뎌낸 자신을 인정해 주세요."),
    STORM(0..39, "폭풍", "유난히 힘든 시간을 보냈나 봐요. 모든 감정엔 이유가 있으니, 자신을 비난하지 말고 충분히 쉬어가도 괜찮아요.");

    companion object {
        fun fromScore(score0to100: Int): MoodWeather {
            val s = score0to100.coerceIn(0, 100)
            return entries.first { s in it.range }
        }
    }
}