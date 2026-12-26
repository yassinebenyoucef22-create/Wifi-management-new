package com.example.wifispeedmanager;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;
import android.text.InputType;
import java.util.*;

public class MainActivity extends Activity {
    EditText[] names = new EditText[5], downloads = new EditText[5], uploads = new EditText[5], macs = new EditText[5];
    EditText router;
    TextView total;
    SharedPreferences prefs;

    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density); }
    TextView label(String s, int size) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(Color.rgb(30,40,55)); return t;
    }
    EditText field(String hint, String value, int type) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setText(value);
        e.setHint(hint); e.setTextSize(15); e.setInputType(type);
        e.setPadding(dp(10), dp(4), dp(10), dp(4)); return e;
    }
    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(8), dp(16), dp(8)); return l;
    }
    void addField(LinearLayout parent, String caption, EditText e) {
        parent.addView(label(caption, 12));
        parent.addView(e, new LinearLayout.LayoutParams(-1, dp(48)));
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = vertical(); root.setBackgroundColor(Color.rgb(245,247,250));
        scroll.addView(root);
        TextView title = label("WiFi Speed Manager", 25); title.setGravity(Gravity.CENTER);
        title.setTextColor(Color.rgb(20,65,120)); title.setPadding(0,dp(18),0,dp(4)); root.addView(title);
        TextView subtitle = label("D-Link DSL-2730U V2 • 5 devices", 14); subtitle.setGravity(Gravity.CENTER); root.addView(subtitle);
        root.addView(label("Router address", 14));
        router = field("192.168.1.1", prefs.getString("router","192.168.1.1"), InputType.TYPE_CLASS_TEXT);
        root.addView(router, new LinearLayout.LayoutParams(-1,dp(48)));
        for (int i=0;i<5;i++) {
            LinearLayout card = vertical(); card.setBackgroundColor(Color.WHITE);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1,-2); cp.setMargins(0,dp(8),0,dp(4));
            root.addView(card,cp);
            TextView h=label("DEVICE "+(i+1),17); h.setTextColor(Color.rgb(20,90,150)); card.addView(h);
            names[i]=field("Device name",prefs.getString("name"+i,"Device "+(i+1)),InputType.TYPE_CLASS_TEXT);
            macs[i]=field("MAC address (optional)",prefs.getString("mac"+i,""),InputType.TYPE_CLASS_TEXT);
            downloads[i]=field("Download limit (Mbps)",prefs.getString("down"+i,"0"),InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
            uploads[i]=field("Upload limit (Mbps)",prefs.getString("up"+i,"0"),InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
            addField(card,"Name",names[i]); addField(card,"MAC address",macs[i]);
            addField(card,"Download limit (Mbps)",downloads[i]); addField(card,"Upload limit (Mbps)",uploads[i]);
        }
        total=label("Total download allocation: 0 / 20 Mbps",16);
        total.setPadding(0,dp(14),0,dp(8)); root.addView(total);
        Button save=new Button(this); save.setText("SAVE CONFIGURATION"); root.addView(save);
        TextView note=label("Note: This first build saves your five-device settings on this phone. It does not yet apply Mbps limits to the router. Your firmware's QoS page currently shows priority rules; direct speed limiting is not confirmed.",13);
        note.setPadding(dp(4),dp(12),dp(4),dp(24)); root.addView(note);
        save.setOnClickListener(v -> {
            SharedPreferences.Editor ed=prefs.edit(); ed.putString("router",router.getText().toString());
            double sum=0;
            for(int i=0;i<5;i++){
                ed.putString("name"+i,names[i].getText().toString());
                ed.putString("mac"+i,macs[i].getText().toString());
                ed.putString("down"+i,downloads[i].getText().toString());
                ed.putString("up"+i,uploads[i].getText().toString());
                try { sum+=Double.parseDouble(downloads[i].getText().toString()); } catch(Exception ignored) {}
            }
            ed.apply();
            total.setText(String.format(Locale.US,"Total download allocation: %.2f / 20 Mbps",sum));
            Toast.makeText(this,"Configuration saved on this phone",Toast.LENGTH_LONG).show();
        });
        setContentView(scroll);
    }
}
