package com.skiptopic.dcy;

import java.util.Locale;

import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.text.style.UnderlineSpan;

/**
 * Tiny Markdown -> Spanned renderer for old Android (only uses framework spans
 * available since API 1). It removes the noisy markers (** __ ` # > etc.) and
 * renders the common formatting the DeepSeek replies use: bold/italic, inline
 * code, fenced code blocks, headings, lists, quotes, tables, links and
 * [citation:N] markers. It is streaming friendly: an unclosed ** is styled to
 * the end of the current text instead of showing raw asterisks.
 */
class Markdown {
    private static final int COLOR_CODE_BG = 0xFFF0F1F3;
    private static final int COLOR_CODE_FG = 0xFF9A3B3B;
    private static final int COLOR_CODE_BLOCK = 0xFF333333;
    private static final int COLOR_QUOTE = 0xFF6B7280;
    private static final int COLOR_LINK = 0xFF4D6BFE;
    private static final int COLOR_HR = 0xFFD0D3D9;

    private Markdown() {}

    static CharSequence render(String src) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        if (src == null || src.length() == 0) return out;
        String s = src.replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = s.split("\n", -1);
        boolean inCode = false;
        String fence = null;
        int codeStart = -1;
        boolean pendingBlank = false;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String trimmed = line.trim();

            if (inCode) {
                if (isFenceClose(trimmed, fence)) {
                    styleCodeBlock(out, codeStart);
                    inCode = false;
                    fence = null;
                    codeStart = -1;
                } else {
                    if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                    out.append(line);
                    out.append('\n');
                }
                continue;
            }

            if (isFenceOpen(trimmed)) {
                if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
                codeStart = out.length();
                inCode = true;
                fence = trimmed.startsWith("~~~") ? "~~~" : "```";
                pendingBlank = false;
                continue;
            }

            if (trimmed.length() == 0) {
                if (out.length() > 0) pendingBlank = true;
                continue;
            }

            if (pendingBlank) {
                ensureNewline(out);
                if (!endsWithDoubleNewline(out)) out.append('\n');
                pendingBlank = false;
            }

