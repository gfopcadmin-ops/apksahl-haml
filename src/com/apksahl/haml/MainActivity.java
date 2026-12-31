package com.apksahl.haml;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

import java.util.Calendar;

/** حاسبة الحمل — APKSahl. موعد الولادة المتوقع من أول يوم لآخر دورة، عمر الحمل، الثلث، والمتبقي. */
public class MainActivity extends Activity {
    private Ui u;
    private EditText d, m, y, cyc;
    private TextView big, sub, hint, pct, bar;
    private LinearLayout out, res;
    private final TextView[] vals = new TextView[5];
    private static final String[] WD = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    private static final String[] GM = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        int c1 = 0xFF9C4A6E, c2 = 0xFFD9789E;
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "حاسبة الحمل", "موعد الولادة المتوقع، وأسبوع الحمل الحالي، والثلث الذي أنت فيه — من تاريخ أول يوم لآخر دورة.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        card.addView(u.tv("أول يوم من آخر دورة شهرية", 16, u.ink, true));
        LinearLayout row = u.row();
        row.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        d = u.input("اليوم", true); m = u.input("الشهر", true); y = u.input("السنة", true);
        LinearLayout.LayoutParams p1 = u.weight(1f); p1.setMarginEnd(u.dp(8));
        LinearLayout.LayoutParams p2 = u.weight(1f); p2.setMarginEnd(u.dp(8));
        row.addView(d, p2); row.addView(m, p2); row.addView(y, u.weight(1.3f));
        card.addView(row, u.match(12));
        card.addView(u.tv("طول الدورة الشهرية (يوم) — اتركه 28 إن لم تعرفي", 13, u.muted, false), u.match(12));
        cyc = u.input("28", true);
        card.addView(cyc, u.match(6));
        hint = u.tv("مثال: 10 / 5 / 2026", 12.5f, u.muted, false);
        card.addView(hint, u.match(8));
        TextView btn = u.button("احسب موعد الولادة", c1, c2);
        card.addView(btn);
        body.addView(card);

