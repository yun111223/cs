package com.yun.xi;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * 云汐云科技 · QQ 互联 自定义分享卡片 演示页
 */
public class MainActivity extends Activity {

    private EditText etTitle, etSummary, etUrl, etImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView tv = new TextView(this);
        tv.setText("QQ 互联 · 自定义分享卡片");
        tv.setTextSize(18);
        root.addView(tv);

        etTitle = addField(root, "标题", "云汐云科技");
        etSummary = addField(root, "摘要", "来自云汐云科技的分享");
        etUrl = addField(root, "链接", "https://www.qq.com");
        etImage = addField(root, "图片 URL", "");

        Button btnQq = new Button(this);
        btnQq.setText("分享到 QQ（卡片）");
        btnQq.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QqShare.shareWeb(MainActivity.this, text(etTitle), text(etSummary), text(etUrl), text(etImage));
            }
        });
        root.addView(btnQq);

        Button btnSdk = new Button(this);
        btnSdk.setText("分享到 QQ（SDK 方式）");
        btnSdk.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QqShare.shareSdk(MainActivity.this, text(etTitle), text(etSummary), text(etUrl), text(etImage));
            }
        });
        root.addView(btnSdk);

        Button btnQzone = new Button(this);
        btnQzone.setText("分享到 QQ 空间");
        btnQzone.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                QqShare.shareQzone(MainActivity.this, text(etTitle), text(etSummary), text(etUrl), text(etImage));
            }
        });
        root.addView(btnQzone);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private EditText addField(LinearLayout parent, String label, String value) {
        TextView tv = new TextView(this);
        tv.setText(label);
        parent.addView(tv);
        EditText et = new EditText(this);
        et.setText(value);
        et.setSingleLine(true);
        parent.addView(et);
        return et;
    }

    private static String text(EditText e) {
        return e.getText().toString().trim();
    }
}
