package n;
import android.app.*; import android.os.*; import android.view.*; import android.widget.*; import android.graphics.*; import android.graphics.drawable.*; import org.json.*; import java.io.*;
public class M extends Activity {
 JSONObject d,s; int bg,bg2,fg,fg2,line,acc,sel; final int purple=0xFF7938A2; int page=1; boolean side=true,wide; boolean[] open=new boolean[16]; LinearLayout sidebar; FrameLayout content; TextView title;
 public void onCreate(Bundle b){super.onCreate(b);
  try{InputStream in=getAssets().open("ui.json");ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] x=new byte[4096];for(int n;(n=in.read(x))>0;)o.write(x,0,n);d=new JSONObject(o.toString("UTF-8"));s=d.getJSONObject("s");}catch(Exception e){throw new RuntimeException(e);}
  page=getIntent().getIntExtra("page",1);build();}
 public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);side=true;page=getIntent().getIntExtra("page",1);build();}
 int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
 String str(String k){return s.optString(k,k);}
 TextView tv(String t,float size,int color){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);return v;}
 LinearLayout box(int o){LinearLayout l=new LinearLayout(this);l.setOrientation(o);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 GradientDrawable round(int c,float r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
 ImageView icon(String name,int size){ImageView v=new ImageView(this);int id=getResources().getIdentifier(name,"drawable",getPackageName());if(id!=0){BitmapDrawable bd=(BitmapDrawable)getDrawable(id);bd.setFilterBitmap(bd.getBitmap().getWidth()>64);v.setImageDrawable(bd);}v.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size)));return v;}
 /* iOS system button: fade on press */
 void fade(View v,Runnable r){v.setOnTouchListener((w,e)->{int a=e.getAction();if(a==0)w.animate().alpha(.3f).setDuration(50).start();else if(a==1||a==3)w.animate().alpha(1).setDuration(250).start();return false;});v.setOnClickListener(w->r.run());}
 /* iOS table cell: grey highlight */
 void cell(View v,int normal,Runnable r){StateListDrawable l=new StateListDrawable();l.addState(new int[]{android.R.attr.state_pressed},new ColorDrawable(sel));l.addState(new int[]{},new ColorDrawable(normal));l.setExitFadeDuration(300);v.setBackground(l);v.setOnClickListener(w->r.run());}
 void stub(String what){Toast.makeText(this,what+" — stub",Toast.LENGTH_SHORT).show();}
 View sep(){View v=new View(this);v.setBackgroundColor(line);v.setLayoutParams(new LinearLayout.LayoutParams(-1,1));return v;}
 void build(){
  boolean dk=(getResources().getConfiguration().uiMode&48)==32; wide=getResources().getConfiguration().orientation==2;
  bg=dk?0xFF000000:0xFFFFFFFF;bg2=dk?0xFF1C1C1E:0xFFF2F2F7;fg=dk?-1:0xFF000000;fg2=0xFF8E8E93;line=dk?0xFF38383A:0xFFC6C6C8;acc=dk?0xFF87B3FF:0xFF2959BA;sel=dk?0xFF3A3A3C:0xFFD1D1D6;
  getWindow().setStatusBarColor(bg2);getWindow().setNavigationBarColor(bg2);getWindow().getDecorView().setSystemUiVisibility(dk?0:8208);
  float wdp=getResources().getConfiguration().screenWidthDp; int sw=dp(Math.max(230,Math.min(320,wdp*.3f)));
  LinearLayout main=box(1);
  LinearLayout bar=box(0);bar.setBackgroundColor(bg2);bar.setPadding(dp(8),0,dp(8),0);
  TextView tog=tv("◧",22,acc);tog.setPadding(dp(8),0,dp(12),0);fade(tog,()->toggle(sw));bar.addView(tog);
  title=tv("",17,fg);title.setTypeface(null,1);title.setGravity(17);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  LinearLayout ac=box(0);ac.addView(icon("defaultaccount",30));if(wide){TextView t=tv(str("select"),15,acc);t.setPadding(dp(6),0,0,0);ac.addView(t);}fade(ac,()->popup(ac,new String[]{"Microsoft account","Local account"}));bar.addView(ac);
  main.addView(bar,-1,dp(48));main.addView(sep());
  content=new FrameLayout(this);content.setBackgroundColor(bg);main.addView(content,new LinearLayout.LayoutParams(-1,0,1));main.addView(sep());
  LinearLayout tb=box(0);tb.setBackgroundColor(bg2);tb.setPadding(dp(4),dp(4),dp(4),dp(4));
  LinearLayout ver=box(0);ver.setBackground(round(bg,6));ver.setPadding(dp(8),0,dp(8),0);ver.addView(icon("defaultprofile",28));TextView vt=tv(str("version"),15,fg2);vt.setGravity(17);ver.addView(vt,new LinearLayout.LayoutParams(0,-2,1));ver.addView(icon("spinnerarrow",22));
  ver.setOnClickListener(w->picker(vt));tb.addView(ver,new LinearLayout.LayoutParams(0,-1,4));
  TextView play=tv(str("play"),17,-1);play.setGravity(17);play.setBackground(round(purple,5));fade(play,()->stub(str("play")));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0,-1,1);pp.leftMargin=dp(4);tb.addView(play,pp);
  main.addView(tb,-1,dp(48));
  sidebar=box(1);sidebar.setGravity(48);sidebar.setBackgroundColor(bg2);fillSide();
  FrameLayout root=new FrameLayout(this);
  if(wide){LinearLayout r=box(0);r.addView(sidebar,sw,-1);View v=new View(this);v.setBackgroundColor(line);r.addView(v,1,-1);r.addView(main,new LinearLayout.LayoutParams(0,-1,1));root.addView(r);}
  else{side=false;root.addView(main);root.addView(sidebar,new FrameLayout.LayoutParams(sw,-1));sidebar.setElevation(dp(12));sidebar.setTranslationX(-sw-dp(16));}
  root.setFitsSystemWindows(true);root.setBackgroundColor(bg2);setContentView(root);show(page,false);}
 void toggle(int w){side=!side;if(!wide){sidebar.animate().translationX(side?0:-w-dp(16)).setDuration(300).setInterpolator(new android.view.animation.DecelerateInterpolator(2)).start();return;}
  android.transition.TransitionManager.beginDelayedTransition((ViewGroup)sidebar.getParent(),new android.transition.ChangeBounds().setDuration(300));sidebar.getLayoutParams().width=side?w:0;sidebar.requestLayout();}
 void fillSide(){sidebar.removeAllViews();TextView h=tv("Neko Launcher",17,fg);h.setTypeface(null,1);h.setGravity(17);sidebar.addView(h,-1,dp(48));sidebar.addView(sep());
  ScrollView sc=new ScrollView(this);LinearLayout l=box(1);sc.addView(l);
  String[][] m={{"News","menunews"},{"Profiles","menuprofiles"},{"Settings","menusettings"},{"controls","menucustomcontrols"},{"jar","menuinstalljar"},{"logs",""}};
  for(int i=0;i<m.length;i++){final int n=i;LinearLayout row=box(0);row.setPadding(dp(16),0,dp(8),0);
   if(m[i][1].isEmpty()){TextView g=tv("⇪",24,acc);g.setGravity(17);row.addView(g,dp(32),dp(32));}else row.addView(icon(m[i][1],32));
   TextView t=tv(str(m[i][0]),16,fg);t.setPadding(dp(14),0,0,0);row.addView(t);
   cell(row,i==page?sel:bg2,()->{if(n<3){show(n,true);fillSide();if(!wide)toggle(sidebar.getWidth());}else stub(str(m[n][0]));});l.addView(row,-1,dp(48));}
  sidebar.addView(sc,new LinearLayout.LayoutParams(-1,0,1));TextView st=tv("JIT: stub",12,fg2);st.setPadding(dp(16),0,0,0);st.setGravity(16);sidebar.addView(st,-1,dp(48));}
 View row(LinearLayout into,String ic,String t,String sub,View right,Runnable r){LinearLayout row=box(0);row.setPadding(dp(16),dp(8),dp(16),dp(8));row.setMinimumHeight(dp(44));
  if(ic!=null){ImageView v=icon(ic,32);((LinearLayout.LayoutParams)v.getLayoutParams()).rightMargin=dp(12);row.addView(v);}
  LinearLayout c=box(1);c.setGravity(3);c.addView(tv(t,16,fg));if(sub.length()>0)c.addView(tv(sub,12,fg2));row.addView(c,new LinearLayout.LayoutParams(0,-2,1));if(right!=null)row.addView(right);
  cell(row,bg,r);into.addView(row,-1,-2);into.addView(sep());return row;}
 void header(LinearLayout l,String t){TextView h=tv(t.toUpperCase(),13,fg2);h.setPadding(dp(16),dp(18),0,dp(6));l.addView(h);l.addView(sep());}
 void show(int p,boolean animate){page=p;content.removeAllViews();ScrollView sc=new ScrollView(this);LinearLayout l=box(1);sc.addView(l);content.addView(sc);
  title.setText(str(p==0?"News":p==1?"Profiles":"Settings"));
  if(p==0){ImageView a=icon("applogo_vector",96);((LinearLayout.LayoutParams)a.getLayoutParams()).gravity=1;l.addView(a);TextView t=tv(str("summary"),15,fg);t.setPadding(dp(20),dp(12),dp(20),dp(12));l.addView(t);}
  else if(p==1){TextView add=tv("＋",24,acc);add.setGravity(5);add.setPadding(0,0,dp(16),0);fade(add,()->popup(add,new String[]{"Vanilla","Fabric / Quilt","Forge"}));l.addView(add);
   header(l,str("instance"));row(l,null,str("gamedir"),"",tv("default  ›",15,fg2),()->stub(str("gamedir")));row(l,null,str("sep"),str("sepd"),new Switch(this),()->{});
   header(l,str("plist"));row(l,"defaultprofile","(Default)","latest-release",tv("›",20,fg2),()->stub("Profile editor"));row(l,"defaultprofile","(Latest Snapshot)","latest-snapshot",tv("›",20,fg2),()->stub("Profile editor"));}
  else settings(l);
  if(animate){sc.setAlpha(0);sc.animate().alpha(1).setDuration(150).start();}}
 void settings(LinearLayout l){JSONArray a=d.optJSONArray("prefs");for(int i=0;i<a.length();i++){final int n=i;JSONObject sec=a.optJSONObject(i);
   TextView arrow=tv("›",20,acc);arrow.setRotation(open[i]?90:0);LinearLayout kids=box(1);
   row(l,null,sec.optString("title"),"",arrow,()->{open[n]=!open[n];arrow.animate().rotation(open[n]?90:0).setDuration(250).start();kids.setVisibility(open[n]?0:8);if(open[n]){kids.setAlpha(0);kids.animate().alpha(1).setDuration(250).start();}});
   JSONArray rs=sec.optJSONArray("rows");for(int j=0;j<rs.length();j++){JSONObject r=rs.optJSONObject(j);String t=r.optString("title"),ty=r.optString("type");View right;
    if(ty.equals("typeSwitch"))right=new Switch(this);
    else if(ty.equals("typeSlider")){SeekBar b=new SeekBar(this);b.setMax(r.optInt("max")-r.optInt("min"));b.setProgress(b.getMax()/2);b.setLayoutParams(new LinearLayout.LayoutParams(dp(150),-2));right=b;}
    else right=tv("›",20,fg2);
    row(kids,null,t,r.optString("detail"),right,()->{if(right instanceof Switch)((Switch)right).toggle();else stub(t);});}
   kids.setVisibility(open[i]?0:8);l.addView(kids);}}
 void popup(View anchor,String[] items){LinearLayout l=box(1);l.setBackground(round(bg2,13));PopupWindow w=new PopupWindow(l,dp(260),-2,true);
  for(String it:items){TextView t=tv(it,16,fg);t.setPadding(dp(16),dp(12),dp(16),dp(12));fade(t,()->{w.dismiss();stub(it);});l.addView(t,-1,-2);l.addView(sep());}
  w.setElevation(dp(16));w.showAsDropDown(anchor,0,dp(4));l.setAlpha(0);l.setScaleX(.8f);l.setScaleY(.8f);l.setPivotX(dp(230));l.setPivotY(0);l.animate().alpha(1).scaleX(1).scaleY(1).setDuration(220).start();}
 void picker(TextView target){Dialog g=new Dialog(this);g.requestWindowFeature(1);LinearLayout l=box(1);l.setBackgroundColor(bg2);TextView done=tv("Done",17,acc);done.setPadding(dp(16),dp(10),dp(16),dp(10));done.setGravity(5);l.addView(done,-1,-2);
  String[] v={"(Default)","(Latest Snapshot)"};NumberPicker p=new NumberPicker(this);p.setMaxValue(1);p.setDisplayedValues(v);p.setDescendantFocusability(393216);l.addView(p,-1,dp(160));
  fade(done,()->{target.setText(v[p.getValue()]);target.setTextColor(fg);g.dismiss();});g.setContentView(l);g.show();Window w=g.getWindow();w.setGravity(80);w.setLayout(-1,-2);w.setWindowAnimations(android.R.style.Animation_InputMethod);}
}
