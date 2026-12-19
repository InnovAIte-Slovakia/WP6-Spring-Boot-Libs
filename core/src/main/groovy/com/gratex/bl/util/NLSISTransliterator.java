package com.gratex.bl.util;

import com.ibm.icu.text.Transliterator;

import java.util.HashSet;
import java.util.Set;

public class NLSISTransliterator {

    /** Basic Latin + Latin-1 + Latin Extended A Unicode characters **/
    private static final String SIS_II_MULTINATIONAL_CHARACTER_RULES =
        "\u00C1 > A ; \u00E1 > a; " + // A acute
        "\u00C0 > A; \u00E0 > a; " + // A grave
        "\u00C2 > A; \u00E2 > a; " + // A circumflex
        "\u00C4 > AE; \u00E4 > ae; " + // A diaeresis
        "\u00C3 > A; \u00E3 > a; " + // A tilde
        "\u0102 > A; \u0103 > a; " + // A breve
        "\u00C5 > AA; \u00E5 > aa; " + // A ring
        "\u0100 > A; \u0101 > a; " + // A macron
        "\u0104 > A; \u0105 > a; " + // A ogonek
        "\u0106 > C; \u0107 > c; " + // C acute
        "\u0108 > C; \u0109 > c; " + // C circumflex
        "\u010C > C; \u010D > c; " + // C caron
        "\u010A > C; \u010B > c; " + // C dot accent
        "\u00C7 > C; \u00E7 > c; " + // C cedilla
        "\u00D0 > D; \u00F0 > d; " + // Eth
        "\u010E > D; \u010F > d; " + // D Caron
        "\u00C9 > E; \u00E9 > e; " + // E acute
        "\u00C8 > E; \u00E8 > e; " + // E grave
        "\u00CA > E; \u00EA > e; " + // E circumflex
        "\u00CB > E; \u00EB > e; " + // E diaeresis
        "\u011A > E; \u011B > e; " + // E caron
        "\u0116 > E; \u0117 > e; " + // E dot accent
        "\u0112 > E; \u0113 > e; " + // E macron
        "\u0118 > E; \u0119 > e; " + // E ogonek
        "\u0114 > E; \u0115 > e; " + // E breve
        "\u011C > G; \u011D > g; " + // G circumflex
        "\u011E > G; \u011F > g; " + // G breve
        "\u0120 > G; \u0121 > g; " + // G dot accent
        "\u0122 > G; \u0123 > g; " + // G cedilla
        "\u0126 > H; \u0127 > h; " + // H bar
        "\u0124 > H; \u0125 > h; " + // H circumflex
        "\u00CD > I; \u00ED > i; " + // I acute
        "\u00CC > I; \u00EC > i; " + // I grave
        "\u00CE > I; \u00EE > i; " + // I circumflex
        "\u00CF > I; \u00EF > i; " + // I diaeresis
        "\u0128 > I; \u0129 > i; " + // I tilde
        "\u0130 > I; \u0131 > i; " + // I dot accent
        "\u012A > I; \u012B > i; " + // I macron
        "\u012E > I; \u012F > i; " + // I ogonek
        "\u012C > I; \u012D > i; " + // I breve
        "\u0134 > J; \u0135 > j; " + // J circumflex
        "\u0136 > K; \u0137 > k; " + // K cedilla
        "\u0141 > L; \u0142 > l; " + // L slash
        "\u0139 > L; \u013A > l; " + // L acute
        "\u013D > L; \u013E > l; " + // L caron
        "\u013B > L; \u013C > l; " + // L cedilla
        "\u013F > L; \u0140 > l; " + // L dot
        "\u0143 > N; \u0144 > n; " + // N acute
        "\u00D1 > N; \u00F1 > n; " + // N tilde
        "\u0147 > N; \u0148 > n; " + // N caron
        "\u0145 > N; \u0146 > n; " + // N cedilla
        "\u014A > N; \u014B > n; " + // Eng
        "\u00D8 > OE; \u00F8 > oe; " + // O slash
        "\u00D3 > O; \u00F3 > o; " + // O acute
        "\u00D2 > O; \u00F2 > o; " + // O grave
        "\u00D4 > O; \u00F4 > o; " + // O circumflex
        "\u00D6 > OE; \u00F6 > oe; " + // O diaeresis
        "\u00D5 > O; \u00F5 > o; " + // O tilde
        "\u0150 > O; \u0151 > o; " + // O double acute
        "\u014C > O; \u014D > o; " + // O macron
        "\u014E > O; \u014F > o; " + // O breve
        "\u0154 > R; \u0155 > r; " + // R acute
        "\u0158 > R; \u0159 > r; " + // R caron
        "\u0156 > R; \u0157 > r; " + // R cedilla
        "\u015A > S; \u015B > s; " + // S acute
        "\u015C > S; \u015D > s; " + // S circumflex
        "\u0160 > S; \u0161 > s; " + // S caron
        "\u015E > S; \u015F > s; " + // S cedilla
        "\u0166 > T; \u0167 > t; " + // T bar
        "\u0164 > T; \u0165 > t; " + // T caron
        "\u0162 > T; \u0163 > t; " + // T cedilla
        "\u00DA > U; \u00FA > u; " + // U acute
        "\u00D9 > U; \u00F9 > u; " + // U grave
        "\u00DB > U; \u00FB > u; " + // U circumflex
        "\u00DC > UE; \u00FC > ue; " + // U diaeresis
        "\u0168 > U; \u0169 > u; " + // U tilde
        "\u016C > U; \u016D > u; " + // U breve
        "\u0170 > U; \u0171 > u; " + // U double acute
        "\u016E > U; \u016F > u; " + // U ring
        "\u016A > U; \u016B > u; " + // U macron
        "\u0172 > U; \u0173 > u; " + // U ogonek
        "\u0174 > W; \u0175 > w; " + // W circumflex
        "\u00DD > Y; \u00FD > y; " + // Y acute
        "\u0176 > Y; \u0177 > y; " + // Y circumflex
        "\u0187 > Y; \u00FF > y; " + // Y diaeresis
        "\u0179 > Z; \u017A > z; " + // Z acute
        "\u017D > Z; \u017E > z; " + // Z caron
        "\u017B > Z; \u017C > z; " + // Z dot
        "\u00DE > TH; \u00FE > th; " + // Thorn (Iceland)
        "\u00C6 > AE; \u00E6 > ae; " + // ligature AE
        "\u0132 > IJ; \u0133 > ij; " + // ligature IJ
        "\u0152 > OE; \u0153 > oe; " + // ligature OE
        "\u00DF > SS;"; // double ss (Germany)

