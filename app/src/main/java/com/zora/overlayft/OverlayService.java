package com.zora.overlayft;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {
  WindowManager wm; View panel; WindowManager.LayoutParams lp;
  int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
  @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
  @Override public int onStartCommand(Intent i,int flags,int id){
    createChannel();Notification n=new Notification.Builder(this,"zora_overlay").setContentTitle("ZORA FT CS OVERLAY").setContentText("Floating overlay aktif").setSmallIcon(android.R.drawable.ic_menu_view).build();startForeground(41,n);
    if(panel!=null){wm.removeView(panel);panel=null;}
    FrameLayout canvas=new FrameLayout(this);canvas.setPadding(dp(8),dp(7),dp(8),dp(7));GradientDrawable bg=new GradientDrawable();bg.setColor(0xe8171a20);bg.setCornerRadius(dp(10));canvas.setBackground(bg);
    LinearLayout stack=new LinearLayout(this);stack.setOrientation(LinearLayout.VERTICAL);canvas.addView(stack,new FrameLayout.LayoutParams(dp(340),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
    TextView t=new TextView(this);t.setText(i.getStringExtra("title"));t.setTextColor(Color.WHITE);t.setTextSize(16);t.setTypeface(null,1);t.setGravity(Gravity.CENTER);t.setPadding(dp(12),dp(8),dp(12),dp(8));t.setBackgroundColor(i.getIntExtra("color",0xffe52d3b));stack.addView(t,new LinearLayout.LayoutParams(-1,-2));
    TextView names=new TextView(this);names.setText(i.getStringExtra("left")+"     VS     "+i.getStringExtra("right"));names.setTextColor(Color.WHITE);names.setTextSize(13);names.setGravity(Gravity.CENTER);names.setPadding(dp(8),dp(8),dp(8),dp(8));stack.addView(names);
    LinearLayout images=new LinearLayout(this);images.setGravity(Gravity.CENTER);images.setOrientation(LinearLayout.HORIZONTAL);stack.addView(images);
    addImage(images,i.getStringExtra("face"),"FACE CAM");addImage(images,i.getStringExtra("qr"),"QRIS");addImage(images,i.getStringExtra("sponsor"),"SPONSOR");
    panel=canvas;int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
    lp=new WindowManager.LayoutParams(-2,-2,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;lp.y=dp(70);
    canvas.setOnTouchListener(new View.OnTouchListener(){int x,y;float sx,sy;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0){x=lp.x;y=lp.y;sx=e.getRawX();sy=e.getRawY();return true;}if(e.getAction()==2){lp.x=x+(int)(e.getRawX()-sx);lp.y=y+(int)(e.getRawY()-sy);wm.updateViewLayout(panel,lp);return true;}return true;}});
    wm.addView(panel,lp);return START_NOT_STICKY;
  }
  void addImage(LinearLayout row,String value,String fallback){if(value==null||value.isEmpty())return;try{ImageView v=new ImageView(this);v.setImageURI(Uri.parse(value));v.setScaleType(ImageView.ScaleType.CENTER_CROP);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(76),dp(76));p.setMargins(dp(4),dp(4),dp(4),dp(4));row.addView(v,p);}catch(Exception ignored){}}
  void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel("zora_overlay","ZORA Overlay",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}}
  @Override public void onDestroy(){if(panel!=null){wm.removeView(panel);panel=null;}stopForeground(true);super.onDestroy();}
  @Override public IBinder onBind(Intent i){return null;}
}
