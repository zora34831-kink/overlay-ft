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
  WindowManager wm; FrameLayout panel; WindowManager.LayoutParams lp;
  int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
  @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
  @Override public int onStartCommand(Intent i,int flags,int id){
    createChannel();
    Notification n=new Notification.Builder(this,"zora_overlay").setContentTitle("ZORA FT CS OVERLAY").setContentText("Floating overlay aktif").setSmallIcon(android.R.drawable.ic_menu_view).build();
    startForeground(41,n);
    if(panel!=null){wm.removeView(panel);panel=null;}
    panel=new FrameLayout(this);
    panel.setBackgroundColor(Color.TRANSPARENT);
    LinearLayout heading=new LinearLayout(this);heading.setOrientation(LinearLayout.VERTICAL);heading.setBackgroundColor(Color.TRANSPARENT);
    TextView names=new TextView(this);names.setText(i.getStringExtra("left")+"                         "+i.getStringExtra("right"));names.setTextColor(Color.WHITE);names.setTextSize(13);names.setTypeface(null,1);names.setGravity(Gravity.CENTER);names.setPadding(dp(8),dp(6),dp(8),dp(6));names.setBackgroundColor(0x99000000);heading.addView(names,new LinearLayout.LayoutParams(-1,dp(30)));
    TextView t=new TextView(this);t.setText(i.getStringExtra("title"));t.setTextColor(Color.WHITE);t.setTextSize(19);t.setTypeface(null,1);t.setGravity(Gravity.CENTER);t.setPadding(dp(12),dp(4),dp(12),dp(4));t.setBackgroundColor(i.getIntExtra("color",0xff1769bd));LinearLayout.LayoutParams titleLp=new LinearLayout.LayoutParams(dp(230),dp(38));titleLp.gravity=Gravity.CENTER_HORIZONTAL;heading.addView(t,titleLp);
    panel.addView(heading,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
    addImage(panel,i.getStringExtra("face"),Gravity.BOTTOM|Gravity.LEFT,dp(90),dp(8),dp(8));
    addImage(panel,i.getStringExtra("qr"),Gravity.BOTTOM|Gravity.RIGHT,dp(65),dp(8),dp(8));
    addImage(panel,i.getStringExtra("sponsor"),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,dp(75),0,dp(8));
    int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
    lp=new WindowManager.LayoutParams(-1,-2,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
    lp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;lp.y=dp(70);
    panel.setOnTouchListener(new View.OnTouchListener(){int x,y;float sx,sy;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0){x=lp.x;y=lp.y;sx=e.getRawX();sy=e.getRawY();return true;}if(e.getAction()==2){lp.x=x+(int)(e.getRawX()-sx);lp.y=y+(int)(e.getRawY()-sy);wm.updateViewLayout(panel,lp);return true;}return true;}});
    wm.addView(panel,lp);return START_NOT_STICKY;
  }
  void addImage(FrameLayout parent,String value,int gravity,int size,int marginX,int marginY){
    if(value==null||value.isEmpty())return;
    try{
      ImageView image=new ImageView(this);image.setImageURI(Uri.parse(value));image.setScaleType(ImageView.ScaleType.CENTER_CROP);
      FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(size,size,gravity);p.setMargins(marginX,marginY,marginX,marginY);parent.addView(image,p);
      image.setOnTouchListener(new View.OnTouchListener(){float downX,downY;int startW,startH;public boolean onTouch(View v,MotionEvent e){
        FrameLayout.LayoutParams q=(FrameLayout.LayoutParams)v.getLayoutParams();
        if(e.getPointerCount()==2&&e.getAction()==MotionEvent.ACTION_MOVE){float dx=e.getX(0)-e.getX(1),dy=e.getY(0)-e.getY(1);int s=Math.max(dp(40),Math.min(dp(180),(int)Math.sqrt(dx*dx+dy*dy)));q.width=s;q.height=s;v.setLayoutParams(q);return true;}
        if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();startW=q.width;startH=q.height;return true;}
        if(e.getAction()==MotionEvent.ACTION_MOVE&&e.getPointerCount()==1){q.gravity=Gravity.TOP|Gravity.LEFT;q.leftMargin+=(int)(e.getRawX()-downX);q.topMargin+=(int)(e.getRawY()-downY);downX=e.getRawX();downY=e.getRawY();v.setLayoutParams(q);return true;}
        return true;
      }});
    }catch(Exception ignored){}
  }
  void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel("zora_overlay","ZORA Overlay",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}}
  @Override public void onDestroy(){if(panel!=null){wm.removeView(panel);panel=null;}stopForeground(true);super.onDestroy();}
  @Override public IBinder onBind(Intent i){return null;}
}