    /** Basic Latin + Latin-1 + Latin Extended A Unicode characters **/
    private static final String SIS_II_MULTINATIONAL_CHARACTER_RULES_EXT =
        "\u00C1 > A ; \u00E1 > a; " + // A acute
        "\u00C0 > A; \u00E0 > a; " + // A grave
        "\u00C2 > A; \u00E2 > a; " + // A circumflex
        "\u00C4 > A; \u00E4 > a; " + // A diaeresis
        "\u00C3 > A; \u00E3 > a; " + // A tilde
        "\u0102 > A; \u0103 > a; " + // A breve
        "\u00C5 > A; \u00E5 > a; " + // A ring
        "\u0100 > A; \u0101 > a; " + // A macron
        "\u0104 > A; \u0105 > a; " + // A ogonek
        "\u0106 > C; \u0107 > c; " + // C acute
        "\u0108 > C; \u0109 > c; " + // C circumflex
        "\u010C > C; \u010D > c; " + // C caron
        "\u010A > C; \u010B > c; " + // C dot accent
        "\u00C7 > C; \u00E7 > c; " + // C cedilla
        "\u00D0 > D; \u00F0 > d; " + // Eth
        "\u010E > D; \u010F > d; " + // D Caron
        "\u00C9 > E; \u00E9 > e; " + // E acute
        "\u00C8 > E; \u00E8 > e; " + // E grave
        "\u00CA > E; \u00EA > e; " + // E circumflex
        "\u00CB > E; \u00EB > e; " + // E diaeresis
        "\u011A > E; \u011B > e; " + // E caron
        "\u0116 > E; \u0117 > e; " + // E dot accent
        "\u0112 > E; \u0113 > e; " + // E macron
        "\u0118 > E; \u0119 > e; " + // E ogonek
        "\u0114 > E; \u0115 > e; " + // E breve
        "\u011C > G; \u011D > g; " + // G circumflex
        "\u011E > G; \u011F > g; " + // G breve
        "\u0120 > G; \u0121 > g; " + // G dot accent
        "\u0122 > G; \u0123 > g; " + // G cedilla
        "\u0126 > H; \u0127 > h; " + // H bar
        "\u0124 > H; \u0125 > h; " + // H circumflex
        "\u00CD > I; \u00ED > i; " + // I acute
        "\u00CC > I; \u00EC > i; " + // I grave
        "\u00CE > I; \u00EE > i; " + // I circumflex
        "\u00CF > I; \u00EF > i; " + // I diaeresis
        "\u0128 > I; \u0129 > i; " + // I tilde
        "\u0130 > I; \u0131 > i; " + // I dot accent
        "\u012A > I; \u012B > i; " + // I macron
        "\u012E > I; \u012F > i; " + // I ogonek
        "\u012C > I; \u012D > i; " + // I breve
        "\u0134 > J; \u0135 > j; " + // J circumflex
        "\u0136 > K; \u0137 > k; " + // K cedilla
        "\u0141 > L; \u0142 > l; " + // L slash
        "\u0139 > L; \u013A > l; " + // L acute
        "\u013D > L; \u013E > l; " + // L caron
        "\u013B > L; \u013C > l; " + // L cedilla
        "\u013F > L; \u0140 > l; " + // L dot
        "\u0143 > N; \u0144 > n; " + // N acute
        "\u00D1 > N; \u00F1 > n; " + // N tilde
        "\u0147 > N; \u0148 > n; " + // N caron
        "\u0145 > N; \u0146 > n; " + // N cedilla
        "\u014A > N; \u014B > n; " + // Eng
        "\u00D8 > O; \u00F8 > o; " + // O slash
        "\u00D3 > O; \u00F3 > o; " + // O acute
        "\u00D2 > O; \u00F2 > o; " + // O grave
        "\u00D4 > O; \u00F4 > o; " + // O circumflex
        "\u00D6 > O; \u00F6 > o; " + // O diaeresis
        "\u00D5 > O; \u00F5 > o; " + // O tilde
        "\u0150 > O; \u0151 > o; " + // O double acute
        "\u014C > O; \u014D > o; " + // O macron
        "\u014E > O; \u014F > o; " + // O breve
        "\u0154 > R; \u0155 > r; " + // R acute
        "\u0158 > R; \u0159 > r; " + // R caron
        "\u0156 > R; \u0157 > r; " + // R cedilla
        "\u015A > S; \u015B > s; " + // S acute
        "\u015C > S; \u015D > s; " + // S circumflex
        "\u0160 > S; \u0161 > s; " + // S caron
        "\u015E > S; \u015F > s; " + // S cedilla
        "\u0166 > T; \u0167 > t; " + // T bar
        "\u0164 > T; \u0165 > t; " + // T caron
        "\u0162 > T; \u0163 > t; " + // T cedilla
        "\u00DA > U; \u00FA > u; " + // U acute
        "\u00D9 > U; \u00F9 > u; " + // U grave
        "\u00DB > U; \u00FB > u; " + // U circumflex
        "\u00DC > U; \u00FC > u; " + // U diaeresis
        "\u0168 > U; \u0169 > u; " + // U tilde
        "\u016C > U; \u016D > u; " + // U breve
        "\u0170 > U; \u0171 > u; " + // U double acute
        "\u016E > U; \u016F > u; " + // U ring
        "\u016A > U; \u016B > u; " + // U macron
        "\u0172 > U; \u0173 > u; " + // U ogonek
        "\u0174 > W; \u0175 > w; " + // W circumflex
        "\u00DD > Y; \u00FD > y; " + // Y acute
        "\u0176 > Y; \u0177 > y; " + // Y circumflex
        "\u0187 > Y; \u00FF > y; " + // Y diaeresis
        "\u0179 > Z; \u017A > z; " + // Z acute
        "\u017D > Z; \u017E > z; " + // Z caron
        "\u017B > Z; \u017C > z; " + // Z dot
        "\u00DE > P; \u00FE > p; " + // Thorn (Iceland)
        "\u00C6 > A; \u00E6 > a; " + // ligature AE
        "\u0132 > IJ; \u0133 > ij; " + // ligature IJ
        "\u0152 > O; \u0153 > o; " + // ligature OE
        "\u00DF > s;"; // double ss (Germany)

