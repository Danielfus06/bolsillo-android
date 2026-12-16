package es.bolsillo.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.InputType;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainActivity extends Activity {
 int BG,INK,MUTED,SURFACE,SOFT,ACCENT,LINE,POSITIVE,NEGATIVE,TRACK;
 boolean dark,large;
 static final int BLUE=0xff254fdc, MINT=0xff63e0cd, CORAL=0xffffab90;
 static final String[] THEMES={"Predeterminado del dispositivo","Modo claro","Modo oscuro"};
 int themeChoice;
 @Override protected void attachBaseContext(Context base){
  super.attachBaseContext(base);
  themeChoice=base.getSharedPreferences("appearance",MODE_PRIVATE).getInt("theme",0);
  if(themeChoice==1 || themeChoice==2){
   // Override only the night bits, leaving locale, font scale and screen size to Android.
   Configuration override=new Configuration();
   override.uiMode=themeChoice==2?Configuration.UI_MODE_NIGHT_YES:Configuration.UI_MODE_NIGHT_NO;
   applyOverrideConfiguration(override);
  }else themeChoice=0;
 }
 void palette(){
  android.content.res.Configuration config=getResources().getConfiguration();
  dark=(config.uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
  large=config.fontScale>1.3f || config.screenWidthDp<355;
  BG=dark?0xff0b1221:0xfff3f6fb; INK=dark?0xfff2f6ff:0xff11213d;
  SURFACE=dark?0xff151f34:Color.WHITE; MUTED=dark?0xffadbed8:0xff53637e;
  SOFT=dark?0xff233454:0xffe6edff; ACCENT=dark?0xffaac2ff:0xff214acb;
  LINE=dark?0xff31425c:0xffd9e1ef; TRACK=dark?0xff1d2b44:0xffe5eaf4;
  POSITIVE=dark?MINT:0xff007361; NEGATIVE=dark?CORAL:0xffb33541;
 }
 static final String[] CATS={"Comida y bebida","Compras","Transporte","Hogar","Ocio","Salud","Viajes","Suscripciones","Otros"};
 static final boolean LOCAL=CloudConfig.URL.isEmpty();
 static final String[] INCOME_CATS={LOCAL?"Nómina":"Nómina (sin asignar)",LOCAL?"Extra":"Extra (sin asignar)","Ventas","Regalos","Reembolsos","Otros ingresos","Nómina Jesús","Nómina Ivana","Extra Jesús","Extra Ivana"};
 static final int[] EXPENSE_ICONS={R.drawable.line_food,R.drawable.line_bag,R.drawable.line_car,R.drawable.line_house,R.drawable.line_play,R.drawable.line_health,R.drawable.line_plane,R.drawable.line_repeat,R.drawable.line_more};
 static final int[] INCOME_ICONS={R.drawable.line_work,R.drawable.line_extra,R.drawable.line_bag,R.drawable.line_gift,R.drawable.line_return,R.drawable.line_add,R.drawable.line_work,R.drawable.line_work,R.drawable.line_extra,R.drawable.line_extra};
 static final int[] COLORS={0xff305cf1,0xff009584,0xffe17a31,0xff8553da,0xffcb4679,0xff167ba5,0xff4664dd,0xff0b9a91,0xffaf6624,0xffa34393};
 ExpenseDb db; LinearLayout root,body; String screen="new"; YearMonth month=YearMonth.now(); int period=PeriodTotals.MONTH;
 EditText concept,amount; int selected=0; LocalDate date=LocalDate.now(); String editId=null; Button dateButton;
 ArrayList<Button> chips=new ArrayList<>(); String pendingExport; String pendingMime;
 String draftConcept="",draftAmount=""; int draftCat=0; LocalDate draftDate=LocalDate.now(); String draftId=null;
 long draftBase=-1;String draftKind="expense";int summaryMode=0,kindFilter=0;
 SyncManager sync;TextView syncStatus,brandTag,headerSync;Button conflictButton;boolean shownLogin;
 final Handler syncHandler=new Handler(Looper.getMainLooper());
 final Runnable syncTick=new Runnable(){public void run(){sync.sync();syncHandler.postDelayed(this,8000);}};
 final SyncManager.Listener syncListener=changed->{if(isFinishing()||isDestroyed())return;updateSyncStatus();if(screen.equals("settings")&&shownLogin!=sync.signedIn())render();else if(changed&&screen.equals("summary")){ScrollView scroll=(ScrollView)body.getParent();int y=scroll.getScrollY();render();body.post(()->((ScrollView)body.getParent()).scrollTo(0,y));}else if(changed&&screen.equals("history"))fillHistory();};
 @Override protected void onResume(){super.onResume();if(LOCAL)return;sync.listen(syncListener);syncHandler.post(syncTick);updateSyncStatus();}
 @Override protected void onPause(){syncHandler.removeCallbacks(syncTick);sync.unlisten(syncListener);super.onPause();}
 int filter=0; EditText search; LinearLayout historyList; TextView historyTotal;
 @Override public void onCreate(Bundle b){super.onCreate(b);palette();
  db=new ExpenseDb(this);sync=SyncManager.get(this);getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);if(b!=null){draftBase=b.getLong("draftBase",-1);draftKind=b.getString("kind","expense");summaryMode=b.getInt("summaryMode",0);kindFilter=b.getInt("kindFilter",0);screen=b.getString("screen","new");period=b.getInt("period",PeriodTotals.MONTH);month=YearMonth.parse(b.getString("month",YearMonth.now().toString()));draftConcept=b.getString("concept","");draftAmount=b.getString("amount","");draftCat=b.getInt("cat");draftDate=LocalDate.parse(b.getString("date",LocalDate.now().toString()));draftId=b.getString("id");pendingExport=b.getString("export");}render();
  if(Build.VERSION.SDK_INT>=30 && getWindow().getInsetsController()!=null){
   int bars=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
   getWindow().getInsetsController().setSystemBarsAppearance(dark?0:bars,bars);
  }
 }
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);navigate("new");}
 @Override protected void onSaveInstanceState(Bundle b){captureDraft();b.putLong("draftBase",draftBase);b.putString("kind",draftKind);b.putInt("summaryMode",summaryMode);b.putInt("kindFilter",kindFilter);b.putString("screen",screen);b.putInt("period",period);b.putString("month",month.toString());b.putString("concept",draftConcept);b.putString("amount",draftAmount);b.putInt("cat",draftCat);b.putString("date",draftDate.toString());b.putString("id",draftId);b.putString("export",pendingExport);super.onSaveInstanceState(b);}
 @Override protected void onDestroy(){db.close();super.onDestroy();}
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 Drawable icon(int res,int color,int size){
  Drawable d=getDrawable(res).mutate();d.setTint(color);d.setBounds(0,0,dp(size),dp(size));return d;
 }
 Drawable touch(int fill,int radius,int border){
  GradientDrawable shape=bg(fill,radius);
  if(border!=0)shape.setStroke(Math.max(1,dp(1)),border);
  return new RippleDrawable(ColorStateList.valueOf(dark?0x40b8caff:0x282954c8),shape,bg(Color.WHITE,radius));
 }
 TextView text(String s,int size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
  t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));
  t.setFontFeatureSettings("tnum");t.setIncludeFontPadding(false);
  if(size>=22){t.setTypeface(Typeface.DEFAULT_BOLD);t.setLetterSpacing(-.035f);}
  return t;
 }
 void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 void line(LinearLayout parent){View v=new View(this);v.setBackgroundColor(LINE);parent.addView(v,new LinearLayout.LayoutParams(-1,Math.max(1,dp(.6f))));}
 void label(LinearLayout l,String s){gap(l,14);l.addView(text(s,14,INK,true));gap(l,6);}
 Button button(String s,boolean primary,Runnable action){
  Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(15);
  b.setTextColor(primary?Color.WHITE:ACCENT);b.setTypeface(Typeface.create("sans-serif-medium",0));
  b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setMinWidth(0);b.setMinimumWidth(0);
  b.setPadding(dp(12),dp(10),dp(12),dp(10));b.setStateListAnimator(null);
  b.setBackground(touch(primary?BLUE:SOFT,14,0));b.setOnClickListener(v->action.run());return b;
 }
 LinearLayout card(LinearLayout parent){
  LinearLayout c=column();c.setPadding(dp(18),dp(18),dp(18),dp(18));c.setBackground(bg(SURFACE,20));
  parent.addView(c,new LinearLayout.LayoutParams(-1,-2));return c;
 }
 void captureDraft(){if(screen.equals("new")&&concept!=null){draftConcept=concept.getText().toString();draftAmount=amount.getText().toString();draftCat=selected;draftDate=date;draftId=editId;}}
 void clearDraft(){draftConcept="";draftAmount="";draftCat=0;draftDate=LocalDate.now();draftId=null;draftBase=-1;draftKind="expense";concept=null;amount=null;}
 void navigate(String s){captureDraft();hideKeyboard();screen=s;render();}
 void hideKeyboard(){View f=getCurrentFocus();if(f!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(f.getWindowToken(),0);}
 void render(){root=column();root.setBackgroundColor(BG);root.setFitsSystemWindows(true);setContentView(root);root.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
  LinearLayout top=row();top.setPadding(dp(18),dp(4),dp(18),dp(4));top.setMinimumHeight(dp(56));
  ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.icon);
  mark.setBackground(bg(BLUE,10));mark.setClipToOutline(true);top.addView(mark,new LinearLayout.LayoutParams(dp(32),dp(32)));
  TextView brand=text("Bolsillo",21,INK,true);brand.setLetterSpacing(-.035f);brand.setTypeface(Typeface.DEFAULT_BOLD);
  brand.setPadding(dp(9),0,dp(4),0);brand.setSingleLine();brand.setAutoSizeTextTypeUniformWithConfiguration(14,large?20:21,1,android.util.TypedValue.COMPLEX_UNIT_DIP);brand.setMinimumHeight(dp(34));brand.setGravity(Gravity.CENTER_VERTICAL);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  boolean linked=!LOCAL&&!db.owner().isEmpty();brandTag=text(linked?"Compartido":"Personal",12,MUTED,true);
  brandTag.setCompoundDrawables(icon(linked?R.drawable.line_people:R.drawable.line_person,MUTED,17),null,null,null);
  if(large){
   brandTag.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,15);
   brand.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,20);
  }
  brandTag.setCompoundDrawablePadding(dp(6));brandTag.setGravity(Gravity.CENTER_VERTICAL|Gravity.END);
  LinearLayout account=column();account.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);account.setMinimumHeight(dp(48));
  account.addView(brandTag,new LinearLayout.LayoutParams(-2,-2));headerSync=null;
  {headerSync=text(sync.status,11,MUTED,false);if(large)headerSync.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,13);headerSync.setMaxLines(1);headerSync.setEllipsize(android.text.TextUtils.TruncateAt.END);headerSync.setVisibility(linked?View.VISIBLE:View.GONE);headerSync.setGravity(Gravity.END);account.addView(headerSync);}
  account.setFocusable(true);account.setBackground(touch(Color.TRANSPARENT,10,0));account.setOnClickListener(v->navigate("settings"));
  top.addView(account,new LinearLayout.LayoutParams(dp(large?146:166),-2));root.addView(top);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);body=column();int side=Math.max(16,(getResources().getConfiguration().screenWidthDp-600)/2);body.setPadding(dp(side),dp(6),dp(side),dp(24));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  if(screen.equals("new"))newForm();else if(screen.equals("summary"))summary();else if(screen.equals("history"))history();else settings();
  line(root);LinearLayout nav=row();nav.setBackgroundColor(SURFACE);nav.setPadding(dp(2),dp(4),dp(2),dp(4));
  String[] ids={"new","summary","history","settings"},names={"Añadir","Resumen","Movimientos","Ajustes"};
  int[] symbols={R.drawable.line_add,R.drawable.line_chart,R.drawable.line_list,R.drawable.line_settings};
  for(int i=0;i<ids.length;i++){
   final String target=ids[i];boolean active=screen.equals(target);int color=active?ACCENT:MUTED;
   LinearLayout item=column();item.setGravity(Gravity.CENTER);item.setMinimumHeight(dp(60));
   ImageView iv=new ImageView(this);iv.setImageDrawable(icon(symbols[i],color,23));iv.setPadding(0,dp(4),0,dp(4));
   if(active)iv.setBackground(bg(SOFT,16));item.addView(iv,new LinearLayout.LayoutParams(dp(52),dp(31)));
   TextView b=text(names[i],12,color,active);b.setGravity(Gravity.CENTER);b.setSingleLine();
   b.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   item.addView(b,new LinearLayout.LayoutParams(-1,dp(22)));item.setSelected(active);
   item.setFocusable(true);item.setBackground(touch(Color.TRANSPARENT,14,0));item.setOnClickListener(v->navigate(target));
   nav.addView(item,new LinearLayout.LayoutParams(0,-2,i==2?1.32f:1));
  }root.addView(nav);
 }
 void heading(String title){body.addView(text(title,26,INK,true));gap(body,14);}
 EditText input(String hint,int type){
  EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(16);e.setTextColor(INK);e.setHintTextColor(MUTED);
  e.setHint(hint);e.setInputType(type);e.setMinimumHeight(dp(52));e.setPadding(dp(14),dp(10),dp(14),dp(10));
  e.setBackground(touch(SURFACE,13,LINE));e.setOnFocusChangeListener((v,focus)->v.setBackground(touch(SURFACE,13,focus?ACCENT:LINE)));return e;
 }
 void newForm(){editId=draftId;selected=draftCat;date=draftDate;if(editId!=null)heading(incomeForm()?"Editar ingreso":"Editar gasto");if(editId==null)choiceTabs(new String[]{"Gasto","Ingreso"},incomeForm()?1:0,i->{captureDraft();draftKind=i==1?"income":"expense";draftCat=i==1&&!LOCAL?6:0;render();});LinearLayout c=column();body.addView(c);
  LinearLayout money=row();money.setGravity(Gravity.CENTER);money.setBackground(bg(SURFACE,18));
  money.setPadding(dp(16),dp(4),dp(16),dp(4));
  amount=input("0,00",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
  amount.setContentDescription("Importe en euros");amount.setBackground(null);amount.setOnFocusChangeListener(null);
  amount.setPadding(0,0,0,0);amount.setTextSize(large?30:40);amount.setTypeface(Typeface.DEFAULT_BOLD);
  amount.setText(draftAmount);amount.setTextColor(INK);amount.setHintTextColor(MUTED);
  amount.setMinimumHeight(dp(68));money.addView(amount,new LinearLayout.LayoutParams(0,-2,1));
  money.addView(text("€",28,ACCENT,true));c.addView(money);
  label(c,"Concepto");concept=input(incomeForm()?"¿De dónde viene el ingreso?":"¿En qué has gastado?",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);concept.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});concept.setText(draftConcept);c.addView(concept,new LinearLayout.LayoutParams(-1,-2));
  label(c,"Categoría");chips.clear();
  int[] order=incomeForm()?(editId!=null&&selected<2?new int[]{6,7,8,9,2,3,4,5,selected}:new int[]{6,7,8,9,2,3,4,5}):new int[]{0,1,2,3,4,5,6,7,8};
  if(LOCAL&&incomeForm())order=selected>=6?new int[]{0,1,2,3,4,5,selected}:new int[]{0,1,2,3,4,5};
  int columns=large?2:(incomeForm()?2:3);
  for(int start=0;start<order.length;start+=columns){LinearLayout line=row();line.setBaselineAligned(false);for(int j=0;j<columns;j++){
   if(start+j>=order.length){line.addView(new View(this),new LinearLayout.LayoutParams(0,dp(66),1));continue;}
   final int i=order[start+j];Button b=button(formCats()[i],false,()->{selected=i;updateChips();});
   b.setTag(i);b.setTextSize(incomeForm()?13:12);b.setMinHeight(dp(62));b.setMinimumHeight(dp(62));b.setCompoundDrawablePadding(dp(4));
   b.setPadding(dp(3),dp(8),dp(3),dp(8));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
   p.height=ViewGroup.LayoutParams.MATCH_PARENT;p.setMargins(dp(3),dp(3),dp(3),dp(3));line.addView(b,p);chips.add(b);
  }c.addView(line);}updateChips();
  label(c,"Fecha");dateButton=button(dateLabel(date),false,()->new DatePickerDialog(this,(view,y,m,d)->{date=LocalDate.of(y,m+1,d);dateButton.setText(dateLabel(date));},date.getYear(),date.getMonthValue()-1,date.getDayOfMonth()).show());dateButton.setCompoundDrawables(icon(R.drawable.line_calendar,ACCENT,20),null,icon(R.drawable.line_right,ACCENT,16),null);dateButton.setBackground(touch(SURFACE,13,LINE));c.addView(dateButton,new LinearLayout.LayoutParams(-1,-2));gap(c,14);c.addView(button(incomeForm()?"Revisar ingreso  →":"Revisar gasto  →",true,()->review()),new LinearLayout.LayoutParams(-1,-2));
  if(editId!=null){gap(c,8);c.addView(button("Cancelar edición",false,()->{clearDraft();render();}));}
  body.setFocusableInTouchMode(true);body.requestFocus();
 }
 String dateLabel(LocalDate d){return d.equals(LocalDate.now())?"Hoy · "+d.format(DateTimeFormatter.ofPattern("d MMM",new Locale("es","ES"))):d.format(DateTimeFormatter.ofPattern("d MMM yyyy",new Locale("es","ES")));}
 void updateChips(){
  for(Button chip:chips){
   int id=(Integer)chip.getTag();boolean active=id==selected;
   chip.setSelected(active);chip.setBackground(touch(active?SOFT:SURFACE,13,active?ACCENT:0));
   chip.setTextColor(active?ACCENT:INK);int glyph=(incomeForm()?INCOME_ICONS:EXPENSE_ICONS)[id];
   chip.setCompoundDrawables(null,icon(glyph,active?ACCENT:dark?INK:COLORS[id],21),null,null);
   chip.setContentDescription(formCats()[id]+(active?", seleccionada":""));
  }
 }
 void review(){String name=concept.getText().toString().trim();if(name.isEmpty()){concept.setError("Escribe el concepto");concept.requestFocus();return;}long cents;try{cents=Money.parse(amount.getText().toString());}catch(Exception ex){amount.setError(ex.getMessage());amount.requestFocus();return;}hideKeyboard();ExpenseDb.Entry e=new ExpenseDb.Entry(editId==null?UUID.randomUUID().toString():editId,name,cents,selected,date.toString(),draftKind);new AlertDialog.Builder(this).setTitle(incomeForm()?"¿Guardamos este ingreso?":"¿Guardamos este gasto?").setMessage(Money.format(cents)+"\n\n"+name+"\n"+formCats()[selected]+"\n"+dateLabel(date)).setNegativeButton("Volver",null).setPositiveButton("Guardar",(d,w)->{try{db.save(e,draftBase);sync.sync();month=YearMonth.from(date);period=PeriodTotals.MONTH;summaryMode=0;clearDraft();screen="summary";render();toast(e.kind.equals("income")?"Ingreso guardado":"Gasto guardado");}catch(Exception ex){error("No se ha podido guardar. Tu formulario sigue disponible.");}}).show();}
 ArrayList<ExpenseDb.Entry> periodEntries(){ArrayList<ExpenseDb.Entry> es=new ArrayList<>();PeriodTotals range=new PeriodTotals(period,month,CATS.length);for(ExpenseDb.Entry e:db.all())if(range.includes(e.date))es.add(e);return es;}
 void periodPicker(){
  choiceTabs(new String[]{"Mes","Año","Siempre"},period,i->{period=i;render();});
  if(period==PeriodTotals.ALL){body.addView(text("Todo el historial",15,MUTED,true));gap(body,12);return;}
  boolean annual=period==PeriodTotals.YEAR;
  LinearLayout r=row();
  for(int direction:new int[]{-1,1}){
   if(direction==1){
    String title=annual?"Año "+month.getYear():month.format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","ES")));
    TextView t=text(title,17,INK,true);t.setGravity(Gravity.CENTER);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
   }
   Button step=button("",false,()->{month=annual?month.plusYears(direction):month.plusMonths(direction);render();});
   step.setPadding(dp(13),0,dp(13),0);step.setCompoundDrawables(icon(direction<0?R.drawable.line_left:R.drawable.line_right,ACCENT,22),null,null,null);
   step.setBackground(touch(SURFACE,24,0));step.setContentDescription((annual?"Año":"Mes")+(direction<0?" anterior":" siguiente"));
   r.addView(step,new LinearLayout.LayoutParams(dp(48),dp(48)));
  }
  body.addView(r);gap(body,10);
 }
 boolean incomeForm(){return draftKind.equals("income");}
 String[] formCats(){return incomeForm()?INCOME_CATS:CATS;}
 String categoryName(ExpenseDb.Entry e){return (e.kind.equals("income")?INCOME_CATS:CATS)[e.category];}
 interface Choice {void select(int index);}
 void choiceTabs(String[] labels,int active,Choice action){
  LinearLayout r=row();r.setBackground(bg(TRACK,16));r.setPadding(dp(3),dp(3),dp(3),dp(3));
  for(int i=0;i<labels.length;i++){
   final int index=i;boolean on=i==active;
   Button b=button(labels[i],false,()->action.select(index));b.setTextSize(14);b.setSelected(on);
   b.setTextColor(on?ACCENT:MUTED);b.setBackground(touch(on?SURFACE:Color.TRANSPARENT,13,0));
   b.setPadding(dp(2),dp(5),dp(2),dp(5));b.setContentDescription(labels[i]+(on?", seleccionado":""));
   r.addView(b,new LinearLayout.LayoutParams(0,-2,1));
  }
  body.addView(r);gap(body,10);
 }
 // The folded edge echoes the launcher mark without competing with the amount.
 class PocketDetail extends Drawable {
  final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
  public void draw(Canvas canvas){
   int w=getBounds().width();canvas.save();canvas.translate(w-dp(82),dp(13));
   pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(dp(1.5f));pen.setColor(0x235fe8da);
   for(int i=0;i<4;i++){
    Path fold=new Path();fold.moveTo(0,dp(15));fold.lineTo(dp(58),0);fold.lineTo(dp(58),dp(15));
    fold.cubicTo(dp(58),dp(53),0,dp(53),0,dp(15));canvas.drawPath(fold,pen);canvas.translate(-dp(6),dp(4));
   }
   canvas.restore();
  }
  public void setAlpha(int a){pen.setAlpha(a);}
  public void setColorFilter(ColorFilter filter){pen.setColorFilter(filter);}
  public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
 void summary(){
  heading("Resumen");periodPicker();
  choiceTabs(new String[]{"Balance","Gastos","Ingresos"},summaryMode,i->{summaryMode=i;render();});
  PeriodTotals stats=new PeriodTotals(period,month,CATS.length);ArrayList<ExpenseDb.Entry> entries=new ArrayList<>();
  for(ExpenseDb.Entry e:db.all()){stats.add(e.date,e.cents,e.category,e.kind.equals("income"));if(stats.includes(e.date)&&(summaryMode==0||(summaryMode==2)==e.kind.equals("income")))entries.add(e);}
  long amount=summaryMode==0?stats.balance():summaryMode==2?stats.income:stats.total;
  LinearLayout hero=card(body);
  int base=0xff102853;
  GradientDrawable panel=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{base,0xff183c7b});
  panel.setCornerRadius(dp(20));hero.setBackground(new LayerDrawable(new Drawable[]{panel,new PocketDetail()}));
  hero.addView(text(summaryMode==0?"Balance del periodo":summaryMode==2?"Total ingresado":"Total gastado",14,0xffd5e4ff,true));gap(hero,5);
  TextView total=text(Money.format(amount),36,amount<0?CORAL:Color.WHITE,true);total.setSingleLine();
  total.setAutoSizeTextTypeUniformWithConfiguration(12,36,1,android.util.TypedValue.COMPLEX_UNIT_SP);
  hero.addView(total,new LinearLayout.LayoutParams(-1,dp(52)));gap(hero,10);
  if(summaryMode==0){
   LinearLayout pair=large?column():row();
   for(boolean incoming:new boolean[]{true,false}){
    LinearLayout group=column();TextView name=text(incoming?"Ingresos":"Gastos",13,Color.WHITE,true);
    name.setCompoundDrawables(icon(incoming?R.drawable.line_inflow:R.drawable.line_outflow,incoming?MINT:CORAL,17),null,null,null);
    name.setCompoundDrawablePadding(dp(5));group.addView(name);gap(group,4);
    group.addView(text(Money.format(incoming?stats.income:stats.total),17,incoming?MINT:CORAL,true));
    pair.addView(group,large?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));
    if(large&&incoming)gap(pair,8);
   }
   hero.addView(pair);
  }else hero.addView(text(entries.size()==1?(summaryMode==2?"1 ingreso registrado":"1 gasto registrado"):entries.size()+(summaryMode==2?" ingresos registrados":" gastos registrados"),14,0xffd5e4ff,false));
  gap(body,14);
  if(summaryMode!=0){
   LinearLayout c=card(body);c.addView(text(summaryMode==2?"Origen de los ingresos":"Gastos por categoría",19,INK,true));gap(c,10);
   long[] sums=summaryMode==2?stats.incomeCategories:stats.categories;String[] names=summaryMode==2?INCOME_CATS:CATS;
   c.addView(new Chart(sums,false,names),new LinearLayout.LayoutParams(-1,dp(210)));
   if(entries.isEmpty())c.addView(text("No hay movimientos de este tipo en el periodo.",14,MUTED,false));
   else for(int i=0;i<names.length;i++)if(sums[i]>0){LinearLayout line=large?column():row();TextView key=text(names[i],14,INK,true);key.setCompoundDrawables(icon((summaryMode==2?INCOME_ICONS:EXPENSE_ICONS)[i],COLORS[i],20),null,null,null);key.setCompoundDrawablePadding(dp(8));line.addView(key,large?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));line.addView(text(Money.format(sums[i])+" · "+Math.round(sums[i]*100.0/amount)+"%",12,INK,false));c.addView(line);gap(c,12);}
   gap(body,16);
  }
  LinearLayout trends=card(body);trends.addView(text(period==PeriodTotals.ALL?"Por años":period==PeriodTotals.YEAR?"Los doce meses del año":"Últimos seis meses",19,INK,true));gap(trends,12);
  if(stats.buckets.isEmpty())trends.addView(text("La evolución comienza con tu primer movimiento.",14,MUTED,false));
  else{
   int n=stats.buckets.size(),index=0;String[] labels=new String[n];long[] expenses=new long[n],incomes=new long[n];
   for(String key:stats.buckets.keySet()){labels[index]=period==PeriodTotals.ALL?key:YearMonth.parse(key).format(DateTimeFormatter.ofPattern("MMM",new Locale("es","ES")));expenses[index]=stats.buckets.get(key);incomes[index]=stats.incomeBuckets.get(key);index++;}
   if(summaryMode==0){
    LinearLayout legend=row();
    for(boolean plus:new boolean[]{true,false}){
     TextView key=text(plus?"Ingresos":"Gastos",13,INK,true);GradientDrawable swatch=bg(plus?POSITIVE:NEGATIVE,3);
     swatch.setBounds(0,0,dp(10),dp(10));key.setCompoundDrawables(swatch,null,null,null);key.setCompoundDrawablePadding(dp(6));
     legend.addView(key,new LinearLayout.LayoutParams(0,-2,1));
    }trends.addView(legend);
   }
   HorizontalScrollView graph=new HorizontalScrollView(this);graph.setFillViewport(true);View plot=summaryMode==0?new BalanceChart(incomes,expenses,labels):new Chart(summaryMode==2?incomes:expenses,true,labels);graph.addView(plot,new FrameLayout.LayoutParams(dp(Math.max(252,n*(summaryMode==0?44:76))),dp(190)));trends.addView(graph,new LinearLayout.LayoutParams(-1,dp(190)));
   if(n*(summaryMode==0?44:76)>Math.min(600,getResources().getConfiguration().screenWidthDp-68))trends.addView(text("Desliza el gráfico para ver todos los periodos.",12,MUTED,false));
   {gap(trends,16);for(String key:stats.buckets.keySet()){
    String name=period==PeriodTotals.ALL?key:YearMonth.parse(key).format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","ES")));long out=stats.buckets.get(key),in=stats.incomeBuckets.get(key);
    line(trends);gap(trends,12);trends.addView(text(name,15,INK,true));gap(trends,5);
    if(summaryMode==0){balanceLine(trends,"Ingresos",in);balanceLine(trends,"Gastos",out);balanceLine(trends,"Balance",Math.subtractExact(in,out));}
    else balanceLine(trends,summaryMode==2?"Ingresos":"Gastos",summaryMode==2?in:out);gap(trends,14);
   }}
  }
  gap(body,20);body.addView(button("Ver movimientos del periodo",false,()->{kindFilter=summaryMode;filter=0;navigate("history");}));
  if(!entries.isEmpty()){gap(body,18);body.addView(text("Últimos movimientos",19,INK,true));gap(body,10);for(int i=0;i<Math.min(3,entries.size());i++)expenseRow(body,entries.get(i));}
 }
 void balanceLine(LinearLayout parent,String name,long value){
  LinearLayout r=large?column():row();
  r.addView(text(name,14,MUTED,false),large?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));
  r.addView(text(Money.format(value),15,value<0?NEGATIVE:INK,true));parent.addView(r);gap(parent,4);
 }
 class BalanceChart extends View {
  final long[] in,out;final String[] labels;final Paint paint=new Paint(3);
  BalanceChart(long[] income,long[] expenses,String[] names){super(MainActivity.this);in=income;out=expenses;labels=names;StringBuilder desc=new StringBuilder("Evolución de ingresos, gastos y balance. ");for(int i=0;i<in.length;i++)desc.append(labels[i]).append(": ingresos ").append(Money.format(in[i])).append(", gastos ").append(Money.format(out[i])).append(", balance ").append(Money.format(Math.subtractExact(in[i],out[i]))).append(". ");setContentDescription(desc.toString());setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
  protected void onDraw(Canvas c){super.onDraw(c);long max=0;for(int i=0;i<in.length;i++)max=Math.max(max,Math.max(in[i],out[i]));float step=getWidth()/(float)Math.max(1,in.length),base=getHeight()-dp(28),height=getHeight()-dp(48);
   paint.setColor(LINE);paint.setStrokeWidth(Math.max(1,dp(.6f)));
   for(int level=0;level<=3;level++){float y=base-height*level/3; c.drawLine(0,y,getWidth(),y,paint);}
   for(int i=0;i<in.length;i++){
   for(int side=0;side<2;side++){long value=side==0?in[i]:out[i];float h=max==0?0:(float)(value/(double)max)*height;float x=i*step+dp(10)+side*(step/2-dp(6));paint.setColor(side==0?POSITIVE:NEGATIVE);if(value>0)c.drawRoundRect(x,base-Math.max(dp(2),h),x+step/2-dp(12),base,dp(4),dp(4),paint);}
   paint.setColor(MUTED);paint.setTextSize(dp(11));paint.setTextAlign(Paint.Align.CENTER);c.drawText(labels[i],i*step+step/2,getHeight()-dp(7),paint);
  }}
 }
 void expenseRow(LinearLayout parent,ExpenseDb.Entry e){
  boolean income=e.kind.equals("income");LinearLayout r=row();r.setMinimumHeight(dp(72));r.setFocusable(true);
  r.setPadding(dp(6),dp(13),dp(5),dp(13));r.setBackground(touch(Color.TRANSPARENT,12,0));
  ImageView glyph=new ImageView(this);glyph.setImageDrawable(icon((income?INCOME_ICONS:EXPENSE_ICONS)[e.category],dark?INK:COLORS[e.category],23));
  r.addView(glyph,new LinearLayout.LayoutParams(dp(24),dp(24)));
  LinearLayout info=column();info.setPadding(dp(12),0,dp(8),0);info.addView(text(e.concept,16,INK,true));gap(info,4);
  info.addView(text(categoryName(e)+" · "+LocalDate.parse(e.date).format(DateTimeFormatter.ofPattern("dd MMM yy",new Locale("es","ES"))),12,MUTED,false));
  r.addView(info,new LinearLayout.LayoutParams(0,-2,1));
  String value=(income?"+":"−")+Money.format(e.cents);
  TextView price=text(value,16,income?POSITIVE:INK,true);
  if(large||value.length()>12){gap(info,5);info.addView(price);}else r.addView(price);
  ImageView edit=new ImageView(this);edit.setImageDrawable(icon(R.drawable.line_edit,MUTED,16));edit.setPadding(dp(9),0,0,0);
  r.addView(edit,new LinearLayout.LayoutParams(dp(25),dp(16)));
  r.setContentDescription(e.concept+", "+(income?"Ingreso":"Gasto")+", "+Money.format(e.cents)+", "+categoryName(e)+", "+e.date+". Toca para editar o eliminar.");
  r.setOnClickListener(v->details(e));parent.addView(r);line(parent);
 }
 void details(ExpenseDb.Entry e){final long viewedVersion=db.version(e.id);new AlertDialog.Builder(this).setTitle(e.concept).setMessage((e.kind.equals("income")?"Ingreso":"Gasto")+" · "+Money.format(e.cents)+"\n"+categoryName(e)+"\n"+dateLabel(LocalDate.parse(e.date))).setPositiveButton("Editar",(d,w)->{draftConcept=e.concept;draftAmount=Money.input(e.cents);draftCat=e.category;draftDate=LocalDate.parse(e.date);draftId=e.id;draftKind=e.kind;draftBase=viewedVersion;screen="new";render();}).setNeutralButton("Eliminar",(d,w)->new AlertDialog.Builder(this).setTitle(e.kind.equals("income")?"¿Eliminar este ingreso?":"¿Eliminar este gasto?").setMessage(e.concept+" · "+Money.format(e.cents)).setNegativeButton("Cancelar",null).setPositiveButton("Eliminar",(a,b)->{try{db.delete(e.id,viewedVersion);sync.sync();render();toast("Movimiento eliminado");}catch(Exception ex){error("No se pudo eliminar el movimiento.");}}).show()).setNegativeButton("Cerrar",null).show();}
 boolean matchesFilter(ExpenseDb.Entry e){boolean income=e.kind.equals("income");if(kindFilter>0&&(kindFilter==2)!=income)return false;if(filter==0)return true;if(kindFilter>0)return e.category==filter-1;return income?filter==CATS.length+e.category+1:filter==e.category+1;}
 void history(){
  heading("Movimientos");periodPicker();choiceTabs(new String[]{"Todos","Gastos","Ingresos"},kindFilter,i->{kindFilter=i;filter=0;render();});
  LinearLayout filters=large?column():row();body.addView(filters);
  search=input("Buscar concepto…",InputType.TYPE_CLASS_TEXT);search.setCompoundDrawables(icon(R.drawable.line_search,MUTED,20),null,null,null);search.setCompoundDrawablePadding(dp(6));search.setTextSize(14);search.setPadding(dp(10),dp(10),dp(5),dp(10));filters.addView(search,large?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1.35f));
  Spinner spinner=new Spinner(this);ArrayList<String> options=new ArrayList<>();options.add("Todas las categorías");if(kindFilter!=2)for(String c:CATS)options.add(kindFilter==0?"Gastos · "+c:c);if(kindFilter!=1){
   int count=INCOME_CATS.length;
   if(LOCAL){
    count=6;
    for(ExpenseDb.Entry e:db.all())if(e.kind.equals("income")&&e.category>=6){count=INCOME_CATS.length;break;}
   }
   for(int i=0;i<count;i++)options.add(kindFilter==0?"Ingresos · "+INCOME_CATS[i]:INCOME_CATS[i]);
  }
  spinner.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,options){
   @Override public View getView(int position,View convertView,ViewGroup parent){
    TextView title=text(position==0?"Categoría":getItem(position),14,INK,true);
    title.setPadding(dp(9),0,0,0);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);return title;
   }
  });if(filter>=options.size())filter=0;spinner.setSelection(filter);spinner.setMinimumHeight(dp(52));filters.addView(spinner,large?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));
  historyTotal=text("",14,INK,true);historyTotal.setLineSpacing(dp(4),1);historyTotal.setPadding(dp(14),dp(12),dp(14),dp(12));historyTotal.setBackground(bg(SOFT,14));gap(body,10);body.addView(historyTotal);gap(body,16);body.addView(text("Toca un movimiento para editarlo o eliminarlo.",13,MUTED,false));gap(body,4);historyList=column();body.addView(historyList);
  spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){filter=pos;fillHistory();}public void onNothingSelected(AdapterView<?> p){}});
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int st,int b,int c){fillHistory();}public void afterTextChanged(android.text.Editable e){}});fillHistory();body.setFocusableInTouchMode(true);body.requestFocus();
 }
 void fillHistory(){
  historyList.removeAllViews();String q=search.getText().toString().toLowerCase(new Locale("es","ES"));ArrayList<ExpenseDb.Entry> filtered=new ArrayList<>();long income=0,expense=0;
  for(ExpenseDb.Entry e:periodEntries())if(matchesFilter(e)&&e.concept.toLowerCase(new Locale("es","ES")).contains(q)){filtered.add(e);if(e.kind.equals("income"))income=Math.addExact(income,e.cents);else expense=Math.addExact(expense,e.cents);}
  historyTotal.setText((filtered.size()==1?"1 movimiento":filtered.size()+" movimientos")+"\nIngresos "+Money.format(income)+" · Gastos "+Money.format(expense)+"\nBalance "+Money.format(Math.subtractExact(income,expense)));
  String previous="";for(ExpenseDb.Entry e:filtered){String group=period==PeriodTotals.ALL?e.date.substring(0,4):period==PeriodTotals.YEAR?YearMonth.from(LocalDate.parse(e.date)).format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","ES"))):"";if(!group.equals(previous)){gap(historyList,12);historyList.addView(text(group,17,ACCENT,true));gap(historyList,10);previous=group;}expenseRow(historyList,e);}
  if(filtered.isEmpty())historyList.addView(text("No hay movimientos con estos filtros.",16,MUTED,false));
 }
 TextView section(String title,int glyph){
  TextView t=text(title,19,INK,true);t.setCompoundDrawables(icon(glyph,ACCENT,23),null,null,null);
  t.setCompoundDrawablePadding(dp(10));return t;
 }
 void chooseTheme(){
  new AlertDialog.Builder(this).setTitle("Apariencia")
   .setSingleChoiceItems(THEMES,themeChoice,(dialog,choice)->{
    dialog.dismiss();
    if(choice==themeChoice)return;
    getSharedPreferences("appearance",MODE_PRIVATE).edit().putInt("theme",choice).apply();
    recreate();
   }).setNegativeButton("Cancelar",null).show();
 }
 void settings(){
  heading("Ajustes");
  LinearLayout appearance=card(body);
  appearance.addView(section("Apariencia",R.drawable.line_theme));gap(appearance,12);
  Button theme=button(THEMES[themeChoice],false,this::chooseTheme);
  theme.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
  theme.setCompoundDrawables(null,null,icon(R.drawable.line_right,ACCENT,18),null);
  theme.setCompoundDrawablePadding(dp(6));
  appearance.addView(theme,new LinearLayout.LayoutParams(-1,-2));gap(body,16);
  if(!LOCAL)syncSettings();
  LinearLayout quick=card(body);quick.addView(section("Accesos rápidos",R.drawable.line_add));gap(quick,12);
  quick.addView(text("Abre el formulario desde la pantalla de inicio o desde el panel de ajustes rápidos de tu móvil.",14,MUTED,false));gap(quick,16);
  quick.addView(button("Crear acceso en inicio",true,()->pinShortcut()));gap(quick,10);
  quick.addView(button("Añadir al panel rápido",false,()->addQuickTile()));gap(body,16);
  LinearLayout c=card(body);int guide=getPreferences(MODE_PRIVATE).getInt("device_guide",defaultGuide());
  String[] names={"Xiaomi / Redmi","Samsung","Otro Android"};
  c.addView(section(names[guide],R.drawable.line_settings));gap(c,12);
  String help;
  if(guide==0)help="Redmi Note 13 Pro 5G · HyperOS 3\n\nUsa los botones de arriba para añadir un acceso al inicio o al panel rápido. Si el sistema no muestra la confirmación, edita el Centro de control y busca Añadir gasto.\n\nDoble toque trasero: su disponibilidad depende del modelo y de la versión de MIUI o HyperOS. Busca Toque trasero en Ajustes. Solo podrás asignar Bolsillo si tu sistema ofrece abrir una aplicación.\n\nSi esa opción no aparece, usa el acceso de inicio o el panel rápido. RegiStar es para Samsung; no se necesita en Xiaomi.";
  else if(guide==1)help="1. Instala Good Lock desde Galaxy Store.\n\n2. Dentro de Good Lock, instala y abre RegiStar.\n\n3. Activa Back-Tap action (Toque posterior).\n\n4. Elige Double Tap → Open app → Bolsillo.\n\nHaz la prueba con el móvil desbloqueado. El gesto lo detecta RegiStar; Bolsillo abre el formulario de gasto. Los nombres y la disponibilidad dependen de tu versión de One UI.";
  else help="Puedes abrir Bolsillo desde su icono, el acceso Añadir gasto o el panel rápido.\n\nPara colocar el botón del panel manualmente, despliega los ajustes rápidos, pulsa Editar y arrastra Añadir gasto a los botones activos.\n\nLos gestos como el doble toque trasero dependen del fabricante y de la versión de Android.";
  c.addView(text(help,14,MUTED,false));gap(c,16);
  if(guide==1){c.addView(button("Abrir Good Lock en Galaxy Store",false,()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://galaxystore.samsung.com/detail/com.samsung.android.goodlock")));}catch(Exception ex){error("Busca Good Lock en Galaxy Store.");}}));gap(c,10);}
  c.addView(button("Cambiar teléfono",false,()->new AlertDialog.Builder(this).setTitle("Guía de acceso rápido").setSingleChoiceItems(names,guide,(dialog,which)->{getPreferences(MODE_PRIVATE).edit().putInt("device_guide",which).apply();dialog.dismiss();render();}).setNegativeButton("Cancelar",null).show()));gap(body,16);
  LinearLayout data=card(body);data.addView(section("Tus datos",R.drawable.line_cloud));gap(data,10);data.addView(text(LOCAL?"Tus movimientos se guardan en este teléfono. Guarda una copia JSON antes de cambiar de móvil o de actualizar.":"Sin compartir, los movimientos se guardan solo en este móvil. Si conectas tu cuenta, también se guardan en Supabase y aparecen en los otros móviles con esa cuenta. Conserva una copia JSON antes de actualizar o vincular. No hay conexión con Notion.",14,MUTED,false));gap(data,18);data.addView(button("Guardar copia de seguridad",true,()->export(false)));gap(data,10);data.addView(button("Restaurar copia",false,()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,103);}));gap(data,10);data.addView(button("Exportar movimientos a CSV",false,()->export(true)));gap(data,12);data.addView(text("La restauración añade movimientos nuevos y conserva los existentes con el mismo identificador. El CSV sirve para consultar en hojas de cálculo; para restaurar usa la copia JSON.",12,MUTED,false));gap(body,22);body.addView(text(LOCAL?"Bolsillo 1.7 · Samsung · EUR":"Bolsillo 1.7 · EUR",12,MUTED,false));}
 void updateSyncStatus(){
  if(brandTag!=null){
   boolean linked=!LOCAL&&!db.owner().isEmpty();brandTag.setText(linked?"Compartido":"Personal");
   brandTag.setCompoundDrawables(icon(linked?R.drawable.line_people:R.drawable.line_person,MUTED,17),null,null,null);
  }
  if(headerSync!=null)headerSync.setVisibility(LOCAL||db.owner().isEmpty()?View.GONE:View.VISIBLE);
  if(headerSync!=null)headerSync.setText(sync.status+(db.pending()>0?" · "+db.pending()+" pendientes":""));
  if(syncStatus!=null)syncStatus.setText(sync.status+(db.pending()>0?"\n"+db.pending()+" cambios guardados en este móvil pendientes de confirmar":""));
  if(conflictButton!=null){int count=db.conflicts();conflictButton.setText("Revisar cambios ("+count+")");conflictButton.setVisibility(count>0?View.VISIBLE:View.GONE);}
 }
 void syncSettings(){
  shownLogin=sync.signedIn();LinearLayout c=card(body);c.addView(section("Historial compartido",R.drawable.line_people));gap(c,10);
  c.addView(text(db.owner().isEmpty()?"Conecta la misma cuenta de Bolsillo en los dos móviles para compartir todos los movimientos. Los movimientos actuales se conservarán y se incorporarán al historial común.":"Cuenta común: "+db.email()+"\nTodos los movimientos, cambios y eliminaciones se comparten.",14,MUTED,false));gap(c,12);
  syncStatus=text(sync.status,13,ACCENT,true);c.addView(syncStatus);gap(c,12);
  if(!sync.signedIn())c.addView(button(db.owner().isEmpty()?"Conectar cuenta común":"Volver a iniciar sesión",true,()->loginDialog()));
  else{c.addView(button("Sincronizar ahora",true,()->sync.sync()));gap(c,10);c.addView(button("Cerrar sesión",false,()->new AlertDialog.Builder(this).setTitle("¿Cerrar sesión en este móvil?").setMessage("Se detiene la sincronización. El historial y los cambios pendientes permanecen en el móvil. Para continuar tendrás que entrar con la misma cuenta.").setNegativeButton("Cancelar",null).setPositiveButton("Cerrar sesión",(d,w)->sync.signOut()).show()));}
  gap(c,10);conflictButton=button("Revisar cambios",false,()->showConflicts());c.addView(conflictButton);gap(c,12);
  c.addView(text("Con Internet y la app abierta, el historial se comprueba cada 8 segundos. Al volver a abrirla se envían los cambios pendientes. Sin conexión puedes seguir añadiendo gastos.",12,MUTED,false));gap(body,16);updateSyncStatus();
 }
 void loginDialog(){
  LinearLayout fields=column();fields.setPadding(dp(20),dp(10),dp(20),0);EditText email=input("Correo de Bolsillo",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);email.setText(db.email());EditText password=input("Contraseña de Bolsillo",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  fields.addView(email);gap(fields,10);fields.addView(password);gap(fields,10);fields.addView(text("Usa la cuenta creada en Authentication → Users, no tu acceso de administración de Supabase.",12,MUTED,false));
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Cuenta común de Bolsillo").setView(fields).setNegativeButton("Cancelar",null).setPositiveButton("Entrar",null).create();dialog.show();
  dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String mail=email.getText().toString().trim(),pass=password.getText().toString();if(mail.isEmpty()||pass.isEmpty()){password.setError("Introduce correo y contraseña");return;}dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);hideKeyboard();
   sync.login(mail,pass,new SyncManager.LoginResult(){public void failed(String message){if(isFinishing()||isDestroyed())return;dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);password.setText("");error(message);}public void ready(JSONObject session){if(isFinishing()||isDestroyed())return;password.setText("");dialog.dismiss();
    if(db.owner().isEmpty())new AlertDialog.Builder(MainActivity.this).setTitle("Compartir todo el historial").setMessage("Se incorporarán "+db.all().size()+" movimientos de este móvil a la cuenta "+mail+" y se descargarán los que ya tenga. Los cambios y eliminaciones serán comunes a los dos móviles. Guarda antes una copia JSON desde Ajustes si todavía no lo has hecho.").setNegativeButton("Ahora no",null).setPositiveButton("Compartir historial",(d,w)->sync.connect(session)).show();else sync.connect(session);
   }});
  });
 }
 void showConflicts(){try{
  ArrayList<JSONObject> rows=db.conflictRows();if(rows.isEmpty()){toast("No hay cambios que revisar");return;}JSONObject local=rows.get(0);String id=local.getString("id");JSONObject remote=db.remote(id);
  String localText=local.getBoolean("deleted")?"Eliminar este movimiento":local.getString("concept")+" · "+Money.format(local.getLong("cents"))+" · "+local.getString("date")+" · "+categoryName(ExpenseDb.entry(local));
  String remoteText=remote==null||remote.getBoolean("deleted")?"Movimiento eliminado":remote.getString("concept")+" · "+Money.format(remote.getLong("cents"))+" · "+remote.getString("date")+" · "+categoryName(ExpenseDb.entry(remote));
  new AlertDialog.Builder(this).setTitle("Elegir cambio · "+rows.size()+" pendientes").setMessage("Se modificó el mismo movimiento desde los dos móviles.\n\nEn este móvil:\n"+localText+"\n\nEn el historial común:\n"+remoteText).setNegativeButton("Más tarde",null).setNeutralButton("Usar compartido",(d,w)->resolveConflict(id,false)).setPositiveButton("Usar mi cambio",(d,w)->resolveConflict(id,true)).show();
 }catch(Exception e){error("No se pudo abrir la revisión. Tus cambios siguen guardados.");}}
 void resolveConflict(String id,boolean keep){try{db.resolve(id,keep);sync.sync();render();}catch(Exception e){error("No se pudo resolver el cambio.");}}
 int defaultGuide(){if(LOCAL)return 1;String maker=(Build.MANUFACTURER+" "+Build.BRAND).toLowerCase(Locale.ROOT);return maker.contains("xiaomi")||maker.contains("redmi")||maker.contains("poco")?0:maker.contains("samsung")?1:2;}
 void pinShortcut(){
  android.content.pm.ShortcutManager manager=getSystemService(android.content.pm.ShortcutManager.class);
  if(manager==null||!manager.isRequestPinShortcutSupported()){shortcutHelp();return;}
  Intent intent=new Intent(this,MainActivity.class).setAction(Intent.ACTION_VIEW);
  android.content.pm.ShortcutInfo shortcut=new android.content.pm.ShortcutInfo.Builder(this,"nuevo").setShortLabel("Añadir gasto").setIcon(android.graphics.drawable.Icon.createWithResource(this,R.drawable.icon)).setIntent(intent).build();
  try{if(manager.requestPinShortcut(shortcut,null))toast("Confirma el acceso si tu móvil lo solicita");else shortcutHelp();}catch(Exception ex){shortcutHelp();}
 }
 void shortcutHelp(){new AlertDialog.Builder(this).setTitle("Acceso en pantalla de inicio").setMessage("Mantén pulsado el icono de Bolsillo y arrastra Añadir gasto a la pantalla de inicio, si tu lanzador lo permite. También puedes colocar el icono de la app: abre el mismo formulario.").setPositiveButton("Entendido",null).show();}
 void addQuickTile(){
  if(Build.VERSION.SDK_INT<33){tileHelp();return;}
  android.app.StatusBarManager manager=getSystemService(android.app.StatusBarManager.class);
  if(manager==null){tileHelp();return;}
  try{manager.requestAddTileService(new ComponentName(this,AddExpenseTileService.class),"Añadir gasto",android.graphics.drawable.Icon.createWithResource(this,R.drawable.ic_add_expense),getMainExecutor(),result->{
   if(result==android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED)toast("Añadir gasto está en tu panel rápido");
   else if(result==android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED)toast("El botón ya está en tu panel rápido");
   else if(result!=android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED)tileHelp();
  });}catch(Exception ex){tileHelp();}
 }
 void tileHelp(){new AlertDialog.Builder(this).setTitle("Añadir al panel rápido").setMessage("Despliega los ajustes rápidos o el Centro de control, pulsa Editar y busca Añadir gasto. Arrástralo a los botones activos. La disponibilidad y los nombres dependen de tu sistema; también puedes usar el acceso de inicio.").setPositiveButton("Entendido",null).show();}
 void export(boolean csv){try{ArrayList<ExpenseDb.Entry> es=db.all();if(csv){StringBuilder s=new StringBuilder("\ufeffTipo;Fecha;Concepto;Importe EUR;Categoría\r\n");for(ExpenseDb.Entry e:es)s.append(e.kind.equals("income")?"Ingreso":"Gasto").append(';').append(e.date).append(';').append(csvCell(e.concept)).append(';').append(Money.input(e.cents)).append(';').append(csvCell(categoryName(e))).append("\r\n");pendingExport=s.toString();}else{pendingExport=BackupCodec.encode(es);}Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(csv?"text/csv":"application/json");i.putExtra(Intent.EXTRA_TITLE,"bolsillo-"+LocalDate.now()+(csv?".csv":".json"));startActivityForResult(i,102);}catch(Exception ex){error("No se pudo preparar la exportación.");}}
 String csvCell(String s){if(s.matches("^[\\s]*[=+@-].*"))s="'"+s;return "\""+s.replace("\"","\"\"")+"\"";}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;try{if(req==102){if(pendingExport==null)throw new IOException();try(OutputStream o=getContentResolver().openOutputStream(data.getData(),"wt")){if(o==null)throw new IOException();o.write(pendingExport.getBytes(StandardCharsets.UTF_8));}pendingExport=null;toast("Archivo guardado");}else if(req==103){ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=getContentResolver().openInputStream(data.getData())){if(in==null)throw new IOException();byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>10*1024*1024)throw new IOException("La copia supera 10 MB");}}ArrayList<ExpenseDb.Entry> entries=BackupCodec.decode(out.toString("UTF-8"));new AlertDialog.Builder(this).setTitle("Restaurar "+entries.size()+" movimientos").setMessage("Se añadirán los que no existan. Los movimientos actuales no se reemplazan.").setNegativeButton("Cancelar",null).setPositiveButton("Restaurar",(d,w)->{try{int count=db.merge(entries);sync.sync();toast(count+" movimientos añadidos");render();}catch(Exception ex){error("No se pudo restaurar la copia. No se han aplicado cambios.");}}).show();}}catch(Exception ex){error("No se ha completado la operación. Comprueba que el archivo sea una copia válida de Bolsillo y que haya espacio disponible.");}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 void error(String s){new AlertDialog.Builder(this).setTitle("No se pudo completar").setMessage(s).setPositiveButton("Entendido",null).show();}
 @Override public void onBackPressed(){if(!screen.equals("new")){navigate("new");return;}captureDraft();if(!draftConcept.isEmpty()||!draftAmount.isEmpty()){new AlertDialog.Builder(this).setTitle("¿Salir sin guardar?").setMessage("El movimiento todavía no está guardado.").setNegativeButton("Seguir editando",null).setPositiveButton("Salir",(d,w)->{clearDraft();finish();}).show();}else super.onBackPressed();}
 class Chart extends View {
  long[] values;boolean bars;String[] labels;Paint p=new Paint(3);
  Chart(long[] v,boolean b){this(v,b,CATS);}
  Chart(long[] v,boolean b,String[] labels){super(MainActivity.this);values=v;bars=b;this.labels=labels;StringBuilder desc=new StringBuilder(b?"Evolución: ":summaryMode==2?"Ingresos por categoría: ":"Gastos por categoría: ");for(int i=0;i<v.length;i++)desc.append(labels[i]).append(" ").append(Money.format(v[i])).append(". ");setContentDescription(desc.toString());setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
  protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth(),h=getHeight();
   if(bars){long max=0;for(long n:values)max=Math.max(max,n);float step=w/Math.max(1,values.length);
    for(int i=0;i<values.length;i++){float bh=max==0?0:(float)(values[i]*1.0/max)*(h-dp(64));float x=i*step+dp(9);p.setColor(i==values.length-1?ACCENT:dark?0xff6a86bc:0xff91ade9);if(values[i]>0)canvas.drawRoundRect(x,h-dp(28)-Math.max(dp(3),bh),x+step-dp(18),h-dp(28),dp(5),dp(5),p);p.setColor(MUTED);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(11));canvas.drawText(labels[i],i*step+step/2,h-dp(7),p);if(values[i]>0 && Money.format(values[i]).length()<11){p.setTextSize(dp(10));canvas.drawText(Money.format(values[i]),i*step+step/2,h-dp(36)-bh,p);}}
   }else{long sum=0;for(long v:values)sum+=v;float radius=Math.min(w,h)*.37f,cx=w/2,cy=h/2;RectF oval=new RectF(cx-radius,cy-radius,cx+radius,cy+radius);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(23));p.setColor(TRACK);canvas.drawOval(oval,p);float start=-90;if(sum>0)for(int i=0;i<values.length;i++){float angle=360f*values[i]/sum;p.setColor(COLORS[i]);canvas.drawArc(oval,start,angle,false,p);start+=angle;}p.setStyle(Paint.Style.FILL);p.setColor(INK);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));int used=0;for(long v:values)if(v>0)used++;p.setTextSize(dp(sum==0?16:26));canvas.drawText(sum==0?(summaryMode==2?"Sin ingresos":"Sin gastos"):String.valueOf(used),cx,cy,p);p.setTypeface(Typeface.DEFAULT);p.setColor(MUTED);p.setTextSize(dp(12));canvas.drawText(sum==0?"en este periodo":used==1?"categoría":"categorías",cx,cy+dp(22),p);}
  }
 }
}
