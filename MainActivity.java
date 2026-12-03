package com.example.universalexamcalculator;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.View;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout subjects;
    TextView result;
    int count = 0;
    final int pad = 16;

    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(22), dp(18), dp(28));
        root.setBackgroundColor(Color.rgb(246,248,252));
        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("Universal Exam Calculator");
        title.setTextSize(24); title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.rgb(25,45,80));
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Any Board • Custom Theory + Practical / Internal Marks");
        sub.setTextSize(13); sub.setTextColor(Color.DKGRAY);
        sub.setPadding(0, dp(5), 0, dp(16)); root.addView(sub);

        subjects = new LinearLayout(this);
        subjects.setOrientation(LinearLayout.VERTICAL);
        root.addView(subjects);
        addSubject("Hindi");

        Button add = new Button(this); add.setText("+ Add Subject");
        root.addView(add);
        add.setOnClickListener(v -> addSubject(""));

        Button calc = new Button(this); calc.setText("Calculate Result");
        root.addView(calc);
        result = new TextView(this);
        result.setTextSize(17); result.setTextColor(Color.rgb(25,45,80));
        result.setPadding(0, dp(16), 0, dp(10)); root.addView(result);
        calc.setOnClickListener(v -> calculate());
    }

    void addSubject(String name) {
        count++;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.bottomMargin = dp(12); subjects.addView(card, cp);

        TextView heading = new TextView(this);
        heading.setText("Subject " + count); heading.setTextSize(16);
        heading.setTypeface(null, Typeface.BOLD); heading.setTextColor(Color.BLACK);
        card.addView(heading);

        EditText subject = field("Subject name", name, false); card.addView(subject);
        LinearLayout row1 = new LinearLayout(this); row1.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(row1);
        EditText theoryMax = field("Theory full marks", "80", true);
        EditText theoryGot = field("Theory obtained", "", true);
        row1.addView(theoryMax, weight()); row1.addView(theoryGot, weight());

        LinearLayout row2 = new LinearLayout(this); row2.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(row2);
        EditText extraMax = field("Practical/Internal max", "20", true);
        EditText extraGot = field("Practical/Internal got", "", true);
        row2.addView(extraMax, weight()); row2.addView(extraGot, weight());

        Button remove = new Button(this); remove.setText("Remove subject");
        card.addView(remove);
        remove.setOnClickListener(v -> { subjects.removeView(card); });
        card.setTag(new EditText[]{subject, theoryMax, theoryGot, extraMax, extraGot});
    }

    LinearLayout.LayoutParams weight() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(54), 1);
        p.setMargins(dp(3), dp(3), dp(3), dp(3)); return p;
    }

    EditText field(String hint, String value, boolean numeric) {
        EditText e = new EditText(this);
        e.setSingleLine(true); e.setTextSize(13); e.setHint(hint);
        if (value != null && !value.isEmpty()) e.setText(value);
        if (numeric) e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        return e;
    }

    double number(EditText e) {
        String s = e.getText().toString().trim();
        if (s.isEmpty()) return 0;
        return Double.parseDouble(s);
    }

    void calculate() {
        double gotTotal = 0, maxTotal = 0;
        StringBuilder report = new StringBuilder("RESULT\n\n");
        int passed = 0, totalSubjects = 0;
        for (int i=0; i<subjects.getChildCount(); i++) {
            View v = subjects.getChildAt(i);
            if (!(v instanceof LinearLayout)) continue;
            Object tag = v.getTag();
            if (!(tag instanceof EditText[])) continue;
            EditText[] f = (EditText[]) tag;
            try {
                String name = f[0].getText().toString().trim();
                if (name.isEmpty()) name = "Subject " + (totalSubjects+1);
                double tm=number(f[1]), tg=number(f[2]), pm=number(f[3]), pg=number(f[4]);
                if (tm < 0 || pm < 0 || tg < 0 || pg < 0 || tm+pm <= 0 || tg>tm || pg>pm) {
                    result.setText("Please check marks. Obtained marks must not exceed full marks.");
                    return;
                }
                double got=tg+pg, max=tm+pm, pct=got*100/max;
                gotTotal += got; maxTotal += max; totalSubjects++;
                boolean pass = pct >= 33;
                if (pass) passed++;
                report.append(name).append(": ").append(fmt(got)).append("/")
                    .append(fmt(max)).append("  (").append(String.format(Locale.US,"%.2f",pct))
                    .append("%) - ").append(pass ? "Pass" : "Needs improvement").append("\n");
            } catch (Exception ex) {
                result.setText("Please enter valid numbers in all marks fields.");
                return;
            }
        }
        if (totalSubjects == 0 || maxTotal == 0) {
            result.setText("Add at least one subject and enter marks.");
            return;
        }
        double pct=gotTotal*100/maxTotal;
        String grade = pct>=90?"A+":pct>=80?"A":pct>=70?"B+":pct>=60?"B":pct>=50?"C":pct>=33?"D":"E";
        report.append("\nTOTAL: ").append(fmt(gotTotal)).append("/").append(fmt(maxTotal));
        report.append("\nOVERALL PERCENTAGE: ").append(String.format(Locale.US,"%.2f",pct)).append("%");
        report.append("\nGRADE: ").append(grade);
        report.append("\nSUBJECTS PASSED: ").append(passed).append("/").append(totalSubjects);
        report.append("\n\nNote: Pass mark (33%) and grade ranges are editable board-independent estimates, not official board rules.");
        result.setText(report.toString());
    }

    String fmt(double n) { return n == Math.floor(n) ? String.valueOf((int)n) : String.format(Locale.US,"%.2f",n); }
}
