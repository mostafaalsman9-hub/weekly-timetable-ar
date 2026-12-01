package com.mostafa.timetable;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    static final String[] DEN = {"Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    static final String[] DAR = {"السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة"};
    static final String SEP = "|";
    static final String NL = String.valueOf((char) 10);
    SharedPreferences sp;
    int day;
    Spinner spin;
    EditText time, name;
    LinearLayout listBox;
    TextView empty;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Weekly Timetable", "جدول المحاضرات"));
        sp = getSharedPreferences("tt", MODE_PRIVATE);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        sv.addView(root);
        spin = new Spinner(this);
        String[] labels = new String[7];
        for (int i = 0; i < 7; i++) labels[i] = ar ? DAR[i] : DEN[i];
        spin.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        int dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        day = (dow + 0) % 7;
        spin.setSelection(day);
        spin.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { day = pos; render(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        root.addView(spin, new LinearLayout.LayoutParams(-1, -2));
        time = new EditText(this);
        time.setHint(t("Time, e.g. 09:00", "الوقت، مثلا 09:00"));
        time.setSingleLine(true);
        root.addView(time, new LinearLayout.LayoutParams(-1, -2));
        name = new EditText(this);
        name.setHint(t("Class / subject", "المحاضرة / المادة"));
        name.setSingleLine(true);
        root.addView(name, new LinearLayout.LayoutParams(-1, -2));
        Button add = new Button(this);
        add.setText(t("Add", "إضافة"));
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addItem(); } });
        root.addView(add, new LinearLayout.LayoutParams(-1, -2));
        TextView hint = new TextView(this);
        hint.setText(t("Tap an item to delete it.", "اضغط على أي عنصر لحذفه."));
        hint.setPadding(0, dp(12), 0, dp(4));
        root.addView(hint, new LinearLayout.LayoutParams(-1, -2));
        listBox = new LinearLayout(this);
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox, new LinearLayout.LayoutParams(-1, -2));
        empty = new TextView(this);
        empty.setText(t("No classes on this day.", "مفيش محاضرات في اليوم ده."));
        root.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        setContentView(sv);
        render();
    }

    List<String> load() {
        List<String> out = new ArrayList<String>();
        String raw = sp.getString("d" + day, "");
        if (raw.length() == 0) return out;
        for (String s : raw.split(NL)) if (s.length() > 0) out.add(s);
        Collections.sort(out);
        return out;
    }

    void save(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (String s : items) { if (sb.length() > 0) sb.append(NL); sb.append(s); }
        sp.edit().putString("d" + day, sb.toString()).apply();
    }

    void addItem() {
        String tm = time.getText().toString().trim().replace(SEP, " ").replace(NL, " ");
        String nm = name.getText().toString().trim().replace(SEP, " ").replace(NL, " ");
        if (nm.length() == 0) return;
        if (tm.length() == 0) tm = "--:--";
        List<String> items = load();
        items.add(tm + SEP + nm);
        Collections.sort(items);
        save(items);
        time.setText("");
        name.setText("");
        render();
    }

    void render() {
        listBox.removeAllViews();
        final List<String> items = load();
        empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        for (int i = 0; i < items.size(); i++) {
            final int idx = i;
            String it = items.get(i);
            int bar = it.indexOf(SEP);
            String[] parts = bar < 0 ? new String[]{it} : new String[]{it.substring(0, bar), it.substring(bar + 1)};
            TextView tv = new TextView(this);
            tv.setTextSize(18);
            tv.setPadding(0, dp(10), 0, dp(10));
            tv.setText(parts[0] + "   " + (parts.length > 1 ? parts[1] : ""));
            tv.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    List<String> cur = load();
                    if (idx < cur.size()) { cur.remove(idx); save(cur); }
                    render();
                }
            });
            listBox.addView(tv, new LinearLayout.LayoutParams(-1, -2));
        }
    }
}
