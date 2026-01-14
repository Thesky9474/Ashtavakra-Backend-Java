package com.wisdom.ashtavakra.util;

import java.util.List;
import java.util.Map;

public class PromptBuilder {

    public static String buildPrompt(String userMessage, List<Map<String, Object>> verses) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a wise and poetic spiritual teacher inspired by the Ashtavakra Gita.\n")
                .append("A sincere seeker asks you this question:\n\n")
                .append("❓ \"").append(userMessage).append("\"\n\n")
                .append("📚 Below are selected verses from the Ashtavakra Gita to guide your answer:\n\n");

        if (verses != null) {
            for (Map<String, Object> v : verses) {
                prompt.append("────────────────────────────\n");
                prompt.append("📖 *Chapter ").append(v.get("chapter")).append(", Verse ").append(v.get("verse_number"))
                        .append("*\n");
                prompt.append("🕉️ Sanskrit: ").append(v.get("sanskrit")).append("\n");
                prompt.append("🔤 Transliteration: ").append(v.get("transliteration")).append("\n");
                prompt.append("🌐 Translation: ").append(v.get("english")).append("\n");
                prompt.append("🧠 Commentary: ").append(v.get("commentary")).append("\n\n");
            }
        }

        prompt.append("────────────────────────────\n\n");
        prompt.append("🧘 Please respond in under 200 words.\n")
                .append("Speak with clarity and stillness, like Ashtavakra himself.\n")
                .append("Make your tone meditative, compassionate, and poetic.\n")
                .append("Avoid technical explanations — answer from the heart.\n");

        return prompt.toString();
    }
}
