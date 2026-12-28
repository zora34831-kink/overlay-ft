package com.zora.overlayft;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class OverlayService extends Service {
  WindowManager wm;
  View banner;
  WindowManager.LayoutParams bannerLp;
  final ArrayList<View> independentItems = new ArrayList<>();
  int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
  int overlayType(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}

  @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);}

  @Override public int onStartCommand(Intent i,int flags,int id){
    if(i==null)return START_NOT_STICKY;
    createChannel();
    Notification n=new Notification.Builder(this,"zora_overlay")
      .setContentTitle("ZORA FT CS OVERLAY")
      .setContentText("Banner dan elemen tambahan aktif secara terpisah")
      .setSmallIcon(android.R.drawable.ic_menu_view).build();
    startForeground(41,n);
    removeViews();

    // Banner scoreboard + judul adalah satu layer mandiri.
    LinearLayout header=new LinearLayout(this);
    header.setOrientation(LinearLayout.VERTICAL);
    header.setBackgroundColor(Color.TRANSPARENT);

    TextView teams=new TextView(this);
    teams.setText(i.getStringExtra("left")+"                                      "+i.getStringExtra("right"));
    teams.setTextColor(Color.WHITE);teams.setTextSize(14);teams.setTypeface(null,1);
    teams.setGravity(Gravity.CENTER);teams.setSingleLine(true);
    teams.setBackgroundColor(0xdd14212e);
    teams.setPadding(dp(10),dp(6),dp(10),dp(6));
    header.addView(teams,new LinearLayout.LayoutParams(-1,dp(34)));

    TextView title=new TextView(this);
    title.setText(i.getStringExtra("title"));title.setTextColor(Color.WHITE);
    title.setTextSize(20);title.setTypeface(null,1);title.setGravity(Gravity.CENTER);
    title.setSingleLine(true);title.setBackgroundColor(i.getIntExtra("color",0xff1769bd));
    title.setPadding(dp(12),dp(4),dp(12),dp(4));
    LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(dp(250),dp(42));
    titleParams.gravity=Gravity.CENTER_HORIZONTAL;
    header.addView(title,titleParams);

    banner=header;
    bannerLp=new WindowManager.LayoutParams(-1,-2,overlayType(),
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
      PixelFormat.TRANSLUCENT);
    bannerLp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;
    bannerLp.y=dp(70);
    banner.setOnTouchListener(new View.OnTouchListener(){
      int startX,startY;float downX,downY;
      public boolean onTouch(View v,MotionEvent e){
        if(e.getAction()==MotionEvent.ACTION_DOWN){startX=bannerLp.x;startY=bannerLp.y;downX=e.getRawX();downY=e.getRawY();return true;}
        if(e.getAction()==MotionEvent.ACTION_MOVE){bannerLp.x=startX+(int)(e.getRawX()-downX);bannerLp.y=startY+(int)(e.getRawY()-downY);wm.updateViewLayout(banner,bannerLp);return true;}
        return true;
      }
    });
    wm.addView(banner,bannerLp);

    // Face cam, QRIS, dan sponsor dibuat sebagai window terpisah.
    int screenW=getResources().getDisplayMetrics().widthPixels;
    int screenH=getResources().getDisplayMetrics().heightPixels;
    addIndependentImage(i.getStringExtra("face"),dp(90),dp(12),Math.max(dp(80),screenH-dp(130)));
    addIndependentImage(i.getStringExtra("qr"),dp(68),Math.max(0,screenW-dp(90)),Math.max(dp(80),screenH-dp(110)));
    addIndependentImage(i.getStringExtra("sponsor"),dp(76),Math.max(0,(screenW-dp(76))/2),Math.max(dp(80),screenH-dp(100)));
    return START_NOT_STICKY;
  }

  void addIndependentImage(String value,int size,int x,int y){
    if(value==null||value.length()==0)return;
    try{
      ImageView image=new ImageView(this);
      image.setImageURI(Uri.parse(value));
      image.setScaleType(ImageView.ScaleType.FIT_CENTER);
      WindowManager.LayoutParams p=new WindowManager.LayoutParams(size,size,overlayType(),
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT);
      p.gravity=Gravity.TOP|Gravity.LEFT;p.x=x;p.y=y;
      image.setOnTouchListener(new View.OnTouchListener(){
        float downX,downY;int startX,startY;float pinchStart;int initialSize;
        public boolean onTouch(View v,MotionEvent e){
          if(e.getPointerCount()==2){
            if(e.getActionMasked()==MotionEvent.ACTION_POINTER_DOWN){float dx=e.getX(0)-e.getX(1),dy=e.getY(0)-e.getY(1);pinchStart=(float)Math.sqrt(dx*dx+dy*dy);initialSize=p.width;return true;}
            if(e.getActionMasked()==MotionEvent.ACTION_MOVE){float dx=e.getX(0)-e.getX(1),dy=e.getY(0)-e.getY(1);float distance=(float)Math.sqrt(dx*dx+dy*dy);int next=Math.max(dp(36),Math.min(dp(260),(int)(initialSize*distance/Math.max(1,pinchStart))));p.width=next;p.height=next;wm.updateViewLayout(v,p);return true;}
          }
          if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getRawX();downY=e.getRawY();startX=p.x;startY=p.y;return true;}
          if(e.getAction()==MotionEvent.ACTION_MOVE&&e.getPointerCount()==1){p.x=startX+(int)(e.getRawX()-downX);p.y=startY+(int)(e.getRawY()-downY);wm.updateViewLayout(v,p);return true;}
          return true;
        }
      });
      wm.addView(image,p);independentItems.add(image);
    }catch(Exception ignored){}
  }

  void removeViews(){
    if(banner!=null){try{wm.removeView(banner);}catch(Exception ignored){}banner=null;}
    for(View v:independentItems){try{wm.removeView(v);}catch(Exception ignored){}}
    independentItems.clear();
  }
  void createChannel(){
    if(Build.VERSION.SDK_INT>=26){
      NotificationChannel c=new NotificationChannel("zora_overlay","ZORA Overlay",NotificationManager.IMPORTANCE_LOW);
      ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
    }
  }
  @Override public void onDestroy(){removeViews();stopForeground(true);super.onDestroy();}
  @Override public IBinder onBind(Intent i){return null;}
}