    /** Cyrillic Unicode characters **/
    private static final String SIS_II_CYRILLIC_CHARACTER_RULES =
        "\u0410 > A; \u0430 > a; \u0411 > B; \u0431 > b; \u0412 > V; \u0432 > v; " +
        "\u0414 > D; \u0434 > d; \u0415 > E; \u0435 > e; \u0417 > Z; \u0437 > z; " +
        "\u0406 > I; \u0456 > i; \u0419 > I; \u0439 > i; \u041A > K; " +
        "\u043A > k; \u041B > L; \u043B > l; \u041C > M; \u043C > m; \u041D > N; " +
        "\u043D > n; \u041E > O; \u043E > o; \u041F > P; \u043F > p; \u0420 > R; " +
        "\u0440 > r; \u0421 > S; \u0441 > s; \u0422 > T; \u0442 > t; \u0423 > U; " +
        "\u0443 > u; \u0424 > F; \u0444 > f; " +
        "\u042B > Y; \u044B > y; \u042A > IE; \u044A > ie; \u042D > E; " +
        "\u044D > e; \u042E > IU; \u044E > iu; \u042F > IA; \u044F > ia; \u0474 > Y; " +
        "\u0475 > y; \u0490 > G; \u0491 > g; \u040E > U; \u045E > u; \u046A > U; " +
        "\u046B > u; \u0403 > G; \u0453 > g; \u0402 > D; \u0452 > d; \u0405 > DZ; " +
        "\u0455 > dz; \u0408 > J; \u0458 > j; \u040C > K; \u045C > k; \u0409 > LJ; " +
        "\u0459 > lj; \u040A > NJ; \u045A > nj; \u040B > C; \u045B > c; \u040F > DZ; " +
        "\u045F > dz; \u0404 > IE; \u0454 > ie; \u0407 > I; \u0457 > i;";

