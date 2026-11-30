package com.gugo.guone;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.net.http.SslError;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.ArrayList;

public class MainActivity extends Activity {
    private static final String SITE = "https://gu-go.pages.dev/";
    private static final String SUPABASE = "nasraskcwgyuznaynfax.supabase.co";
    private static final String CALLBACK = "guone://auth/callback";
    private static final int BG=0xff080b0f, PANEL=0xff121922, LINE=0xff28343f, FG=0xfff5f7fa, MUTED=0xffa0b0bd, ACCENT=0xff75e0b5;
    private static final int PICK=42;
    private WebView web;
    private FrameLayout root, content;
    private LinearLayout shell, error;
    private ProgressBar progress;
    private TextView errorText;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timeout;
    private boolean failed, loading;
    private String lastSite=SITE;
    private ValueCallback<Uri[]> files;
    private View fullscreen;
    private WebChromeClient.CustomViewCallback fullscreenCallback;
    private final ArrayList<TextView> navLabels=new ArrayList<>();
    private final String[] routes={"bosh-sahifa","odamlar","yangi-post","chat","profil"};

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(PANEL);
        root=new FrameLayout(this); root.setBackgroundColor(BG); setContentView(root);
        shell=new LinearLayout(this); shell.setOrientation(LinearLayout.VERTICAL); shell.setBackgroundColor(BG); root.addView(shell,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); top.setPadding(dp(14),dp(6),dp(8),dp(6)); top.setBackgroundColor(BG);
        TextView title=label("GU ONE",23,FG); title.setTypeface(null,Typeface.BOLD); top.addView(title,new LinearLayout.LayoutParams(0,dp(43),1)); title.setOnClickListener(v->navigate("bosh-sahifa")); title.setGravity(Gravity.CENTER_VERTICAL);
        TextView refresh=topButton("↻","Yangilash"); refresh.setOnClickListener(v->reload()); top.addView(refresh,new LinearLayout.LayoutParams(dp(44),dp(42)));
        TextView bell=topButton("♢","Bildirishnomalar"); bell.setOnClickListener(v->navigate("notifications")); top.addView(bell,new LinearLayout.LayoutParams(dp(44),dp(42)));
        TextView menu=topButton("⋮","Menyu"); menu.setOnClickListener(v->showMenu(menu)); top.addView(menu,new LinearLayout.LayoutParams(dp(40),dp(42))); shell.addView(top);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setProgressTintList(android.content.res.ColorStateList.valueOf(ACCENT)); shell.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
        content=new FrameLayout(this); shell.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        web=new WebView(this); web.setBackgroundColor(BG); content.addView(web,new FrameLayout.LayoutParams(-1,-1)); configureWeb();
        error=new LinearLayout(this); error.setOrientation(LinearLayout.VERTICAL); error.setGravity(Gravity.CENTER); error.setPadding(dp(24),dp(24),dp(24),dp(24)); error.setBackgroundColor(BG);
        TextView heading=label("GU ONE",30,ACCENT); heading.setGravity(Gravity.CENTER); heading.setTypeface(null,Typeface.BOLD); error.addView(heading);
        errorText=label("",15,FG); errorText.setGravity(Gravity.CENTER); errorText.setPadding(0,dp(20),0,dp(20)); error.addView(errorText);
        TextView retry=action("Qayta yuklash"); retry.setOnClickListener(v->reload()); error.addView(retry,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView browser=action("Saytni brauzerda ochish"); browser.setOnClickListener(v->external(safeBrowserUrl())); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(48));bp.topMargin=dp(10);error.addView(browser,bp);
        content.addView(error,new FrameLayout.LayoutParams(-1,-1));error.setVisibility(View.GONE);
        LinearLayout nav=new LinearLayout(this); nav.setBackgroundColor(PANEL); nav.setGravity(Gravity.CENTER_VERTICAL); String[] icons={"⌂","⌕","＋","✉","◉"};String[] labels={"Asosiy","Qidiruv","Qo‘shish","Suhbat","Profil"};
        for(int i=0;i<routes.length;i++){final String route=routes[i];TextView item=label(icons[i]+"\n"+labels[i],12,MUTED);item.setGravity(Gravity.CENTER);item.setContentDescription(labels[i]);item.setOnClickListener(v->navigate(route));nav.addView(item,new LinearLayout.LayoutParams(0,dp(57),1));navLabels.add(item);}
        shell.addView(nav); mark("bosh-sahifa");
        if(!handleCallback(getIntent())){ if(state!=null&&web.restoreState(state)!=null){String u=web.getUrl();if(isSite(u))lastSite=u;progress.setVisibility(View.GONE);}else web.loadUrl(SITE); }
    }
    private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private TextView label(String text,float size,int color){TextView v=new TextView(this);v.setText(text);v.setTextSize(size);v.setTextColor(color);return v;}
    private TextView topButton(String s,String a){TextView t=label(s,25,FG);t.setGravity(Gravity.CENTER);t.setContentDescription(a);return t;}
    private TextView action(String s){TextView t=label(s,15,FG);t.setGravity(Gravity.CENTER);GradientDrawable d=new GradientDrawable();d.setColor(PANEL);d.setCornerRadius(dp(12));d.setStroke(dp(1),LINE);t.setBackground(d);return t;}
    private void configureWeb(){
        WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setCacheMode(WebSettings.LOAD_NO_CACHE);s.setMediaPlaybackRequiresUserGesture(true);s.setSupportMultipleWindows(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setUserAgentString(s.getUserAgentString()+" GUONE/1.0.0");
        if(Build.VERSION.SDK_INT>=26)s.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest request){if(!request.isForMainFrame())return false;return intercept(request.getUrl().toString());}
            @Override public boolean shouldOverrideUrlLoading(WebView v,String url){return intercept(url);}
            @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){if(!isSite(url)){v.stopLoading();return;}lastSite=url;failed=false;loading=true;error.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);progress.setProgress(5);if(timeout!=null)handler.removeCallbacks(timeout);timeout=()->{if(loading){web.stopLoading();fail("Sayt javob bermayapti. Internetni tekshirib qayta urinib ko‘ring.");}};handler.postDelayed(timeout,25000);}
            @Override public void onPageFinished(WebView v,String url){loading=false;if(timeout!=null)handler.removeCallbacks(timeout);if(!failed){error.setVisibility(View.GONE);progress.setVisibility(View.GONE);}if(isSite(url)){lastSite=url;mark(Uri.parse(url).getFragment());CookieManager.getInstance().flush();}}
            @Override public void doUpdateVisitedHistory(WebView v,String url,boolean reload){if(isSite(url)){lastSite=url;mark(Uri.parse(url).getFragment());}}
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())fail("Sayt ochilmadi. Internet yoki server ulanishini tekshiring.");}
            @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse e){if(r.isForMainFrame()&&e.getStatusCode()>=400)fail("Sayt xatosi: HTTP "+e.getStatusCode());}
            @Override public void onReceivedSslError(WebView v,SslErrorHandler h,SslError e){h.cancel();if(e.getUrl()!=null&&isSite(e.getUrl()))fail("Xavfsiz HTTPS ulanishi tasdiqlanmadi.");}
            @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){web=null;content.removeView(v);v.destroy();fail("Android WebView to‘xtadi. Qayta yuklash tugmasini bosing.");return true;}
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView v,int p){if(!failed)progress.setProgress(p);}
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){if(files!=null)files.onReceiveValue(null);files=cb;try{Intent i=params.createIntent();startActivityForResult(i,PICK);return true;}catch(ActivityNotFoundException ex){files=null;cb.onReceiveValue(null);return false;}}
            @Override public void onShowCustomView(View view,CustomViewCallback cb){if(fullscreen!=null){cb.onCustomViewHidden();return;}fullscreen=view;fullscreenCallback=cb;shell.setVisibility(View.GONE);root.addView(view,new FrameLayout.LayoutParams(-1,-1));getWindow().setFlags(1024,1024);}
            @Override public void onHideCustomView(){hideVideo();}
        });
        web.setDownloadListener((url,ua,disposition,mime,length)->{if(url.startsWith("https://"))external(url);else Toast.makeText(this,"Bu faylni saytning brauzer versiyasidan yuklang.",Toast.LENGTH_LONG).show();});
    }
    private boolean isSite(String url){if(url==null)return false;Uri u=Uri.parse(url);return "https".equals(u.getScheme())&&"gu-go.pages.dev".equalsIgnoreCase(u.getHost())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443);}
    private boolean intercept(String url){if(isSite(url))return false;Uri u=Uri.parse(url);
        if("https".equals(u.getScheme())&&SUPABASE.equalsIgnoreCase(u.getHost())&&"/auth/v1/authorize".equals(u.getPath())){
            if(CALLBACK.equals(u.getQueryParameter("redirect_to"))){getPreferences(0).edit().putLong("auth_pending",System.currentTimeMillis()).apply();if(!external(url))getPreferences(0).edit().remove("auth_pending").apply();}
            else new AlertDialog.Builder(this).setTitle("Google orqali kirish").setMessage("Saytda ilova uchun kirish moslashuvi hali yoqilmagan. Hozir brauzerda kirishingiz mumkin; brauzer sessiyasi ilovaga avtomatik o‘tmaydi.").setPositiveButton("Brauzerda ochish",(d,w)->external(url)).setNegativeButton("Bekor qilish",null).show();return true;}
        if("https".equals(u.getScheme())||"mailto".equals(u.getScheme())||"tel".equals(u.getScheme()))external(url);return true;
    }
    private String safeBrowserUrl(){return lastSite.contains("#guone-auth-code=")?SITE+"#kirish":lastSite;}
    private boolean external(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));return true;}catch(Exception ex){Toast.makeText(this,"Mos brauzer topilmadi",Toast.LENGTH_SHORT).show();return false;}}
    private boolean handleCallback(Intent intent){Uri u=intent==null?null:intent.getData();if(u==null||!"guone".equals(u.getScheme())||!"auth".equals(u.getHost())||!"/callback".equals(u.getPath()))return false;long pending=getPreferences(0).getLong("auth_pending",0);getPreferences(0).edit().remove("auth_pending").apply();long age=System.currentTimeMillis()-pending;String code=u.getQueryParameter("code");if(pending==0||age<0||age>900000||code==null||!code.matches("[A-Za-z0-9_~.\\-]{10,2048}")){web.loadUrl(SITE+"#kirish");Toast.makeText(this,"Kirish yakunlanmadi. Qayta urinib ko‘ring.",Toast.LENGTH_LONG).show();return true;}web.loadUrl(SITE+"#guone-auth-code="+Uri.encode(code));return true;}
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);handleCallback(intent);}
    private void navigate(String route){if(web==null){recreate();return;}boolean wasFailed=failed;error.setVisibility(View.GONE);failed=false;if(!wasFailed&&isSite(web.getUrl())){web.evaluateJavascript("location.hash="+org.json.JSONObject.quote(route)+";",null);}else web.loadUrl(SITE+"#"+route);mark(route);}
    private void mark(String route){for(int i=0;i<navLabels.size();i++)navLabels.get(i).setTextColor(routes[i].equals(route)||(route==null&&i==0)?ACCENT:MUTED);}
    private void reload(){if(web==null){recreate();return;}failed=false;error.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);if(isSite(web.getUrl())&&!web.getUrl().contains("#guone-auth-code="))web.reload();else web.loadUrl(SITE);}
    private void fail(String message){failed=true;loading=false;if(timeout!=null)handler.removeCallbacks(timeout);progress.setVisibility(View.GONE);errorText.setText(message);error.setVisibility(View.VISIBLE);}
    private void showMenu(View anchor){PopupMenu menu=new PopupMenu(this,anchor);String[] items={"Yangiliklar","Videolar","Kitoblar","Maqolalar","Kirish / ro‘yxatdan o‘tish","Admin panel (ruxsat bilan)","Admin AI (ruxsat bilan)","Saytni brauzerda ochish","Versiya 1.0.0"};for(int i=0;i<items.length;i++)menu.getMenu().add(0,i,0,items[i]);menu.setOnMenuItemClickListener(item->{switch(item.getItemId()){case 0:navigate("yangiliklar");break;case 1:navigate("videolar");break;case 2:navigate("kitoblar");break;case 3:navigate("maqolalar");break;case 4:navigate("kirish");break;case 5:openAdmin();break;case 6:navigate("ai-admin");break;case 7:external(safeBrowserUrl());break;case 8:new AlertDialog.Builder(this).setTitle("GU ONE 1.0.0").setMessage("Saytga ulangan yengil ilova. Sayt yangilanganda ↻ tugmasini bosing yoki ilovani qayta oching.").setPositiveButton("OK",null).show();break;}return true;});menu.show();}
    private void openAdmin(){navigate("profil");scrollAdmin(4);}
    private void scrollAdmin(int attempts){handler.postDelayed(()->{if(web==null||!isSite(web.getUrl())||!"profil".equals(Uri.parse(web.getUrl()).getFragment()))return;web.evaluateJavascript("(function(){var p=document.getElementById('admin-panel');if(!p)return false;p.scrollIntoView({block:'start',behavior:'smooth'});return true;})()",value->{if(!"true".equals(value)){if(attempts>1)scrollAdmin(attempts-1);else Toast.makeText(this,"Admin paneli faqat saytda admin huquqi berilgan hisobda ko‘rinadi.",Toast.LENGTH_LONG).show();}});},900);}
    private void hideVideo(){if(fullscreen==null)return;root.removeView(fullscreen);fullscreen=null;shell.setVisibility(View.VISIBLE);getWindow().clearFlags(1024);if(fullscreenCallback!=null){fullscreenCallback.onCustomViewHidden();fullscreenCallback=null;}}
    @Override public void onBackPressed(){if(fullscreen!=null){hideVideo();return;}if(error.getVisibility()==View.VISIBLE){reload();return;}if(web!=null&&web.canGoBack()){web.goBack();return;}super.onBackPressed();}
    @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==PICK&&files!=null){ValueCallback<Uri[]> cb=files;files=null;cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));}}
    @Override protected void onSaveInstanceState(Bundle out){if(web!=null)web.saveState(out);super.onSaveInstanceState(out);}
    @Override protected void onPause(){CookieManager.getInstance().flush();if(web!=null)web.onPause();super.onPause();}
    @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(files!=null){files.onReceiveValue(null);files=null;}if(web!=null){web.destroy();web=null;}super.onDestroy();}
}
