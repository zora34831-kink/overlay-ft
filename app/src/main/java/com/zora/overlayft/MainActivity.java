package com.zora.overlayft;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {
    OverlayPreview preview;
    EditText leftName,rightName,title;
    EditText leftColor,rightColor,titleColor;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(16,12,16,12); root.setBackgroundColor(Color.rgb(245,247,250));
        TextView head=new TextView(this); head.setText("ZORA FT CS OVERLAY"); head.setTextSize(20); head.setTypeface(null,1); root.addView(head);
        TextView sub=new TextView(this); sub.setText("EDITOR PORTRAIT 9:16 • 1080 × 1920"); sub.setTextSize(12); root.addView(sub);
        preview=new OverlayPreview(this); LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,0,1); pp.setMargins(0,12,0,12); root.addView(preview,pp);
        ScrollView scroll=new ScrollView(this); LinearLayout controls=new LinearLayout(this); controls.setOrientation(1);
        leftName=field(controls,"Nama kiri","TEAM A"); rightName=field(controls,"Nama kanan","TEAM B"); title=field(controls,"Judul tengah","FT CS KIKO");
        leftColor=field(controls,"Warna kiri (#RRGGBB)","#1769D2"); rightColor=field(controls,"Warna kanan (#RRGGBB)","#F07822"); titleColor=field(controls,"Warna judul (#RRGGBB)","#171717");
        Button apply=new Button(this); apply.setText("TERAPKAN KE PREVIEW"); apply.setOnClickListener(v->{ preview.setData(s(leftName),s(rightName),s(title),color(leftColor,0xff1769d2),color(rightColor,0xfff07822),color(titleColor,0xff171717)); }); controls.addView(apply);
        TextView note=new TextView(this); note.setText("Geser elemen pada preview untuk mengatur posisi. Ini editor overlay; skor dan timer tetap berasal dari game."); controls.addView(note);
        scroll.addView(controls); root.addView(scroll,new LinearLayout.LayoutParams(-1,260)); setContentView(root);
    }
    EditText field(LinearLayout box,String label,String value){ TextView t=new TextView(this);t.setText(label);box.addView(t);EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);box.addView(e);return e;}
    String s(EditText e){return e.getText().toString();}
    int color(EditText e,int fallback){try{return Color.parseColor(s(e));}catch(Exception x){return fallback;}}
    class OverlayPreview extends View {
        Paint p=new Paint(3); String l="TEAM A",r="TEAM B",t="FT CS KIKO"; int lc=0xff1769d2,rc=0xfff07822,tc=0xff171717;
        float scale=1,ox=0,oy=0,dragX,dragY; int selected=2;
        OverlayPreview(android.content.Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        void setData(String a,String b,String c,int x,int y,int z){l=a;r=b;t=c;lc=x;rc=y;tc=z;invalidate();}
        protected void onDraw(Canvas c){super.onDraw(c); c.drawColor(Color.rgb(224,228,234)); float w=getWidth(),h=getHeight(),unit=Math.min(w/9f,h/16f); float x=(w-9*unit)/2,y=(h-16*unit)/2;
            c.save();c.translate(x,y);c.scale(unit,unit);
            p.setColor(Color.WHITE);c.drawRoundRect(0,0,9,16,0.18f,0.18f,p);
            p.setColor(lc);c.drawRect(.25f,1.2f,4.25f,2.05f,p);
            p.setColor(rc);c.drawRect(4.75f,1.2f,8.75f,2.05f,p);
            p.setColor(Color.WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(.34f);c.drawText(l,2.25f,1.73f,p);c.drawText(r,6.75f,1.73f,p);
            p.setColor(tc);c.drawRect(2.05f,2.2f,6.95f,3.05f,p);p.setColor(Color.WHITE);p.setTextSize(.38f);c.drawText(t,4.5f,2.74f,p);
            p.setColor(0x55333333);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.025f);c.drawRect(.02f,.02f,8.98f,15.98f,p);p.setStyle(Paint.Style.FILL);
            c.restore();
        }
        public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==0){dragX=e.getX();dragY=e.getY();return true;} if(e.getAction()==1){float dx=(e.getX()-dragX)/Math.max(1,getWidth()),dy=(e.getY()-dragY)/Math.max(1,getHeight());ox+=dx;oy+=dy;invalidate();return true;}return true;}
    }
}
