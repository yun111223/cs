package com.yun.xi;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URLEncoder;

/**
 * QQ 互联 · 自定义分享卡片
 *
 * AppID: 102818789
 * 注意：AppKey 只用于服务端，不要写进 App。
 *
 * 两种分享方式：
 *   1) shareWeb()：走 QQ 互联官方网页分享组件，不需要 SDK，直接能出「标题+摘要+图片+链接」卡片
 *   2) shareSdk()：走 QQ 互联官方 Android SDK（需把 open_sdk*.jar 放进 app/libs/，反射调用）
 */
public final class QqShare {

    public static final String APP_ID = "102818789";
    public static final String APP_NAME = "云汐云科技";

    private QqShare() {
    }

    /** 网页版分享（默认）：QQ 互联官方分享组件，生成自定义卡片 */
    public static void shareWeb(Activity a, String title, String summary, String url, String imageUrl) {
        try {
            String u = "https://connect.qq.com/widget/shareqq/index.html"
                    + "?url=" + enc(url)
                    + "&title=" + enc(title)
                    + "&summary=" + enc(summary)
                    + "&pics=" + enc(imageUrl)
                    + "&sharesource=" + APP_ID;
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
        } catch (Throwable t) {
            Toast.makeText(a, "分享失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /** QQ 空间 网页分享 */
    public static void shareQzone(Activity a, String title, String summary, String url, String imageUrl) {
        try {
            String u = "https://sns.qzone.qq.com/cgi-bin/qzshare/cgi_qzshare_onekey"
                    + "?url=" + enc(url)
                    + "&title=" + enc(title)
                    + "&summary=" + enc(summary)
                    + "&pics=" + enc(imageUrl);
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u)));
        } catch (Throwable t) {
            Toast.makeText(a, "分享失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 官方 Android SDK 的「QQ 分享」：QQShare.SHARE_TO_QQ_TYPE_DEFAULT（结构化卡片）
     * 需要 app/libs/open_sdk*.jar —— 没放的话自动退回 shareWeb()
     */
    public static void shareSdk(Activity a, String title, String summary, String url, String imageUrl) {
        try {
            Class<?> tencentClass = Class.forName("com.tencent.tauth.Tencent");
            Object tencent = tencentClass
                    .getMethod("createInstance", String.class, android.content.Context.class)
                    .invoke(null, APP_ID, a.getApplicationContext());

            Bundle p = new Bundle();
            p.putInt("req_type", 1);              // QQShare.SHARE_TO_QQ_TYPE_DEFAULT = 1
            p.putString("title", title);           // QQShare.SHARE_TO_QQ_TITLE
            p.putString("summary", summary);       // QQShare.SHARE_TO_QQ_SUMMARY
            p.putString("targetUrl", url);         // QQShare.SHARE_TO_QQ_TARGET_URL
            p.putString("imageUrl", imageUrl);     // QQShare.SHARE_TO_QQ_IMAGE_URL
            p.putString("appName", APP_NAME);      // QQShare.SHARE_TO_QQ_APP_NAME

            final Activity act = a;
            Class<?> listenerClass = Class.forName("com.tencent.tauth.IUiListener");
            Object listener = Proxy.newProxyInstance(
                    listenerClass.getClassLoader(),
                    new Class<?>[]{listenerClass},
                    new InvocationHandler() {
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String n = method.getName();
                            if ("onComplete".equals(n)) {
                                Toast.makeText(act, "分享成功", Toast.LENGTH_SHORT).show();
                            } else if ("onError".equals(n)) {
                                Toast.makeText(act, "分享失败", Toast.LENGTH_SHORT).show();
                            } else if ("onCancel".equals(n)) {
                                Toast.makeText(act, "已取消分享", Toast.LENGTH_SHORT).show();
                            }
                            return null;
                        }
                    });

            tencentClass.getMethod("shareToQQ", Activity.class, Bundle.class, listenerClass)
                    .invoke(tencent, a, p, listener);
        } catch (ClassNotFoundException e) {
            // 没放 SDK jar → 用网页版分享
            shareWeb(a, title, summary, url, imageUrl);
        } catch (Throwable t) {
            Toast.makeText(a, "SDK 分享失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            shareWeb(a, title, summary, url, imageUrl);
        }
    }

    private static String enc(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }
}
