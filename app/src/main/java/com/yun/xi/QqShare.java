package com.yun.xi;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Toast;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * QQ 互联 · 自定义分享卡片（全部走 QQ 官方 SDK）
 *
 * AppID: 102818789
 * 注意：AppKey 只用于服务端，不要写进 App。
 */
public final class QqShare {

    public static final String APP_ID = "102818789";
    public static final String APP_NAME = "云汐云科技";

    private QqShare() {
    }

    /**
     * QQ 分享：QQShare.SHARE_TO_QQ_TYPE_DEFAULT → 结构化卡片（标题/摘要/图片/链接）
     * 需要 app/libs/open_sdk*.jar
     */
    public static void shareSdk(Activity a, String title, String summary, String url, String imageUrl) {
        if (!isHttp(url)) {
            Toast.makeText(a, "链接必须 http:// 或 https:// 开头（不能是 yunxi:// 这种）", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            Class<?> tencentClass = Class.forName("com.tencent.tauth.Tencent");
            // QQ SDK 隐私合规接口：用户同意后设为 true（不调用可能直接报错）
            try {
                tencentClass.getMethod("setIsPermissionGranted", boolean.class).invoke(null, true);
            } catch (Throwable ignore) {
            }
            Object tencent = tencentClass
                    .getMethod("createInstance", String.class, android.content.Context.class)
                    .invoke(null, APP_ID, a.getApplicationContext());

            Bundle p = new Bundle();
            p.putInt("req_type", 1);          // QQShare.SHARE_TO_QQ_TYPE_DEFAULT = 1
            p.putString("title", title);       // QQShare.SHARE_TO_QQ_TITLE
            p.putString("summary", summary);   // QQShare.SHARE_TO_QQ_SUMMARY
            p.putString("targetUrl", url);     // QQShare.SHARE_TO_QQ_TARGET_URL
            p.putString("imageUrl", imageUrl); // QQShare.SHARE_TO_QQ_IMAGE_URL
            p.putString("appName", APP_NAME);  // QQShare.SHARE_TO_QQ_APP_NAME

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
                                String detail = "";
                                if (args != null && args.length > 0 && args[0] != null) {
                                    Object e = args[0];
                                    try {
                                        detail = " code=" + e.getClass().getField("errorCode").getInt(e)
                                                + " msg=" + e.getClass().getField("errorMessage").get(e)
                                                + " detail=" + e.getClass().getField("errorDetail").get(e);
                                    } catch (Throwable t2) {
                                        detail = String.valueOf(e);
                                    }
                                }
                                Toast.makeText(act, "分享失败:" + detail, Toast.LENGTH_LONG).show();
                            } else if ("onCancel".equals(n)) {
                                Toast.makeText(act, "已取消分享", Toast.LENGTH_SHORT).show();
                            }
                            return null;
                        }
                    });

            tencentClass.getMethod("shareToQQ", Activity.class, Bundle.class, listenerClass)
                    .invoke(tencent, a, p, listener);
        } catch (ClassNotFoundException e) {
            Toast.makeText(a, "找不到 QQ SDK（app/libs 里缺 open_sdk jar）", Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            Toast.makeText(a, "SDK 分享异常: " + t, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * QQ 音乐卡片：QQShare.SHARE_TO_QQ_TYPE_AUDIO = 2，多传一个 audioUrl（音频直链）
     */
    public static void shareMusicSdk(Activity a, String title, String summary, String url, String imageUrl, String audioUrl) {
        if (!isHttp(url)) {
            Toast.makeText(a, "链接必须 http:// 或 https:// 开头", Toast.LENGTH_LONG).show();
            return;
        }
        if (!isHttp(audioUrl)) {
            Toast.makeText(a, "音频 URL 必须 http:// 或 https:// 开头", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            Class<?> tencentClass = Class.forName("com.tencent.tauth.Tencent");
            try {
                tencentClass.getMethod("setIsPermissionGranted", boolean.class).invoke(null, true);
            } catch (Throwable ignore) {
            }
            Object tencent = tencentClass
                    .getMethod("createInstance", String.class, android.content.Context.class)
                    .invoke(null, APP_ID, a.getApplicationContext());

            Bundle p = new Bundle();
            p.putInt("req_type", 2);         // QQShare.SHARE_TO_QQ_TYPE_AUDIO = 2
            p.putString("title", title);
            p.putString("summary", summary);
            p.putString("targetUrl", url);
            p.putString("imageUrl", imageUrl);
            p.putString("audio_url", audioUrl); // QQShare.SHARE_TO_QQ_AUDIO_URL
            p.putString("appName", APP_NAME);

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
                                Toast.makeText(act, "分享失败: " + (args != null && args.length > 0 ? args[0] : ""), Toast.LENGTH_LONG).show();
                            } else if ("onCancel".equals(n)) {
                                Toast.makeText(act, "已取消分享", Toast.LENGTH_SHORT).show();
                            }
                            return null;
                        }
                    });

            tencentClass.getMethod("shareToQQ", Activity.class, Bundle.class, listenerClass)
                    .invoke(tencent, a, p, listener);
        } catch (Throwable t) {
            Toast.makeText(a, "SDK 分享异常: " + t, Toast.LENGTH_LONG).show();
        }
    }

    private static boolean isHttp(String s) {
        return s != null && (s.startsWith("http://") || s.startsWith("https://"));
    }

    /** QQ 空间分享：QzoneShare（结构化图文） */    /** QQ 空间分享：QzoneShare（结构化图文） */
    public static void shareQzoneSdk(Activity a, String title, String summary, String url, String imageUrl) {
        try {
            Class<?> tencentClass = Class.forName("com.tencent.tauth.Tencent");
            Object tencent = tencentClass
                    .getMethod("createInstance", String.class, android.content.Context.class)
                    .invoke(null, APP_ID, a.getApplicationContext());

            Bundle p = new Bundle();
            p.putInt("req_type", 1);  // QzoneShare.SHARE_TO_QZONE_TYPE_IMAGE_TEXT = 1
            p.putString("title", title);
            p.putString("summary", summary);
            p.putString("targetUrl", url);
            java.util.ArrayList<String> imgs = new java.util.ArrayList<String>();
            if (imageUrl != null && imageUrl.length() > 0) {
                imgs.add(imageUrl);
            }
            p.putStringArrayList("imageUrl", imgs);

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
                                Toast.makeText(act, "分享失败: " + (args != null && args.length > 0 ? args[0] : ""), Toast.LENGTH_LONG).show();
                            } else if ("onCancel".equals(n)) {
                                Toast.makeText(act, "已取消分享", Toast.LENGTH_SHORT).show();
                            }
                            return null;
                        }
                    });

            tencentClass.getMethod("shareToQzone", Activity.class, Bundle.class, listenerClass)
                    .invoke(tencent, a, p, listener);
        } catch (Throwable t) {
            Toast.makeText(a, "QQ空间分享异常: " + t, Toast.LENGTH_LONG).show();
        }
    }
}
