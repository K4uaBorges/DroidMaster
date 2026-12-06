package api
/** Models compatibles*/

enum class GeminiModels(
    val modelId: String,
) {
    GEMINI_4_CARBON("gemini-4-carbon"),
    GEMINI_4_NEON("gemini-4-neon"),
    GEMINI_4_HYDROGEN("gemini-4-hydrogen"),
    GEMINI_4_ARGON("gemini-4-argon"),

    GEMINI_3_8_FLASH("gemini-3.8-flash"),
    GEMINI_3_7_FLASH("gemini-3.7-flash"),
    GEMINI_3_6_FLASH("gemini-3.6-flash"),
    GEMINI_3_5_FLASH("gemini-3.5-flash"),
    GEMINI_3_5_FLASH_LITE("gemini-3.5-flash-lite"),
    GEMINI_3_1_FLASH_LITE("gemini-3.1-flash-lite"),

    GEMINI_3_1_PRO_PREVIEW("gemini-3.1-pro-preview"),
    GEMINI_3_FLASH_PREVIEW("gemini-3-flash-preview"),

    GEMINI_FLASH_LATEST("gemini-flash-latest"),
}