        out = u.col();
        out.setBackground(u.rd(0xFF3A1F2E, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(View.GONE);
        out.addView(u.tv("موعد الولادة المتوقع", 13, 0xFFF3B8CE, true));
        big = u.tv("", 24, 0xFFFFFFFF, true);
        out.addView(big, u.match(4));
        sub = u.tv("", 13.5f, 0xFFF6D58E, true);
        out.addView(sub, u.match(6));
        // شريط تقدم الحمل
        LinearLayout track = u.row();
        track.setBackground(u.rd(0xFF5A3547, 6));
        track.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        LinearLayout.LayoutParams tlp = u.match(14); tlp.topMargin = u.dp(12);
        out.addView(track, tlp);
        bar = new TextView(this);
        bar.setBackground(u.grad(c1, c2, 6));
        bar.setLayoutParams(new LinearLayout.LayoutParams(0, u.dp(10)));
        track.addView(bar);
        pct = u.tv("", 12.5f, 0xFFF3D9E4, false);
        out.addView(pct, u.match(6));
        body.addView(out);

        res = u.card();
        res.addView(u.tv("تفاصيل الحمل", 16, u.ink, true));
        res.addView(u.divider());
        String[] keys = {"عمر الحمل الآن", "الثلث الحالي", "الأيام المتبقية", "بداية الثلث الثاني", "بداية الثلث الثالث"};
        for (int i = 0; i < keys.length; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            r.addView(u.tv(keys[i], 13.5f, u.muted, false), u.weight(1f));
            vals[i] = u.tv("—", 14, u.ink, true);
            r.addView(vals[i]);
            res.addView(r);
        }
        res.addView(u.tv("ملاحظة: هذه الحاسبة تقديرية، والثلث الأول 1–13 أسبوعاً والثاني 14–26 والثالث من 27 حتى الولادة. راجعي طبيبتك دائماً.", 12, u.muted, false), u.match(10));
        res.setVisibility(View.GONE);
        body.addView(res);

        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private static String fd(Calendar c) {
        return WD[c.get(Calendar.DAY_OF_WEEK) - 1] + " " + c.get(Calendar.DAY_OF_MONTH) + " " + GM[c.get(Calendar.MONTH)] + " " + c.get(Calendar.YEAR);
    }
    private static Calendar midnight(Calendar x) {
        Calendar c = (Calendar) x.clone();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c;
    }
    private long daysBetween(Calendar a, Calendar b) {
        return Math.round((midnight(b).getTimeInMillis() - midnight(a).getTimeInMillis()) / 86400000.0);
    }

    private void calc() {
        double dd = Ui.parse(d.getText().toString()), mm = Ui.parse(m.getText().toString()), yy = Ui.parse(y.getText().toString());
        double cc = cyc.getText().toString().trim().isEmpty() ? 28 : Ui.parse(cyc.getText().toString());
        if (Double.isNaN(dd) || Double.isNaN(mm) || Double.isNaN(yy) || Double.isNaN(cc)) { hint.setText("أدخل تاريخ أول يوم من آخر دورة بالأرقام."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        if (cc < 20 || cc > 45) { hint.setText("طول الدورة عادة بين 20 و45 يوماً."); hint.setTextColor(u.bad); return; }
        Calendar lmp = Calendar.getInstance();
        lmp.setLenient(false);
        try { lmp.set((int) yy, (int) mm - 1, (int) dd); lmp.getTimeInMillis(); } catch (Exception e) { hint.setText("التاريخ غير صحيح. مثال: 10 / 5 / 2026"); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        Calendar now = midnight(Calendar.getInstance());
        long since = daysBetween(lmp, now);
        if (since < 0) { hint.setText("تاريخ آخر دورة لا يمكن أن يكون في المستقبل."); hint.setTextColor(u.bad); out.setVisibility(View.GONE); res.setVisibility(View.GONE); return; }
        if (since > 300) { hint.setText("هذا التاريخ قديم جداً ليُحسب حمل حالي؛ تأكدي من السنة."); hint.setTextColor(u.bad); return; }
        hint.setText("مثال: 10 / 5 / 2026"); hint.setTextColor(u.muted);
        int adj = (int) Math.round(cc) - 28;
        Calendar due = (Calendar) lmp.clone();
        due.add(Calendar.DAY_OF_MONTH, 280 + adj);
        Calendar t2 = (Calendar) lmp.clone(); t2.add(Calendar.DAY_OF_MONTH, 14 * 7 + adj);
        Calendar t3 = (Calendar) lmp.clone(); t3.add(Calendar.DAY_OF_MONTH, 27 * 7 + adj);

        int w = (int) (since / 7), dy = (int) (since % 7);
        String tri;
        if (since < 14 * 7 + adj) tri = "الثلث الأول"; else if (since < 27 * 7 + adj) tri = "الثلث الثاني"; else tri = "الثلث الثالث";
        long left = daysBetween(now, due);
        int prog = (int) Math.max(0, Math.min(100, Math.round(since * 100.0 / 280.0)));
        big.setText(fd(due));
        sub.setText("أنت في الأسبوع " + (w + 1) + " — " + tri);
        bar.setLayoutParams(new LinearLayout.LayoutParams(0, u.dp(10), Math.max(prog, 2)));
        pct.setText("اكتمل " + prog + "% من الحمل (280 يوماً)");
        vals[0].setText(w + " أسبوعاً و" + dy + " يوماً");
        vals[1].setText(tri);
        vals[2].setText((left <= 0 ? "حان موعد الولادة — " + Math.abs(left) + " يوماً بعد الموعد" : left + " يوماً"));
        vals[3].setText(fd(t2));
        vals[4].setText(fd(t3));
        out.setVisibility(View.VISIBLE); res.setVisibility(View.VISIBLE);
    }
}
