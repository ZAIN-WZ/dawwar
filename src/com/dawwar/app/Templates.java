package com.dawwar.app;

import java.util.ArrayList;
import java.util.List;

public class Templates {
    public static class Template {
        public final String name;
        public final String[] entries;
        public final int[] palette;

        Template(String name, String[] entries, int[] palette) {
            this.name = name;
            this.entries = entries;
            this.palette = palette;
        }
    }

    private static final int[] PASTEL = {0xFF88E1AE, 0xFF64B1E3, 0xFFB280C7, 0xFFF8DE75};
    private static final int[] CANDY = {0xFFF49AC1, 0xFFF7A35C, 0xFF88E1AE, 0xFF64B1E3, 0xFFB280C7};
    private static final int[] FRESH = {0xFF6FD6C6, 0xFF88E1AE, 0xFFF8DE75, 0xFF64B1E3};
    private static final int[] WARM = {0xFFF8DE75, 0xFFF7A35C, 0xFFE57373, 0xFFF49AC1};
    private static final int[] COOL = {0xFF64B1E3, 0xFF6FD6C6, 0xFFB280C7, 0xFF88E1AE};
    private static final int[] BOLD = {0xFFE57373, 0xFFF7A35C, 0xFFF8DE75, 0xFF88E1AE, 0xFF64B1E3, 0xFFB280C7};

    public static List<Template> all() {
        List<Template> t = new ArrayList<>();
        t.add(new Template("نعم / لا / ربما", new String[]{"نعم", "لا", "ربما"}, FRESH));
        t.add(new Template("أرقام ١–١٠", new String[]{"١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "١٠"}, PASTEL));
        t.add(new Template("أيام الأسبوع", new String[]{"السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"}, COOL));
        t.add(new Template("شهور السنة", new String[]{"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"}, PASTEL));
        t.add(new Template("شو ناكل؟", new String[]{"بيتزا", "برغر", "شاورما", "سوشي", "مندي", "فلافل", "باستا", "سلطة"}, WARM));
        t.add(new Template("نوع الفيلم", new String[]{"أكشن", "كوميدي", "دراما", "رعب", "خيال علمي", "أنيميشن", "وثائقي", "رومانسي"}, CANDY));
        t.add(new Template("رياضة", new String[]{"كرة قدم", "كرة سلة", "تنس", "سباحة", "جري", "طائرة", "شطرنج", "كريكيت"}, FRESH));
        t.add(new Template("مهام منزلية", new String[]{"غسيل", "تنظيف", "طهي", "تسوّق", "ترتيب", "جلي", "كوي", "رمي القمامة"}, WARM));
        t.add(new Template("عقوبات", new String[]{"١٠ قفزات", "غنِّ أغنية", "ارقص ٣٠ ثانية", "قل نكتة", "تحدّث بلهجة أخرى", "لا تتكلم دقيقة", "١٠ تمرينات", "اشرب كوب ماء"}, BOLD));
        t.add(new Template("أسئلة", new String[]{"شو نأكل؟", "وين نسافر؟", "شو نشاهد؟", "مين يبدأ؟", "إمتى نلتقي؟", "كيف نحتفل؟"}, COOL));
        t.add(new Template("ألوان", new String[]{"أحمر", "أزرق", "أخضر", "أصفر", "بنفسجي", "برتقالي", "وردي", "تركوازي"}, CANDY));
        t.add(new Template("حروف", new String[]{"أ", "ب", "ت", "ث", "ج", "ح", "خ", "د"}, PASTEL));
        t.add(new Template("مين يبدأ؟", new String[]{"أحمد", "سارة", "ليلى", "عمر", "نور", "يوسف", "مريم", "خالد"}, PASTEL));
        t.add(new Template("تحدي سريع", new String[]{"١٠ ثوانٍ", "٢٠ ثانية", "٣٠ ثانية", "دقيقة", "دقيقتان", "٥ دقائق"}, BOLD));
        return t;
    }
}