    /** Greek Unicode characters **/
    private static final String SIS_II_ISO843_CHARACTER_RULES =
        "\u0391 > A; \u03B1 > a; \u0392 > V; \u03B2 > v; \u0393 > G; \u03B3 > g; \u0394 > D; " +
        "\u03B4 > d; \u0395 > E; \u03B5 > e; \u0396 > Z; \u03B6 > z; \u0397 > II; " +
        "\u03B7 > ii; \u0398 > TH; \u03B8 > th; \u0399 > I; \u03B9 > i; \u039A > K; " +
        "\u03BA > k; \u039B > L; \u03BB > l; \u039C > M; \u03BC > m; \u039D > N; " +
        "\u03BD > n; \u039E > X; \u03BE > x; \u039F > O; \u03BF > o; \u03A0 > P; " +
        "\u03C0 > p; \u03A1 > R; \u03C1 > r; \u03A3 > S; \u03C3 > s; \u03C2 > s; " +
        "\u03A4 > T; \u03C4 > t; \u03A5 > Y; \u03C5 > y; \u03A6 > F; \u03C6 > f; " +
        "\u03A7 > CH; \u03C7 > ch; \u03A8 > PS; \u03C8 > ps; \u03A9 > OO; \u03C9 > oo; ";

    /** Default cyrillic Unicode characters for one-to-many transliteration **/
    private static final String SIS_II_CYRILLIC_DEFAULT_RULES =
        "\u0413 > G; \u0433 > g; \u0401 > E; \u0451 > e; \u0416 > ZH; \u0436 > zh; " +
        "\u0418 > I; \u0438 > i; \u0425 > KH; \u0445 > kh; \u0426 > TS; \u0446 > ts; " +
        "\u0427 > CH; \u0447 > ch; \u0428 > SH; \u0448 > sh; \u0429 > SHCH; \u0449 > shch; ";

    /** Belorussion cyrillic Unicode characters for one-to-many transliteration **/
    private static final String SIS_II_CYRILLIC_BELORUSSIAN_RULES =
        "\u0413 > H; \u0433 > h; \u0401 > IO; \u0451 > io; \u0416 > ZH; \u0436 > zh; " +
        "\u0418 > I; \u0438 > i; \u0425 > KH; \u0445 > kh; \u0426 > TS; \u0446 > ts; " +
        "\u0427 > CH; \u0447 > ch; \u0428 > SH; \u0448 > sh; \u0429 > SHCH; \u0449 > shch; ";