            // heading: # .. ###### text
            int h = 0;
            while (h < line.length() && h < 6 && line.charAt(h) == '#') h++;
            if (h > 0 && (h == line.length() || line.charAt(h) == ' ' || line.charAt(h) == '\t')) {
                String content = line.substring(h).trim();
                int start = out.length();
                appendInline(out, content, 0);
                int end = out.length();
                if (end > start) {
                    out.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    float scale = h == 1 ? 1.35f : h == 2 ? 1.25f : h == 3 ? 1.15f : 1.08f;
                    out.setSpan(new RelativeSizeSpan(scale), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                out.append('\n');
                continue;
            }

            // horizontal rule
            if (isHorizontalRule(trimmed)) {
                int start = out.length();
                out.append("────────────");
                out.setSpan(new ForegroundColorSpan(COLOR_HR), start, out.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                out.append('\n');
                continue;
            }

            // table separator row: | --- | :---: |
            if (isTableSeparator(trimmed)) {
                continue;
            }

            // blockquote: strip leading '>' markers, indent and gray
            if (trimmed.startsWith(">")) {
                String content = trimmed;
                while (content.startsWith(">")) {
                    content = content.substring(1);
                    if (content.startsWith(" ")) content = content.substring(1);
                    content = content.trim();
                }
                int start = out.length();
                out.append("  ");
                appendInline(out, content, 0);
                int end = out.length();
                if (end > start) {
                    out.setSpan(new ForegroundColorSpan(COLOR_QUOTE), start, end,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                out.append('\n');
                continue;
            }

            // table row: | a | b |
            if (isTableRow(trimmed)) {
                appendTableRow(out, trimmed);
                out.append('\n');
                continue;
            }

            // list items
            int indent = 0;
            int p = 0;
            while (p < line.length() && (line.charAt(p) == ' ' || line.charAt(p) == '\t')) {
                indent += line.charAt(p) == '\t' ? 2 : 1;
                p++;
            }
            String rest = line.substring(p);
            if (rest.startsWith("- ") || rest.startsWith("* ") || rest.startsWith("+ ")) {
                appendSpaces(out, Math.min(indent, 8));
                out.append("• ");
                appendInline(out, rest.substring(2).trim(), 0);
                out.append('\n');
                continue;
            }
            int q = 0;
            while (q < rest.length() && rest.charAt(q) >= '0' && rest.charAt(q) <= '9') q++;
            if (q > 0 && q <= 3 && q + 1 < rest.length()
                    && (rest.charAt(q) == '.' || rest.charAt(q) == ')')
                    && rest.charAt(q + 1) == ' ') {
                appendSpaces(out, Math.min(indent, 8));
                out.append(rest.substring(0, q)).append(". ");
                appendInline(out, rest.substring(q + 2).trim(), 0);
                out.append('\n');
                continue;
            }

            // normal paragraph line
            appendInline(out, line.trim(), 0);
            out.append('\n');
        }

        if (inCode && codeStart >= 0) styleCodeBlock(out, codeStart);

        while (out.length() > 0) {
            char c = out.charAt(out.length() - 1);
            if (c == '\n' || c == ' ') out.delete(out.length() - 1, out.length());
            else break;
        }
        return out;
    }

    private static boolean isFenceOpen(String t) {
        return t.startsWith("```") || t.startsWith("~~~");
    }

    private static boolean isFenceClose(String t, String fence) {
        return fence != null && t.startsWith(fence);
    }

    private static void ensureNewline(SpannableStringBuilder out) {
        if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') out.append('\n');
    }

    private static boolean endsWithDoubleNewline(SpannableStringBuilder out) {
        int n = out.length();
        return n >= 2 && out.charAt(n - 1) == '\n' && out.charAt(n - 2) == '\n';
    }

    private static boolean isHorizontalRule(String t) {
        if (t.length() < 3) return false;
        char c = t.charAt(0);
        if (c != '-' && c != '*' && c != '_') return false;
        for (int i = 0; i < t.length(); i++) {
            char x = t.charAt(i);
            if (x != c && x != ' ' && x != '\t') return false;
        }
        int count = 0;
        for (int i = 0; i < t.length(); i++) if (t.charAt(i) == c) count++;
        return count >= 3;
    }

    private static boolean isTableSeparator(String t) {
        if (t.indexOf('-') < 0) return false;
        boolean hasPipe = false;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c == '|') hasPipe = true;
            else if (c != '-' && c != ':' && c != ' ' && c != '\t') return false;
        }
        if (!hasPipe) return false;
        // needs at least one run of '-' to look like |---|
        return true;
    }

    private static boolean isTableRow(String t) {
        if (t.length() < 2) return false;
        // Also treat a row still streaming (no trailing '|' yet) as a table row.
        return t.startsWith("|");
    }

    private static void appendTableRow(SpannableStringBuilder out, String t) {
        String body = t.endsWith("|") ? t.substring(1, t.length() - 1) : t.substring(1);
        // split on '|' but keep || pipes inside inline code intact
        java.util.ArrayList<String> cells = new java.util.ArrayList<String>();
        StringBuilder cur = new StringBuilder();
        boolean inCode = false;
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '`') inCode = !inCode;
            if (c == '|' && !inCode) {
                cells.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        cells.add(cur.toString());
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) out.append("  ");
            appendInline(out, cells.get(i).trim(), 0);
        }
    }

    private static void appendSpaces(SpannableStringBuilder out, int n) {
        for (int i = 0; i < n; i++) out.append(' ');
    }

    private static void styleCodeBlock(SpannableStringBuilder out, int start) {
        int end = out.length();
        if (end <= start) return;
        out.setSpan(new TypefaceSpan("monospace"), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new BackgroundColorSpan(COLOR_CODE_BG), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new ForegroundColorSpan(COLOR_CODE_BLOCK), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new RelativeSizeSpan(0.9f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private static void appendCodeSpan(SpannableStringBuilder out, String code) {
        int start = out.length();
        out.append(code);
        int end = out.length();
        if (end > start) {
            out.setSpan(new TypefaceSpan("monospace"), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new ForegroundColorSpan(COLOR_CODE_FG), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new BackgroundColorSpan(COLOR_CODE_BG), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private static boolean isEscapable(char c) {
        return c == '*' || c == '_' || c == '`' || c == '~' || c == '[' || c == ']'
                || c == '(' || c == ')' || c == '#' || c == '\\' || c == '-' || c == '+';
    }

    private static boolean isWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r';
    }

    private static boolean isAlnum(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                || Character.isLetterOrDigit(c);
    }

    private static String repeat(char c, int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(c);
        return b.toString();
    }

    private static int findClosingBracket(String s, int from) {
        int depth = 0;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\') { i++; continue; }
            if (c == '[') depth++;
            else if (c == ']') {
                if (depth == 0) return i;
                depth--;
            }
        }
        return -1;
    }

    /**
     * Finds a closing marker starting at from. For single-char markers skip
     * runs of 2+ (so * inside ** does not close italic).
     */
    private static int findMarker(String s, int from, char ch, int count) {
        for (int i = from; i < s.length(); i++) {
            if (s.charAt(i) == '\\') { i++; continue; }
            if (s.charAt(i) != ch) continue;
            if (count == 1) {
                // single char: must not be part of a 2+ run
                boolean prevSame = i > 0 && s.charAt(i - 1) == ch;
                boolean nextSame = i + 1 < s.length() && s.charAt(i + 1) == ch;
                if (prevSame || nextSame) continue;
                if (ch == '_' && i + 1 < s.length() && isAlnum(s.charAt(i + 1))) continue;
                return i;
            } else {
                boolean ok = true;
                for (int k = 0; k < count; k++) {
                    if (i + k >= s.length() || s.charAt(i + k) != ch) { ok = false; break; }
                }
                if (!ok) continue;
                if (ch == '_' && i + count < s.length() && isAlnum(s.charAt(i + count))) continue;
                return i;
            }
        }
        return -1;
    }

    private static void applyEmphasis(SpannableStringBuilder out, int start, int end, int count) {
        if (end <= start) return;
        if (count >= 3) {
            out.setSpan(new StyleSpan(Typeface.BOLD_ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else if (count == 2) {
            out.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else {
            out.setSpan(new StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private static boolean looksLikeMath(String inner) {
        if (inner.length() == 0) return false;
        for (int i = 0; i < inner.length(); i++) {
            char c = inner.charAt(i);
            if (c == '\\' || c == '^' || c == '_' || c == '=' || c == '{' || c == '}'
                    || c == '√' || c == '≤' || c == '≥' || c == '×' || c == '÷' || c == '±'
                    || c == '∑' || c == '∫' || c == 'π' || c == '∞' || c == '≈' || c == '≠') {
                return true;
            }
        }
        if (inner.length() <= 20) {
            boolean hasSpace = false;
            boolean numericOnly = true;
            for (int i = 0; i < inner.length(); i++) {
                char c = inner.charAt(i);
                if (isWhitespace(c)) hasSpace = true;
                if (!((c >= '0' && c <= '9') || c == '.' || c == ',' || c == '%' || c == ':')) {
                    numericOnly = false;
                }
            }
            if (!hasSpace && !numericOnly) return true;
        }
        return false;
    }

    private static void appendInline(SpannableStringBuilder out, String s, int depth) {
        if (s == null || s.length() == 0) return;
        if (depth > 5) {
            out.append(s);
            return;
        }
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);

            // backslash escapes and LaTeX \( \) \[ \] delimiters
            if (c == '\\' && i + 1 < n) {
                char nx = s.charAt(i + 1);
                if (nx == '(' || nx == ')' || nx == '[' || nx == ']') {
                    i += 2;
                    continue;
                }
                if (isEscapable(nx)) {
                    out.append(nx);
                    i += 2;
                    continue;
                }
            }

            // inline code
            if (c == '`') {
                int run = 1;
                while (i + run < n && s.charAt(i + run) == '`') run++;
                String marker = repeat('`', run);
                int close = s.indexOf(marker, i + run);
                if (close < 0) {
                    appendCodeSpan(out, s.substring(i + run));
                    i = n;
                } else {
                    String code = s.substring(i + run, close);
                    if (code.length() >= 2 && code.startsWith(" ") && code.endsWith(" ")
                            && code.trim().length() > 0) {
                        code = code.substring(1, code.length() - 1);
                    }
                    appendCodeSpan(out, code);
                    i = close + run;
                }
                continue;
            }

            // image ![alt](url)
            if (c == '!' && i + 1 < n && s.charAt(i + 1) == '[') {
                int rb = findClosingBracket(s, i + 2);
                if (rb > 0 && rb + 1 < n && s.charAt(rb + 1) == '(') {
                    int rp = s.indexOf(')', rb + 2);
                    String alt = s.substring(i + 2, rb).trim();
                    if (alt.length() > 0) appendInline(out, alt, depth + 1);
                    else out.append("（图片）");
                    i = rp < 0 ? n : rp + 1;
                    continue;
                }
            }

            // citation or link
            if (c == '[') {
                if (s.startsWith("[citation:", i)) {
                    int rb = s.indexOf(']', i);
                    i = rb < 0 ? n : rb + 1;
                    continue;
                }
                int rb = findClosingBracket(s, i + 1);
                if (rb > 0 && rb + 1 < n && s.charAt(rb + 1) == '(') {
                    int rp = s.indexOf(')', rb + 2);
                    String label = s.substring(i + 1, rb);
                    String url = rp < 0 ? "" : s.substring(rb + 2, rp);
                    int start = out.length();
                    if (label.length() > 0) appendInline(out, label, depth + 1);
                    else out.append(url);
                    int end = out.length();
                    if (end > start && rp >= 0) {
                        out.setSpan(new ForegroundColorSpan(COLOR_LINK), start, end,
                                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        out.setSpan(new UnderlineSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                    i = rp < 0 ? n : rp + 1;
                    continue;
                }
            }

            // bold / italic: * or _
            if (c == '*' || c == '_') {
                int run = 1;
                while (i + run < n && s.charAt(i + run) == c) run++;
                int count = run > 3 ? 3 : run;
                boolean allow = true;
                if (c == '_' && i > 0 && isAlnum(s.charAt(i - 1))) allow = false;
                if (allow) {
                    String marker = repeat(c, count);
                    int close = findMarker(s, i + count, c, count);
                    if (close >= 0) {
                        String inner = s.substring(i + count, close);
                        if (inner.length() > 0 && !isWhitespace(inner.charAt(0))) {
                            int start = out.length();
                            appendInline(out, inner, depth + 1);
                            int end = out.length();
                            applyEmphasis(out, start, end, count);
                            i = close + count;
                            if (run > count) i += (run - count);
                            continue;
                        }
                    } else if (count >= 2) {
                        // streaming: unclosed ** (or __) goes bold to the end
                        String inner = s.substring(i + count);
                        // drop a lone trailing marker char (the first half of a closing **)
                        if (inner.endsWith(String.valueOf(c)) && !inner.endsWith(marker)) {
                            inner = inner.substring(0, inner.length() - 1);
                        }
                        int start = out.length();
                        appendInline(out, inner, depth + 1);
                        int end = out.length();
                        applyEmphasis(out, start, end, count);
                        i = n;
                        continue;
                    } else if (c == '*' && i + 1 < n && !isWhitespace(s.charAt(i + 1))) {
                        String inner = s.substring(i + 1);
                        int start = out.length();
                        appendInline(out, inner, depth + 1);
                        int end = out.length();
                        applyEmphasis(out, start, end, 1);
                        i = n;
                        continue;
                    }
                }
                out.append(s, i, i + run);
                i += run;
                continue;
            }

            // strikethrough ~~text~~
            if (c == '~' && i + 1 < n && s.charAt(i + 1) == '~') {
                int close = s.indexOf("~~", i + 2);
                String inner;
                if (close < 0) {
                    inner = s.substring(i + 2);
                    i = n;
                } else {
                    inner = s.substring(i + 2, close);
                    i = close + 2;
                }
                int start = out.length();
                appendInline(out, inner, depth + 1);
                int end = out.length();
                if (end > start) {
                    out.setSpan(new StrikethroughSpan(), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                continue;
            }

            // math delimiters $$..$$ and $..$
            if (c == '$') {
                if (i + 1 < n && s.charAt(i + 1) == '$') {
                    int close = s.indexOf("$$", i + 2);
                    String inner;
                    if (close < 0) {
                        inner = s.substring(i + 2);
                        i = n;
                    } else {
                        inner = s.substring(i + 2, close);
                        i = close + 2;
                    }
                    appendInline(out, inner, depth + 1);
                    continue;
                }
                int close = s.indexOf('$', i + 1);
                if (close > i + 1) {
                    String inner = s.substring(i + 1, close);
                    if (looksLikeMath(inner)) {
                        appendInline(out, inner, depth + 1);
                        i = close + 1;
                        continue;
                    }
                }
            }

            // simple <br> tags
            if (c == '<') {
                int gt = s.indexOf('>', i);
                if (gt > i && gt - i <= 6) {
                    String tag = s.substring(i + 1, gt).toLowerCase(Locale.US).trim();
                    if (tag.equals("br") || tag.equals("br/") || tag.equals("br /")) {
                        out.append('\n');
                        i = gt + 1;
                        continue;
                    }
                }
            }

            out.append(c);
            i++;
        }
    }
}
