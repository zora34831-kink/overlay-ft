package com.zora.overlayft;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
  static final int PICK_FACE=11, PICK_QR=12, PICK_SPONSOR=13;
  EditText title,left,right;
  int accent=0xffe52d3b;
  Uri faceUri,qrUri,sponsorUri;
  FrameLayout preview;
  TextView previewTitle,previewNames;
  LinearLayout root;
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
  TextView label(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(0xff343942);t.setTextSize(12);t.setTypeface(null,1);t.setPadding(0,dp(13),0,dp(4));return t;}
  EditText field(String s){EditText e=new EditText(this);e.setSingleLine(true);e.setText(s);return e;}
  Button btn(String s){Button b=new Button(this);b.setText(s);return b;}
  @Override public void onCreate(Bundle b){super.onCreate(b);loadPreset();build();}
  void loadPreset(){android.content.SharedPreferences p=getSharedPreferences("preset",0);titleText=p.getString("title","FT CS KIKO");leftText=p.getString("left","PLAYER 1");rightText=p.getString("right","PLAYER 2");accent=p.getInt("color",0xffe52d3b);faceUri=uri(p.getString("face",null));qrUri=uri(p.getString("qr",null));sponsorUri=uri(p.getString("sponsor",null));}
  String titleText="FT CS KIKO",leftText="PLAYER 1",rightText="PLAYER 2";
  Uri uri(String s){try{return s==null?null:Uri.parse(s);}catch(Exception e){return null;}}
  void build(){
    ScrollView sc=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(16),dp(18),dp(24));root.setBackgroundColor(0xfff4f5f7);sc.addView(root);
    TextView h=new TextView(this);h.setText("ZORA FT CS OVERLAY");h.setTextSize(23);h.setTypeface(null,1);h.setTextColor(0xff15181d);root.addView(h);
    TextView sub=new TextView(this);sub.setText("FREE FIRE ONLY  •  BROADCAST 16:9");sub.setTextColor(0xff777e89);sub.setTextSize(11);root.addView(sub);
    root.addView(label("PREVIEW 16:9"));
    preview=new FrameLayout(this);preview.setBackgroundColor(0xff161a20);int canvasWidth=getResources().getDisplayMetrics().widthPixels-dp(36);int canvasHeight=Math.max(dp(150),Math.round(canvasWidth*9f/16f));FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(-1,canvasHeight);pp.gravity=Gravity.CENTER;root.addView(preview,pp);
    previewTitle=new TextView(this);previewTitle.setTextColor(-1);previewTitle.setTextSize(15);previewTitle.setTypeface(null,1);previewTitle.setGravity(Gravity.CENTER);previewTitle.setBackgroundColor(accent);FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(dp(190),dp(34),Gravity.TOP|Gravity.CENTER_HORIZONTAL);tp.topMargin=dp(32);preview.addView(previewTitle,tp);
    previewNames=new TextView(this);previewNames.setTextColor(-1);previewNames.setTextSize(12);previewNames.setGravity(Gravity.CENTER);FrameLayout.LayoutParams np=new FrameLayout.LayoutParams(-1,dp(30),Gravity.TOP);preview.addView(previewNames,np);
    root.addView(label("JUDUL OVERLAY"));title=field(titleText);root.addView(title);
    root.addView(label("NAMA PEMAIN KIRI"));left=field(leftText);root.addView(left);
    root.addView(label("NAMA PEMAIN KANAN"));right=field(rightText);root.addView(right);
    root.addView(label("WARNA"));LinearLayout colors=new LinearLayout(this);
    int[] cs={0xffe52d3b,0xff1976d2,0xffe99a24,0xff20252d,0xffeeeeee};
    for(int c:cs){Button x=btn("●");x.setTextColor(c);x.setOnClickListener(v->{accent=c;refreshPreview();});colors.addView(x,new LinearLayout.LayoutParams(0,dp(46),1));}root.addView(colors);
    root.addView(label("GAMBAR TAMBAHAN"));
    addPicker("TAMBAH / GANTI FACE CAM",PICK_FACE);
    addPicker("TAMBAH / GANTI QRIS",PICK_QR);
    addPicker("TAMBAH / GANTI SPONSOR",PICK_SPONSOR);
    TextView hint=new TextView(this);hint.setText("Posisi gambar pada preview dapat digeser. Ukuran gambar bisa diatur melalui penggeser di bawah. Skor dan timer tetap berasal dari Free Fire.");hint.setTextColor(0xff626975);hint.setTextSize(12);hint.setPadding(0,dp(8),0,dp(8));root.addView(hint);
    SeekBar size=new SeekBar(this);size.setMax(180);size.setProgress(70);root.addView(label("UKURAN GAMBAR"));root.addView(size);size.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean u){imageSize=dp(40+p);}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){refreshPreview();}});
    Button save=btn("SIMPAN PRESET");save.setOnClickListener(v->savePreset());root.addView(save);
    Button on=btn("AKTIFKAN FLOATING OVERLAY");on.setOnClickListener(v->startOverlay());root.addView(on);
    Button off=btn("MATIKAN OVERLAY");off.setOnClickListener(v->stopService(new Intent(this,OverlayService.class)));root.addView(off);
    Button game=btn("MASUK GAME · FREE FIRE");game.setTextColor(-1);game.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffdf2938));game.setOnClickListener(v->launchGame());root.addView(game);
    setContentView(sc);refreshPreview();
  }
  int imageSize=110;
  void addPicker(String text,int code){Button b=btn(text);b.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,code);});root.addView(b);}
  @Override protected void onActivityResult(int r,int c,Intent data){super.onActivityResult(r,c,data);if(c==RESULT_OK&&data!=null&&data.getData()!=null){Uri u=data.getData();try{getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}if(r==PICK_FACE)faceUri=u;else if(r==PICK_QR)qrUri=u;else if(r==PICK_SPONSOR)sponsorUri=u;refreshPreview();}}
  void refreshPreview(){if(previewTitle==null)return;previewTitle.setText(title==null?titleText:title.getText().toString());previewTitle.setBackgroundColor(0xff1769bd);previewNames.setBackgroundColor(0x99000000);previewNames.setText((left==null?leftText:left.getText().toString())+"       0          0       "+(right==null?rightText:right.getText().toString()));for(int i=preview.getChildCount()-1;i>=2;i--)preview.removeViewAt(i);addPreviewImage(faceUri,Gravity.BOTTOM|Gravity.LEFT,imageSize);addPreviewImage(qrUri,Gravity.BOTTOM|Gravity.RIGHT,Math.max(dp(52),imageSize*2/3));addPreviewImage(sponsorUri,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL,Math.max(dp(58),imageSize*3/4));}
  void addPreviewImage(Uri u,int gravity,int w){if(u==null)return;try{ImageView im=new ImageView(this);im.setImageURI(u);im.setScaleType(ImageView.ScaleType.CENTER_CROP);FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(w,w,gravity);p.bottomMargin=dp(8);preview.addView(im,p);im.setOnTouchListener(new View.OnTouchListener(){float x,y;int ox,oy;public boolean onTouch(View v,android.view.MotionEvent e){FrameLayout.LayoutParams q=(FrameLayout.LayoutParams)v.getLayoutParams();if(e.getAction()==0){x=e.getRawX();y=e.getRawY();ox=q.leftMargin;oy=q.topMargin;return true;}if(e.getAction()==2){q.gravity=Gravity.TOP|Gravity.LEFT;q.leftMargin=ox+(int)(e.getRawX()-x);q.topMargin=oy+(int)(e.getRawY()-y);v.setLayoutParams(q);return true;}return true;}});}catch(Exception ignored){}}
  void savePreset(){getSharedPreferences("preset",0).edit().putString("title",title.getText().toString()).putString("left",left.getText().toString()).putString("right",right.getText().toString()).putInt("color",accent).putString("face",faceUri==null?null:faceUri.toString()).putString("qr",qrUri==null?null:qrUri.toString()).putString("sponsor",sponsorUri==null?null:sponsorUri.toString()).apply();Toast.makeText(this,"Preset tersimpan",Toast.LENGTH_SHORT).show();}
  void startOverlay(){if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));return;}Intent i=new Intent(this,OverlayService.class);i.putExtra("title",title.getText().toString());i.putExtra("left",left.getText().toString());i.putExtra("right",right.getText().toString());i.putExtra("color",accent);i.putExtra("face",faceUri==null?"":faceUri.toString());i.putExtra("qr",qrUri==null?"":qrUri.toString());i.putExtra("sponsor",sponsorUri==null?"":sponsorUri.toString());if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);Toast.makeText(this,"Overlay diaktifkan",Toast.LENGTH_SHORT).show();}
  void launchGame(){for(String p:new String[]{"com.dts.freefireth","com.dts.freefiremax"}){Intent i=getPackageManager().getLaunchIntentForPackage(p);if(i!=null){startActivity(i);return;}}new AlertDialog.Builder(this).setTitle("Free Fire tidak ditemukan").setMessage("Pasang Free Fire terlebih dahulu, lalu coba lagi.").setPositiveButton("OK",null).show();}
}
