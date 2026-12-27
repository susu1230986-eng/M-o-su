
package vn.meo.bo;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;
import java.util.Random;

public class Brain {

    public static final Random R = new Random();

    public static final String[] TYPES = {
        "Ham chơi", "Lười", "Chảnh", "Nhõng nhẽo",
        "Tò mò", "Nghịch ngợm", "Tham ăn", "Triết gia"
    };

    public static final String[] SKINS = {
        "Mướp vàng", "Mèo mun", "Mèo trắng", "Tam thể",
        "Mèo Xiêm", "Tai cụp xám", "Mèo mập", "Mèo con"
    };

    // fur, muzzle, eyes, markings, pattern, folded ears, body size, scale
    public static final int[][] LOOK = {
        {0xFFE8923A,0xFFFFF3DF,0xFF2B211C,0xFFB9621D,1,0,20,100},
        {0xFF2E2A33,0xFF4A4450,0xFFFFD54F,0,0,0,20,100},
        {0xFFF5F2EC,0xFFFFFFFF,0xFF2979C9,0,0,0,20,100},
        {0xFFF5F2EC,0xFFFFFFFF,0xFF2B211C,0xFFE8923A,2,0,20,100},
        {0xFFEBD9BC,0xFF6D4C41,0xFF2979C9,0xFF6D4C41,3,0,18,100},
        {0xFF9AA0A8,0xFFEDEFF2,0xFF2B211C,0xFF6F757E,1,1,22,100},
        {0xFFE8B36A,0xFFFFF3DF,0xFF2B211C,0,0,0,28,100},
        {0xFFF2A65A,0xFFFFF3DF,0xFF2B211C,0xFFB9621D,1,0,20,72}
    };

    public enum Emotion {
        HAPPY, CURIOUS, SLEEPY, HUNGRY,
        ANNOYED, AFFECTIONATE, EXCITED, CALM
    }

    public static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("bo", Context.MODE_PRIVATE);
    }

    public static String pick(String... values) {
        return values[R.nextInt(values.length)];
    }

    public static int type(Context c) {
        return Math.max(0, Math.min(7, sp(c).getInt("type", 0)));
    }

    public static int skin(Context c) {
        return Math.max(0, Math.min(7, sp(c).getInt("skin", 0)));
    }

    public static float hunger(Context c) {
        return sp(c).getFloat("hunger", 30);
    }

    public static float energy(Context c) {
        return sp(c).getFloat("energy", 85);
    }

    public static int love(Context c) {
        return sp(c).getInt("love", 0);
    }

    public static Emotion emotion(Context c) {
        SharedPreferences s = sp(c);

        if (hunger(c) >= 75) return Emotion.HUNGRY;
        if (energy(c) <= 15) return Emotion.SLEEPY;
        if (s.getLong("annoyedUntil", 0) > System.currentTimeMillis())
            return Emotion.ANNOYED;
        if (s.getLong("excitedUntil", 0) > System.currentTimeMillis())
            return Emotion.EXCITED;
        if (s.getLong("petUntil", 0) > System.currentTimeMillis())
            return Emotion.AFFECTIONATE;

        return Emotion.CALM;
    }

    public static void pet(Context c) {
        SharedPreferences s = sp(c);
        s.edit()
            .putInt("love", Math.min(100, love(c) + 1))
            .putLong("petUntil", System.currentTimeMillis() + 12000)
            .putLong("excitedUntil", System.currentTimeMillis() + 3000)
            .apply();
    }

    public static void annoy(Context c) {
        sp(c).edit()
            .putLong("annoyedUntil", System.currentTimeMillis() + 5000)
            .apply();
    }

    public static void feed(Context c) {
        SharedPreferences s = sp(c);
        int fish = s.getInt("fish", 0);

        if (fish <= 0) return;

        s.edit()
            .putInt("fish", fish - 1)
            .putFloat("hunger", Math.max(0, hunger(c) - 40))
            .putLong("petUntil", System.currentTimeMillis() + 8000)
            .apply();
    }

    public static void addCoins(Context c, int amount) {
        SharedPreferences s = sp(c);
        s.edit().putInt("coins",
            Math.max(0, s.getInt("coins", 0) + amount)).apply();
    }

    public static void addFish(Context c, int amount) {
        SharedPreferences s = sp(c);
        s.edit().putInt("fish",
            Math.max(0, s.getInt("fish", 0) + amount)).apply();
    }

    public static void updateNeeds(Context c, float dt, boolean sleeping) {
        SharedPreferences s = sp(c);

        float hunger = hunger(c);
        float energy = energy(c);

        hunger = Math.min(100, hunger + dt * 0.014f);

        if (sleeping) {
            energy = Math.min(100, energy + dt * 8f);
        } else {
            energy = Math.max(0, energy - dt * 0.65f);
        }

        s.edit()
            .putFloat("hunger", hunger)
            .putFloat("energy", energy)
            .apply();
    }

    public static String idle(Context c) {
        int hour = Calendar.getInstance()
            .get(Calendar.HOUR_OF_DAY);

        if (hunger(c) > 75)
            return pick("Bụng tớ réo rồi...", "Có cá không?", "Măm măm!");

        if (energy(c) < 20)
            return pick("Oáp...", "Tớ muốn ngủ", "Kiếm chỗ nằm thôi");

        if (hour >= 22 || hour < 5)
            return pick("Khuya rồi...", "Ngủ thôi nha", "Meo...");

        return pick(
            "Cậu đang làm gì đó?",
            "Meo~",
            "Nhìn tớ nè!",
            "Đi dạo một chút",
            "Có gì vui không?",
            "Tớ đang quan sát"
        );
    }

    public static String reply(Context c, String message) {
        String m = message.toLowerCase().trim();
        SharedPreferences s = sp(c);

        if (m.contains("chào") || m.contains("hello"))
            return pick("Meo! Chào cậu!", "Bơ đây!", "Cậu đến rồi à?");

        if (m.contains("đói") || m.contains("ăn"))
            return hunger(c) > 60
                ? "Tớ đói rồi, có cá không?"
                : "Tớ chưa đói lắm!";

        if (m.contains("buồn") || m.contains("mệt")) {
            return "Tớ ngồi đây nghe cậu kể nhé. Nếu chuyện làm cậu buồn, cậu cũng có thể chia sẻ với người thân.";
        }

        if (m.contains("ngủ"))
            return "Ngủ ngon nha! Nhớ nghỉ ngơi đầy đủ.";

        if (m.contains("yêu") || m.contains("thương"))
            return "Gừ gừ... Tớ rất thích được cậu vuốt ve!";

        if (m.contains("chơi"))
            return "Đem đồ chơi ra đây! Tớ sẵn sàng rồi!";

        if (m.contains("tên") || m.contains("ai"))
            return "Tớ là Bơ, một chú mèo sống trong điện thoại!";

        if (m.contains("cảm ơn"))
            return "Meo~ Không có gì đâu!";

        return pick(
            "Meo? Cậu nói thêm cho tớ nghe nhé.",
            "Tớ đang lắng nghe!",
            "Câu này tớ chưa hiểu lắm.",
            "Hay cậu kể thêm một chút?"
        );
    }
}
