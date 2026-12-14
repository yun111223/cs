package com.yun.xi;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

/**
 * 云汐云科技 —— 空白骨架
 *
 * 现在打开就是一张空白页，什么功能都没有。
 * 以后要加界面，把下面 setContentView(...) 换成你自己的布局/页面即可。
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ===== 空白页 =====
        setContentView(new View(this));

        // 想快速验证能跑，可以临时换成：
        // TextView t = new TextView(this);
        // t.setText("云汐云科技");
        // setContentView(t);
    }
}