    /** Bulgarian cyrillic Unicode characters for one-to-many transliteration **/
    private static final String SIS_II_CYRILLIC_BULGARIAN_RULES =
        "\u0413 > G; \u0433 > g; \u0401 > E; \u0451 > e; \u0416 > ZH; \u0436 > zh; " +
        "\u0418 > I; \u0438 > i; \u0425 > KH; \u0445 > kh; \u0426 > TS; \u0446 > ts; " +
        "\u0427 > CH; \u0447 > ch; \u0428 > SH; \u0448 > sh; \u0429 > SHT; \u0449 > sht; ";

    /** Serbian cyrillic Unicode characters for one-to-many transliteration **/
    private static final String SIS_II_CYRILLIC_SERBIAN_MACEDONIAN_RULES =
        "\u0413 > H; \u0433 > h; \u0401 > E; \u0451 > e; \u0416 > Z; \u0436 > z; " +
        "\u0418 > I; \u0438 > i; \u0425 > H; \u0445 > h; \u0426 > C; \u0446 > c; " +
        "\u0427 > C; \u0447 > c; \u0428 > S; \u0448 > s; \u0429 > SHCH; \u0449 > shch; ";

    /** Ukrainian cyrillic Unicode characters for one-to-many transliteration **/
    private static final String SIS_II_CYRILLIC_UKRAINIAN_RULES =
        "\u0413 > G; \u0433 > g; \u0401 > E; \u0451 > e; \u0416 > ZH; \u0436 > zh; " +
        "\u0418 > Y; \u0438 > y; \u0425 > KH; \u0445 > kh; \u0426 > TS; \u0446 > ts; " +
        "\u0427 > CH; \u0447 > ch; \u0428 > SH; \u0448 > sh; \u0429 > SHCH; \u0449 > shch; ";

    private static final Transliterator[] transliterators;

    static{
        transliterators = new Transliterator[10];

        int i = 0;
        for(String s : new String[]{ SIS_II_MULTINATIONAL_CHARACTER_RULES, SIS_II_MULTINATIONAL_CHARACTER_RULES_EXT }) {

            transliterators[i++] = Transliterator.createFromRules("Null",
                    s +
                            SIS_II_CYRILLIC_CHARACTER_RULES +
                            SIS_II_CYRILLIC_DEFAULT_RULES +
                            SIS_II_ISO843_CHARACTER_RULES,
                    Transliterator.FORWARD);

            // Create a transliterator based on the Belorussian Cyrillic character set
            transliterators[i++] = Transliterator.createFromRules("Null",
                    s +
                            SIS_II_CYRILLIC_CHARACTER_RULES +
                            SIS_II_CYRILLIC_BELORUSSIAN_RULES +
                            SIS_II_ISO843_CHARACTER_RULES,
                    Transliterator.FORWARD);

            // Create a transliterator based on the Bulgarian Cyrillic character set
            transliterators[i++] = Transliterator.createFromRules("Null",
                    s +
                            SIS_II_CYRILLIC_CHARACTER_RULES +
                            SIS_II_CYRILLIC_BULGARIAN_RULES +
                            SIS_II_ISO843_CHARACTER_RULES,
                    Transliterator.FORWARD);

            // Create a transliterator based on the Serbian-Macedonian character set
            transliterators[i++] = Transliterator.createFromRules("Null",
                    s +
                            SIS_II_CYRILLIC_CHARACTER_RULES +
                            SIS_II_CYRILLIC_SERBIAN_MACEDONIAN_RULES +
                            SIS_II_ISO843_CHARACTER_RULES,
                    Transliterator.FORWARD);

            // Create a transliterator based on the Ukrainian character set
            transliterators[i++] = Transliterator.createFromRules("Null",
                    s +
                            SIS_II_CYRILLIC_CHARACTER_RULES +
                            SIS_II_CYRILLIC_UKRAINIAN_RULES +
                            SIS_II_ISO843_CHARACTER_RULES,
                    Transliterator.FORWARD);

        }
    }

    public static Set<String> transliterate(String uvOriginalValue){
        HashSet<String> s = new HashSet<>();

        for(Transliterator t : transliterators){
            String res = t.transliterate(uvOriginalValue);
            if(res != null) s.add(res);
        }

        return s;
    }

}
