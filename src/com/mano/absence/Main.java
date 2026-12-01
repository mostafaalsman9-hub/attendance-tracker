package com.mano.absence;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#140E05"), CARD = Color.parseColor("#251A0A"), ACC = Color.parseColor("#FBBF24"),
            TXT = Color.parseColor("#FFF7E6"), SUB = Color.parseColor("#B9A27A"), GRN = Color.parseColor("#4ADE80"), RED = Color.parseColor("#F87171"), BAR = Color.parseColor("#3A2A10");
    SharedPreferences sp; LinearLayout body; JSONArray arr = new JSONArray();

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { arr = new JSONArray(sp.getString("c", "[]")); } catch (Exception e) { arr = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("📅 حضوري وغيابي", 28, ACC, true));
        c.addView(tv("سجّل غياب كل مادة وخليك بعيد عن الحرمان", 14, SUB, false));
        TextView add = tv("＋ مادة جديدة", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> edit()); c.addView(add, lp(14));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(6));
        setContentView(sv); render();
    }

    void save() { sp.edit().putString("c", arr.toString()).apply(); render(); }

    void bump(int i, int d) { JSONObject o = arr.optJSONObject(i); try { o.put("a", Math.max(0, o.optInt("a") + d)); } catch (Exception e) {} save(); }

    void render() {
        body.removeAllViews();
        if (arr.length() == 0) { body.addView(tv("أضف مادة وحدد أقصى عدد غيابات مسموح (مثلاً 6). كل مرة تغيب اضغط +١ وهتشوف الباقي لك.", 14, SUB, false), lp(10)); return; }
        for (int i = 0; i < arr.length(); i++) {
            final int idx = i; JSONObject o = arr.optJSONObject(i); if (o == null) continue;
            int a = o.optInt("a"), mx = Math.max(1, o.optInt("m"));
            int left = mx - a; int col = left < 0 ? RED : left <= 1 ? RED : left <= 2 ? ACC : GRN;
            String st = left < 0 ? "⛔ تجاوزت الحد بـ " + (-left) + " (خطر حرمان)" : left == 0 ? "⚠️ وصلت للحد، أي غياب تاني هيحرمك" : left <= 2 ? "⚠️ باقي لك " + left + " فقط" : "✅ باقي لك " + left;
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 14));
            c.addView(tv(o.optString("n"), 18, TXT, true));
            c.addView(tv("الغياب " + a + " من " + mx, 13, SUB, false), lp(2));
            LinearLayout bar = new LinearLayout(this); bar.setBackground(bg(BAR, 6));
            View fill = new View(this); fill.setBackground(bg(col, 6));
            bar.addView(fill, new LinearLayout.LayoutParams(0, dp(10), Math.min(a, mx)));
            bar.addView(new View(this), new LinearLayout.LayoutParams(0, dp(10), Math.max(0, mx - a)));
            c.addView(bar, lp(8));
            c.addView(tv(st, 15, col, true), lp(8));
            LinearLayout r = new LinearLayout(this); r.setGravity(Gravity.CENTER_VERTICAL);
            TextView p = tv("＋١ غياب", 14, Color.BLACK, true); p.setPadding(dp(16), dp(9), dp(16), dp(9)); p.setBackground(bg(col, 10)); p.setOnClickListener(v -> bump(idx, 1));
            TextView m = tv("−١", 14, TXT, true); m.setPadding(dp(16), dp(9), dp(16), dp(9)); m.setBackground(bg(BAR, 10)); m.setOnClickListener(v -> bump(idx, -1));
            r.addView(p); LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-2, -2); mp.setMarginStart(dp(8)); r.addView(m, mp);
            View sp0 = new View(this); r.addView(sp0, new LinearLayout.LayoutParams(0, 1, 1));
            TextView del = tv("حذف", 13, RED, true); del.setOnClickListener(v -> new AlertDialog.Builder(this).setMessage("حذف المادة؟").setPositiveButton("حذف", (x, y) -> { arr.remove(idx); save(); }).setNegativeButton("إلغاء", null).show());
            r.addView(del); c.addView(r, lp(10));
            body.addView(c, lp(10));
        }
        body.addView(tv("الحد المسموح بيختلف من كلية لكلية، اكتبه حسب لائحتك. التطبيق للتتبع فقط.", 11, SUB, false), lp(14));
    }

    void edit() {
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        final EditText n = new EditText(this); n.setHint("اسم المادة"); f.addView(n);
        final EditText m = new EditText(this); m.setHint("أقصى عدد غيابات مسموح"); m.setInputType(InputType.TYPE_CLASS_NUMBER); f.addView(m);
        final EditText a = new EditText(this); a.setHint("غيابك الحالي (اختياري)"); a.setInputType(InputType.TYPE_CLASS_NUMBER); f.addView(a);
        new AlertDialog.Builder(this).setTitle("مادة جديدة").setView(f).setPositiveButton("حفظ", (x, y) -> {
            try {
                int mv = Integer.parseInt(m.getText().toString().trim()); if (mv <= 0) throw new Exception();
                String as = a.getText().toString().trim(); int av = as.isEmpty() ? 0 : Integer.parseInt(as);
                String nm = n.getText().toString().trim(); if (nm.isEmpty()) nm = "مادة";
                JSONObject j = new JSONObject(); j.put("n", nm); j.put("m", mv); j.put("a", av); arr.put(j); save();
            } catch (Exception ex) { Toast.makeText(this, "اكتب الحد المسموح كرقم أكبر من صفر", Toast.LENGTH_SHORT).show(); }
        }).setNegativeButton("إلغاء", null).show();
    }
}
