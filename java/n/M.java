package n;
import android.app.*; import android.os.*; import android.view.*; import android.widget.*; import android.graphics.*; import android.graphics.drawable.*; import android.animation.*; import org.json.*; import java.io.*;
/* Kích thước đo từ ảnh iPhone 393x852pt: 1pt = 1dp */
public class M extends Activity {
 JSONObject d,s; final int BG=0xFF000000,CARD=0xFF1C1C1E,SIDE=0xFF222224,SEL=0xFF39393B,LINE=0xFF38383A,GREY=0xFF8E8E93,ACC=0xFF87B3FF,PURPLE=0xFF7938A2;
 int page=1; boolean wide,side; boolean[] open=new boolean[16]; FrameLayout root,content,detail; LinearLayout sidebar; View dim; TextView title; FrameLayout barRight; String version="(Default)";
 final android.view.animation.Interpolator IOS=new android.view.animation.PathInterpolator(.2f,.8f,.2f,1f);
 public void onCreate(Bundle b){super.onCreate(b);
  try{InputStream in=getAssets().open("ui.json");ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] x=new byte[4096];for(int n;(n=in.read(x))>0;)o.write(x,0,n);d=new JSONObject(o.toString("UTF-8"));s=d.getJSONObject("s");}catch(Exception e){throw new RuntimeException(e);}
  page=getIntent().getIntExtra("page",1);side=getIntent().getBooleanExtra("side",false);
  Window w=getWindow();w.setStatusBarColor(0);w.setNavigationBarColor(0);w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
  build();
  String o=getIntent().getStringExtra("open");if(o!=null)root.postDelayed(()->{if(o.equals("editor"))editor();else push(o.equals("runtimes")?"Manage runtimes":str("gamedir"));},600);}
 public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);build();}
 int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
 String str(String k){return s.optString(k,k);}
 TextView tv(String t,float size,int color){TextView v=new TextView(this);v.setText(t);v.setTextSize(1,size);v.setTextColor(color);v.setIncludeFontPadding(false);return v;}
 GradientDrawable round(int c,float r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
 FrameLayout.LayoutParams at(float w,float h,int grav,float l,float t,float r,float b){FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(w<0?(int)w:dp(w),h<0?(int)h:dp(h),grav);p.setMargins(dp(l),dp(t),dp(r),dp(b));return p;}
 ImageView img(String name){ImageView v=new ImageView(this);int id=getResources().getIdentifier(name,"drawable",getPackageName());if(id!=0){BitmapDrawable bd=(BitmapDrawable)getDrawable(id).mutate();bd.setFilterBitmap(bd.getBitmap().getWidth()>64);v.setImageDrawable(bd);}return v;}
 void press(View v,Runnable r){v.setOnTouchListener((w,e)->{int a=e.getActionMasked();if(a==0){w.animate().cancel();w.setAlpha(.3f);}else if(a==1||a==3)w.animate().alpha(1).setDuration(300).start();return false;});v.setOnClickListener(w->r.run());}
 void cell(View v,Runnable r){StateListDrawable l=new StateListDrawable();l.addState(new int[]{android.R.attr.state_pressed},new ColorDrawable(SEL));l.addState(new int[]{},new ColorDrawable(0));l.setExitFadeDuration(350);v.setBackground(l);v.setOnClickListener(w->r.run());}
 void stub(String t){Toast.makeText(this,t+" — stub",Toast.LENGTH_SHORT).show();}

 /* icon nét vẽ, lưới 24x24 (tự vẽ, không dùng SF Symbols) */
 class Ic extends View{final String n;final int c;Ic(String n,int c){super(M.this);this.n=n;this.c=c;}
  protected void onDraw(Canvas k){float u=Math.min(getWidth(),getHeight())/24f;k.scale(u,u);Paint p=new Paint(1);p.setColor(c);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);Path h=new Path();
   switch(n){
    case "sidebar":k.drawRoundRect(1,4,23,20,3,3,p);k.drawLine(9,4,9,20,p);for(int y=8;y<=14;y+=3)k.drawLine(4,y,6,y,p);break;
    case "plus":k.drawLine(12,3,12,21,p);k.drawLine(3,12,21,12,p);break;
    case "help":k.drawCircle(12,12,10.5f,p);h.moveTo(9,9);h.cubicTo(9,5,15,5,15,9);h.cubicTo(15,11.5f,12,11,12,14);k.drawPath(h,p);k.drawPoint(12,17.5f,p);break;
    case "right":h.moveTo(9,6);h.lineTo(15,12);h.lineTo(9,18);k.drawPath(h,p);break;
    case "back":p.setStrokeWidth(2.6f);h.moveTo(15,4);h.lineTo(7,12);h.lineTo(15,20);k.drawPath(h,p);break;
    case "gear":case "folder":h.moveTo(2,18);h.lineTo(2,6);h.lineTo(9,6);h.lineTo(11,8);h.lineTo(22,8);h.lineTo(22,n.equals("gear")?11:18);if(n.equals("gear")){h.moveTo(12,19);}h.lineTo(2,n.equals("gear")?19:18);k.drawPath(h,p);if(n.equals("gear")){k.drawCircle(18,16,3,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;k.drawLine(18+(float)Math.cos(a)*3,16+(float)Math.sin(a)*3,18+(float)Math.cos(a)*5,16+(float)Math.sin(a)*5,p);}}break;
    case "cube":h.moveTo(12,2);h.lineTo(21,7);h.lineTo(21,17);h.lineTo(12,22);h.lineTo(3,17);h.lineTo(3,7);h.close();h.moveTo(3,7);h.lineTo(12,12);h.lineTo(21,7);h.moveTo(12,12);h.lineTo(12,22);k.drawPath(h,p);break;
    case "video":k.drawRoundRect(2,6,16,18,3,3,p);h.moveTo(16,10);h.lineTo(22,7);h.lineTo(22,17);h.lineTo(16,14);k.drawPath(h,p);break;
    case "cpu":k.drawRoundRect(5,5,19,19,2,2,p);k.drawRect(9,9,15,15,p);for(int i=8;i<=16;i+=4){k.drawLine(i,2,i,5,p);k.drawLine(i,19,i,22,p);k.drawLine(2,i,5,i,p);k.drawLine(19,i,22,i,p);}break;
    case "pad":k.drawRoundRect(2,7,22,18,5.5f,5.5f,p);k.drawLine(6,12.5f,10,12.5f,p);k.drawLine(8,10.5f,8,14.5f,p);k.drawPoint(16,11,p);k.drawPoint(18,14,p);break;
    case "spark":p.setStyle(Paint.Style.FILL);star(k,p,10,13,8);star(k,p,18,5,4);star(k,p,18,19,3);break;
    case "bug":k.drawOval(7,7,17,21,p);k.drawLine(12,11,12,21,p);k.drawArc(9,3,15,10,180,180,false,p);for(int y=10;y<=18;y+=4){k.drawLine(7,y,3,y-1,p);k.drawLine(17,y,21,y-1,p);}break;
    case "share":h.moveTo(8,9);h.lineTo(5,9);h.lineTo(5,22);h.lineTo(19,22);h.lineTo(19,9);h.lineTo(16,9);h.moveTo(12,15);h.lineTo(12,2);h.moveTo(8,6);h.lineTo(12,2);h.lineTo(16,6);k.drawPath(h,p);break;
    default:k.drawCircle(12,12,8,p);}
  }
  void star(Canvas k,Paint p,float x,float y,float r){Path h=new Path();h.moveTo(x,y-r);h.quadTo(x,y,x+r,y);h.quadTo(x,y,x,y+r);h.quadTo(x,y,x-r,y);h.quadTo(x,y,x,y-r);k.drawPath(h,p);}
 }
 /* UISwitch 51x31 */
 class Sw extends View{float x;boolean on;Sw(){super(M.this);setOnClickListener(w->flip());}
  void flip(){on=!on;ValueAnimator a=ValueAnimator.ofFloat(x,on?1:0);a.setDuration(250);a.setInterpolator(IOS);a.addUpdateListener(v->{x=(float)v.getAnimatedValue();invalidate();});a.start();}
  protected void onDraw(Canvas k){Paint p=new Paint(1);float h=getHeight(),w=getWidth();p.setColor((int)new ArgbEvaluator().evaluate(x,0xFF39393D,0xFF30D158));k.drawRoundRect(0,0,w,h,h/2,h/2,p);p.setColor(-1);p.setShadowLayer(dp(3),0,dp(2),0x44000000);k.drawCircle(h/2+(w-h)*x,h/2,h/2-dp(2),p);}}

 void build(){
  wide=getResources().getConfiguration().orientation==2;
  root=new FrameLayout(this);root.setBackgroundColor(BG);detail=new FrameLayout(this);detail.setBackgroundColor(BG);
  content=new FrameLayout(this);detail.addView(content,at(-1,-1,0,0,99,0,81));
  FrameLayout bar=new FrameLayout(this);bar.setBackgroundColor(CARD);detail.addView(bar,at(-1,99,48,0,0,0,0));
  FrameLayout tog=new FrameLayout(this);tog.addView(new Ic("sidebar",ACC),at(26,26,17,0,0,0,0));press(tog,()->setSide(!side,true));bar.addView(tog,at(44,44,3,9,55,0,0));
  title=tv("",17,-1);title.setTypeface(Typeface.create("sans-serif-medium",0),1);title.setGravity(17);bar.addView(title,at(180,44,1,0,55,0,0));
  barRight=new FrameLayout(this);bar.addView(barRight,at(44,44,5,0,55,65,0));
  ImageView av=img("defaultaccount");press(av,()->popup(av,new String[]{"＋  Add account"}));bar.addView(av,at(40,40,5,0,57,16,0));
  FrameLayout tb=new FrameLayout(this);tb.setBackgroundColor(0xF0101010);detail.addView(tb,at(-1,81,80,0,0,0,0));
  tb.addView(img("defaultprofile"),at(34,34,3,6,8,0,0));
  TextView vt=tv(version,17,-1);vt.setGravity(17);press(vt,()->picker(vt));tb.addView(vt,at(-1,41,48,40,5,79,0));
  tb.addView(img("spinnerarrow"),at(24,24,5,0,13,87,0));
  TextView play=tv(str("play"),17,-1);play.setGravity(17);play.setBackground(round(PURPLE,6));press(play,()->stub(str("play")));tb.addView(play,at(79,41,5,0,5,0,0));
  dim=new View(this);dim.setBackgroundColor(0x80000000);dim.setOnClickListener(w->setSide(false,true));
  sidebar=new LinearLayout(this);sidebar.setOrientation(1);sidebar.setBackgroundColor(SIDE);sidebar.setClickable(true);fillSide();
  root.addView(detail,at(-1,-1,0,wide?320:0,0,0,0));
  if(!wide)root.addView(dim,at(-1,-1,0,0,0,0,0));
  root.addView(sidebar,at(320,-1,3,0,0,0,0));setContentView(root);
  if(wide)side=true;setSide(side,false);show(page);}

 void setSide(boolean v,boolean anim){side=v;long t=anim?350:0;sidebar.animate().translationX(v?0:-dp(320)).setDuration(t).setInterpolator(IOS).start();
  if(wide){FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)detail.getLayoutParams();ValueAnimator a=ValueAnimator.ofInt(p.leftMargin,v?dp(320):0);a.setDuration(t);a.setInterpolator(IOS);a.addUpdateListener(q->{p.leftMargin=(int)q.getAnimatedValue();detail.setLayoutParams(p);});a.start();return;}
  if(v)dim.setVisibility(0);dim.animate().alpha(v?1:0).setDuration(t).withEndAction(()->{if(!side)dim.setVisibility(8);}).start();}
 void fillSide(){sidebar.removeAllViews();TextView h=tv("Neko Launcher",17,-1);h.setTypeface(Typeface.create("sans-serif-medium",0),1);h.setGravity(17);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,dp(44));hp.topMargin=dp(55);sidebar.addView(h,hp);
  String[][] m={{"News","menunews"},{"Profiles","menuprofiles"},{"Settings","menusettings"},{"controls","menucustomcontrols"},{"jar","menuinstalljar"},{"logs",""}};
  for(int i=0;i<m.length;i++){final int n=i;FrameLayout row=new FrameLayout(this);cell(row,()->{if(n<3){page=n;fillSide();show(n);if(!wide)setSide(false,true);}else stub(str(m[n][0]));});
   FrameLayout inner=new FrameLayout(this);if(i==page)inner.setBackgroundColor(SEL);
   inner.addView(m[i][1].isEmpty()?new Ic("share",ACC):img(m[i][1]),at(40,m[i][1].isEmpty()?36:40,19,19,0,0,0));
   inner.addView(tv(str(m[i][0]),17,-1),at(-2,-2,19,75,0,0,0));row.addView(inner,at(-1,44,0,0,0,0,0));sidebar.addView(row,-1,dp(44));}}

 LinearLayout column(FrameLayout into){ScrollView sc=new ScrollView(this);sc.setVerticalScrollBarEnabled(false);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(0,0,0,dp(24));sc.addView(l);into.addView(sc,-1,-1);return l;}
 void add(LinearLayout l,View v,float h,float side,float top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,h<0?-2:dp(h));p.setMargins(dp(side),dp(top),dp(side),0);l.addView(v,p);}
 LinearLayout card(float r){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setBackground(round(CARD,r));c.setClipToOutline(true);return c;}
 /* một dòng table: icon tâm x=32, chữ x=60 */
 FrameLayout row(LinearLayout into,float minH,View icon,float size,String t,String sub,View right,float rw,Runnable r){FrameLayout f=new FrameLayout(this);f.setMinimumHeight(dp(minH));cell(f,r);
  if(icon!=null)f.addView(icon,at(size,size,19,32-size/2,0,0,0));
  LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.addView(tv(t,17,-1));if(sub.length()>0){TextView u=tv(sub,13,0xFFD0D0D4);u.setPadding(0,dp(4),0,0);c.addView(u);}
  FrameLayout.LayoutParams cp=at(-1,-2,19,icon==null?20:60,10,rw+20,10);f.addView(c,cp);
  if(right!=null)f.addView(right,at(rw,right instanceof Sw?31:right instanceof SeekBar?31:20,21,0,0,16,0));
  if(into.getChildCount()>0){View line=new View(this);line.setBackgroundColor(LINE);FrameLayout.LayoutParams p=at(-1,-2,48,icon==null?20:60,0,0,0);p.height=1;f.addView(line,p);}
  into.addView(f,-1,-2);return f;}
 void header(LinearLayout l,String t,float top){add(l,tv(t.toUpperCase(),13,GREY),-1,40,top);}
 void barIcon(String n,Runnable r){barRight.removeAllViews();if(n==null)return;FrameLayout f=new FrameLayout(this);f.addView(new Ic(n,ACC),at(24,24,17,0,0,0,0));press(f,r);barRight.addView(f,-1,-1);}
 void show(int p){page=p;content.removeAllViews();LinearLayout l=column(content);title.setText(str(p==0?"News":p==1?"Profiles":"Settings"));
  if(p==0){barIcon(null,null);LinearLayout c=card(20);c.setPadding(dp(20),dp(20),dp(16),dp(20));c.addView(tv("Neko Launcher",28,-1));TextView t=tv(str("summary"),17,0xFF98989F);t.setLineSpacing(dp(2),1);t.setPadding(0,dp(14),0,0);c.addView(t);add(l,c,-1,16,16);}
  else if(p==1){barIcon("plus",()->popup(barRight,new String[]{"#Create new profile","Vanilla","Fabric/Quilt","Forge","Modpack"}));
   header(l,str("instance"),32);LinearLayout a=card(10);row(a,57,new Ic("folder",ACC),24,str("gamedir"),"default",new Ic("right",0xFF5A5A5E),18,()->push(str("gamedir")));
   Sw sw=new Sw();row(a,105,new Ic("gear",ACC),24,str("sep"),str("sepd"),sw,51,sw::flip);add(l,a,-1,20,8);
   header(l,str("plist"),42);LinearLayout b=card(10);row(b,57,img("defaultprofile"),22,"(Default)","latest-release",new Ic("right",0xFF5A5A5E),18,()->editor());add(l,b,-1,20,8);}
  else{barIcon("help",()->stub("Help"));JSONArray a=d.optJSONArray("prefs");for(int i=0;i<a.length();i++)section(l,a.optJSONObject(i),i);}}
 void section(LinearLayout l,JSONObject sec,int i){LinearLayout c=card(10),head=new LinearLayout(this),kids=new LinearLayout(this);head.setOrientation(1);kids.setOrientation(1);
  row(head,44,new Ic(sec.optString("icon"),ACC),22,sec.optString("title"),"",null,0,()->{open[i]=!open[i];kids.setVisibility(open[i]?0:8);if(open[i]){kids.setAlpha(0);kids.animate().alpha(1).setDuration(300).start();}});
  c.addView(head);c.addView(kids);c.setLayoutTransition(new LayoutTransition());l.setLayoutTransition(new LayoutTransition());
  JSONArray rs=sec.optJSONArray("rows");kids.addView(new View(this),-1,0);for(int j=0;j<rs.length();j++){JSONObject r=rs.optJSONObject(j);String t=r.optString("title"),ty=r.optString("type");View right;float rw=18;
   if(ty.equals("typeSwitch")){Sw w=new Sw();if(t.matches("(?i)check files.*|debug logging|hide main menu.*|maximum framerate|fullscreen airplay|timer query.*|hide controls.*")){w.on=true;w.x=1;}right=w;rw=51;}else if(ty.equals("typeSlider")){SeekBar b=new SeekBar(this);b.setMax(r.optInt("max")-r.optInt("min"));b.setProgress(t.startsWith("Resolution")?100-r.optInt("min"):b.getMax()/2);b.setThumbTintList(android.content.res.ColorStateList.valueOf(-1));b.setProgressTintList(android.content.res.ColorStateList.valueOf(ACC));right=b;rw=140;}else right=new Ic("right",0xFF5A5A5E);
   row(kids,44,null,0,t,r.optString("detail"),right,rw,()->{if(right instanceof Sw)((Sw)right).flip();else if(t.equals("Renderer"))popup(right,new String[]{"#Change the OpenGL render engine to use.","✓ Auto: gl4es or ANGLE","holy gl4es - exports OpenGL 2.1","GL4ES Legacy (ZL2, up to Minecraft 1.21.4)","ANGLE (1.17+) - exports OpenGL 3.2 (Core Profile)","TinyGL4ANGLE (Metal)","MobileGlues (1.17+) - exports OpenGL 4.0","LTW (1.17+) - OpenGL 3.3 via OpenGL ES/Metal","Zink (Mesa 25) - iOS 26.2+, OpenGL 4.1","Zink (Mesa 26.3.1) - iOS 26.2+","GL4Metal (OpenGL 3.3, Java 25 unavailable)","MobileGL (Direct Vulkan)"});else push(t);});}
  kids.setVisibility(open[i]?0:8);add(l,c,-1,20,i==0?35:38);
  String foot=sec.optString("footer");if(foot.length()>0){TextView f=tv(foot,13,GREY);f.setLineSpacing(dp(1),1);add(l,f,-1,40,8);}}
 /* UINavigationController push: trang mới trượt từ phải, trang cũ lùi 30% */
 void push(String name){FrameLayout page2=new FrameLayout(this);page2.setBackgroundColor(BG);page2.setClickable(true);
  FrameLayout bar=new FrameLayout(this);bar.setBackgroundColor(CARD);page2.addView(bar,at(-1,99,48,0,0,0,0));
  FrameLayout back=new FrameLayout(this);back.addView(new Ic("back",ACC),at(22,22,17,0,0,0,0));bar.addView(back,at(44,44,3,48,55,0,0));
  FrameLayout tg=new FrameLayout(this);tg.addView(new Ic("sidebar",ACC),at(26,26,17,0,0,0,0));press(tg,()->setSide(true,true));bar.addView(tg,at(44,44,3,9,55,0,0));
  TextView t=tv(name,17,-1);t.setGravity(17);t.setSingleLine();bar.addView(t,at(260,44,1,0,55,0,0));
  FrameLayout body=new FrameLayout(this);page2.addView(body,at(-1,-1,0,0,99,0,0));LinearLayout bl=column(body);
  if(name.equals("Manage runtimes")){runtimes(bl);bar.addView(new Ic("plus",ACC),at(22,22,5,0,66,18,0));}else if(name.equals(str("gamedir")))gamedirs(bl);else{TextView st=tv("Màn hình này chưa dựng (stub)",15,GREY);st.setGravity(17);add(bl,st,300,0,0);}
  int w=detail.getWidth();page2.setTranslationX(w);detail.addView(page2,at(-1,-1,0,0,0,0,81));page2.animate().translationX(0).setDuration(350).setInterpolator(IOS).start();content.animate().translationX(-w*.3f).setDuration(350).setInterpolator(IOS).start();
  press(back,()->{page2.animate().translationX(w).setDuration(350).setInterpolator(IOS).withEndAction(()->detail.removeView(page2)).start();content.animate().translationX(0).setDuration(350).setInterpolator(IOS).start();});}
 LinearLayout group(LinearLayout l,float top,String[][] rows){LinearLayout c=card(10);for(String[] r:rows)row(c,44,null,0,r[0],r[1],r[2].isEmpty()?null:val(r[2]),r[2].equals("✓")?18:110,()->{});add(l,c,-1,20,top);return c;}
 TextView val(String t){TextView v=tv(t,17,t.equals("✓")?ACC:GREY);v.setGravity(Gravity.END);v.setSingleLine();return v;}
 void foot(LinearLayout l,String t){add(l,tv(t,13,GREY),-1,40,8);}
 void runtimes(LinearLayout l){header(l,"Preferred Java version",32);group(l,8,new String[][]{{"1.16.5 and older","","Java 8  ›"},{"1.17 and newer","","Java 17  ›"},{"Execute .jar","","Java 8  ›"}});
  foot(l,"Minecraft 1.16.5 and older may run with a newer Java version, however compatibility with mods is not guaranteed. External runtimes can be placed in the \"java_runtimes\" folder. Changing Java version for \"Execute .jar\" only takes effect if the installer does not expect a newer Java version.");
  String[][] v={{"8","1.8.0_462 - 99.8 MB","This is the default version for Minecraft 1.16.5 and older."},{"17","17.0.17 - 103 MB","This is the default version for Minecraft 1.17 and newer."},{"21","21.0.8 - 119.9 MB",""},{"25","25.0.1 - 120.1 MB",""}};
  for(String[] r:v){header(l,"Java "+r[0],24);group(l,8,new String[][]{{"[Internal] java-"+r[0]+"-openjdk",r[1],"✓"}});if(!r[2].isEmpty())foot(l,r[2]);}}
 void gamedirs(LinearLayout l){group(l,35,new String[][]{{"default","4 KB","✓"}});TextView a=tv("add game directory",17,GREY);add(l,a,-1,20,14);}
 /* modal sheet trượt từ dưới lên */
 void editor(){FrameLayout m=new FrameLayout(this);m.setClickable(true);m.setBackgroundColor(0x66000000);FrameLayout sh=new FrameLayout(this);sh.setBackground(round(SIDE,12));m.addView(sh,at(-1,-1,0,0,66,0,0));
  Runnable close=()->sh.animate().translationY(root.getHeight()).setDuration(350).setInterpolator(IOS).withEndAction(()->root.removeView(m)).start();
  TextView done=tv("Done",17,ACC);done.setPadding(dp(16),dp(16),dp(16),dp(16));press(done,close);sh.addView(done,at(-2,-2,51,0,0,0,0));
  TextView t=tv("Edit profile",17,-1);t.setTypeface(Typeface.create("sans-serif-medium",0),1);t.setPadding(0,dp(16),0,0);sh.addView(t,at(-2,-2,49,0,0,0,0));
  TextView x=tv("✕",17,GREY);x.setGravity(17);x.setBackground(round(SEL,15));press(x,close);sh.addView(x,at(30,30,53,0,11,16,0));
  FrameLayout body=new FrameLayout(this);sh.addView(body,at(-1,-1,0,0,60,0,0));
  group(column(body),10,new String[][]{{"Name","","(Default)"},{"Version","","latest-release"},{"Game directory",". -> /Documents/instances/default",""},{"Renderer","","(default) ›"},{"Touch controls","","(default) ›"},{"Gamepad controls","","(default) ›"},{"Preferred Java version","","(default) ›"},{"JVM Launch arguments","","(default)"}});
  root.addView(m,-1,-1);sh.setTranslationY(getResources().getDisplayMetrics().heightPixels);sh.animate().translationY(0).setDuration(350).setInterpolator(IOS).start();}
 void popup(View anchor,String[] items){LinearLayout l=card(13);ScrollView sc=new ScrollView(this);sc.addView(l);PopupWindow w=new PopupWindow(sc,dp(250),items.length>8?dp(560):-2,true);
  for(String it:items){boolean h=it.startsWith("#");TextView t=tv(h?it.substring(1):it,h?13:17,h?GREY:-1);t.setPadding(dp(16),dp(13),dp(16),dp(13));if(!h)cell(t,()->{w.dismiss();stub(it);});l.addView(t,-1,-2);View x=new View(this);x.setBackgroundColor(LINE);l.addView(x,-1,1);}
  w.setElevation(dp(24));w.showAsDropDown(anchor,0,dp(6));l.setAlpha(0);l.setScaleX(.5f);l.setScaleY(.5f);l.setPivotX(dp(230));l.setPivotY(0);l.animate().alpha(1).scaleX(1).scaleY(1).setDuration(300).setInterpolator(IOS).start();}
 void picker(TextView target){Dialog g=new Dialog(this);g.requestWindowFeature(1);FrameLayout f=new FrameLayout(this);f.setBackgroundColor(CARD);
  String[] v={"(Default)","(Latest Snapshot)"};NumberPicker p=new NumberPicker(this);p.setMaxValue(1);p.setDisplayedValues(v);p.setDescendantFocusability(393216);f.addView(p,at(-1,216,48,0,44,0,24));
  TextView done=tv("Done",17,ACC);done.setTypeface(null,1);done.setPadding(dp(16),dp(13),dp(16),dp(13));press(done,()->{version=v[p.getValue()];target.setText(version);g.dismiss();});f.addView(done,at(-2,-2,53,0,0,0,0));
  g.setContentView(f);g.show();Window w=g.getWindow();w.setBackgroundDrawable(new ColorDrawable(0));w.setGravity(80);w.setLayout(-1,-2);w.setWindowAnimations(android.R.style.Animation_InputMethod);}
}
