package es.bolsillo.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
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
 static final int BG=Color.rgb(246,245,240),INK=Color.rgb(31,48,42),GREEN=Color.rgb(39,102,83),MUTED=Color.rgb(108,119,111);
 static final String[] CATS={"Comida y bebida","Compras","Transporte","Hogar","Ocio","Salud","Viajes","Suscripciones","Otros"};
 static final String[] INCOME_CATS={"Nómina (sin asignar)","Extra (sin asignar)","Ventas","Regalos","Reembolsos","Otros ingresos","Nómina Jesús","Nómina Ivana","Extra Jesús","Extra Ivana"};
 static final String[] INCOME_SYMBOLS={"€","↗","◇","★","↩","+","€","€","↗","↗"};
 static final String[] SYMBOLS={"☕","◇","↗","⌂","★","+","✈","↻","···"};
 static final int[] COLORS={0xff497b63,0xffd0a253,0xff789ca8,0xffa18fbb,0xffd18b77,0xff88a481,0xff6585b1,0xffb49875,0xff9a9e99,0xffb57c96};
 ExpenseDb db; LinearLayout root,body; String screen="new"; YearMonth month=YearMonth.now(); int period=PeriodTotals.MONTH;
 EditText concept,amount; int selected=0; LocalDate date=LocalDate.now(); String editId=null; Button dateButton;
 ArrayList<Button> chips=new ArrayList<>(); String pendingExport; String pendingMime;
 String draftConcept="",draftAmount=""; int draftCat=0; LocalDate draftDate=LocalDate.now(); String draftId=null;
 long draftBase=-1;String draftKind="expense";int summaryMode=0,kindFilter=0;
 SyncManager sync;TextView syncStatus,brandTag,headerSync;Button conflictButton;boolean shownLogin;
 final Handler syncHandler=new Handler(Looper.getMainLooper());
 final Runnable syncTick=new Runnable(){public void run(){sync.sync();syncHandler.postDelayed(this,8000);}};
 final SyncManager.Listener syncListener=changed->{if(isFinishing()||isDestroyed())return;updateSyncStatus();if(screen.equals("settings")&&shownLogin!=sync.signedIn())render();else if(changed&&screen.equals("summary")){ScrollView scroll=(ScrollView)body.getParent();int y=scroll.getScrollY();render();body.post(()->((ScrollView)body.getParent()).scrollTo(0,y));}else if(changed&&screen.equals("history"))fillHistory();};
 @Override protected void onResume(){super.onResume();sync.listen(syncListener);syncHandler.post(syncTick);updateSyncStatus();}
 @Override protected void onPause(){syncHandler.removeCallbacks(syncTick);sync.unlisten(syncListener);super.onPause();}
 int filter=0; EditText search; LinearLayout historyList; TextView historyTotal;
 @Override public void onCreate(Bundle b){super.onCreate(b);db=new ExpenseDb(this);sync=SyncManager.get(this);getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);if(b!=null){draftBase=b.getLong("draftBase",-1);draftKind=b.getString("kind","expense");summaryMode=b.getInt("summaryMode",0);kindFilter=b.getInt("kindFilter",0);screen=b.getString("screen","new");period=b.getInt("period",PeriodTotals.MONTH);month=YearMonth.parse(b.getString("month",YearMonth.now().toString()));draftConcept=b.getString("concept","");draftAmount=b.getString("amount","");draftCat=b.getInt("cat");draftDate=LocalDate.parse(b.getString("date",LocalDate.now().toString()));draftId=b.getString("id");pendingExport=b.getString("export");}render();}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);navigate("new");}
 @Override protected void onSaveInstanceState(Bundle b){captureDraft();b.putLong("draftBase",draftBase);b.putString("kind",draftKind);b.putInt("summaryMode",summaryMode);b.putInt("kindFilter",kindFilter);b.putString("screen",screen);b.putInt("period",period);b.putString("month",month.toString());b.putString("concept",draftConcept);b.putString("amount",draftAmount);b.putInt("cat",draftCat);b.putString("date",draftDate.toString());b.putString("id",draftId);b.putString("export",pendingExport);super.onSaveInstanceState(b);}
 @Override protected void onDestroy(){db.close();super.onDestroy();}
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
 void label(LinearLayout l,String s){gap(l,16);l.addView(text(s,13,MUTED,true));gap(l,7);}
 Button button(String s,boolean primary,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(primary?Color.WHITE:GREEN);b.setTypeface(null,Typeface.BOLD);b.setMinHeight(dp(50));b.setMinimumHeight(dp(50));b.setPadding(dp(12),dp(8),dp(12),dp(8));b.setBackground(bg(primary?GREEN:0xffe9ede5,16));b.setOnClickListener(v->action.run());return b;}
 LinearLayout card(LinearLayout parent){LinearLayout c=column();c.setPadding(dp(20),dp(20),dp(20),dp(20));c.setBackground(bg(Color.WHITE,24));parent.addView(c,new LinearLayout.LayoutParams(-1,-2));return c;}
 void captureDraft(){if(screen.equals("new")&&concept!=null){draftConcept=concept.getText().toString();draftAmount=amount.getText().toString();draftCat=selected;draftDate=date;draftId=editId;}}
 void clearDraft(){draftConcept="";draftAmount="";draftCat=0;draftDate=LocalDate.now();draftId=null;draftBase=-1;draftKind="expense";concept=null;amount=null;}
 void navigate(String s){captureDraft();hideKeyboard();screen=s;render();}
 void hideKeyboard(){View f=getCurrentFocus();if(f!=null)((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(f.getWindowToken(),0);}
 void render(){root=column();root.setBackgroundColor(BG);root.setFitsSystemWindows(true);setContentView(root);root.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
  LinearLayout top=row();top.setPadding(dp(24),dp(16),dp(20),dp(12));TextView brand=text("◒  bolsillo",23,INK,true);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));brandTag=text(db.owner().isEmpty()?"PERSONAL":"COMPARTIDO",10,GREEN,true);brandTag.setLetterSpacing(.15f);top.addView(brandTag);root.addView(top);headerSync=null;if(!db.owner().isEmpty()){headerSync=text(sync.status,12,GREEN,false);headerSync.setPadding(dp(24),0,dp(20),dp(8));headerSync.setOnClickListener(v->navigate("settings"));root.addView(headerSync);}
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);body=column();body.setPadding(dp(20),dp(8),dp(20),dp(24));scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  if(screen.equals("new"))newForm();else if(screen.equals("summary"))summary();else if(screen.equals("history"))history();else settings();
  LinearLayout nav=row();nav.setBackgroundColor(Color.WHITE);nav.setPadding(dp(6),dp(8),dp(6),dp(8));String[] ids={"new","summary","history","settings"},names={"＋ Añadir","◴ Resumen","≡ Movimientos","⚙ Ajustes"};for(int i=0;i<ids.length;i++){final String target=ids[i];TextView b=text(names[i],12,screen.equals(target)?GREEN:MUTED,screen.equals(target));b.setGravity(Gravity.CENTER);b.setPadding(0,dp(16),0,dp(16));if(screen.equals(target))b.setBackground(bg(0xffedf2e9,16));b.setOnClickListener(v->navigate(target));nav.addView(b,new LinearLayout.LayoutParams(0,-2,1));}root.addView(nav);
 }
 void heading(String title,String sub){body.addView(text(title,30,INK,true));gap(body,6);body.addView(text(sub,14,MUTED,false));gap(body,22);}
 EditText input(String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(18);e.setTextColor(INK);e.setHintTextColor(0xff9da69e);e.setHint(hint);e.setInputType(type);e.setPadding(dp(16),dp(14),dp(16),dp(14));e.setBackground(bg(0xfff3f5f0,12));return e;}
 void newForm(){editId=draftId;selected=draftCat;date=draftDate;heading(editId==null?(incomeForm()?"Un ingreso. Y listo.":"Un gasto. Y listo."):(incomeForm()?"Editar ingreso":"Editar gasto"),"Anótalo ahora, sigue con tu día.");if(editId==null)choiceTabs(new String[]{"Gasto","Ingreso"},incomeForm()?1:0,i->{captureDraft();draftKind=i==1?"income":"expense";draftCat=i==1?6:0;render();});LinearLayout c=card(body);
  c.addView(text("IMPORTE · EUR",11,MUTED,true));gap(c,8);amount=input("0,00",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);amount.setTextSize(42);amount.setTypeface(null,Typeface.BOLD);amount.setText(draftAmount);c.addView(amount,new LinearLayout.LayoutParams(-1,dp(82)));
  label(c,"Concepto");concept=input(incomeForm()?"¿De dónde viene el ingreso?":"¿En qué has gastado?",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);concept.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});concept.setText(draftConcept);c.addView(concept,new LinearLayout.LayoutParams(-1,-2));
  label(c,"Categoría");chips.clear();
  int[] order=incomeForm()?(editId!=null&&selected<2?new int[]{6,7,8,9,2,3,4,5,selected}:new int[]{6,7,8,9,2,3,4,5}):new int[]{0,1,2,3,4,5,6,7,8};
  int columns=incomeForm()?2:3;
  for(int start=0;start<order.length;start+=columns){LinearLayout line=row();for(int j=0;j<columns;j++){
   if(start+j>=order.length){line.addView(new View(this),new LinearLayout.LayoutParams(0,dp(66),1));continue;}
   final int i=order[start+j];Button b=button((incomeForm()?INCOME_SYMBOLS:SYMBOLS)[i]+"\n"+formCats()[i],false,()->{selected=i;updateChips();});b.setTag(i);b.setTextSize(11);b.setMinHeight(dp(64));b.setMinimumHeight(dp(64));b.setPadding(dp(2),dp(6),dp(2),dp(6));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(66),1);p.setMargins(dp(2),dp(3),dp(2),dp(3));line.addView(b,p);chips.add(b);
  }c.addView(line);}updateChips();
  label(c,"Fecha");dateButton=button(dateLabel(date),false,()->new DatePickerDialog(this,(view,y,m,d)->{date=LocalDate.of(y,m+1,d);dateButton.setText(dateLabel(date));},date.getYear(),date.getMonthValue()-1,date.getDayOfMonth()).show());c.addView(dateButton,new LinearLayout.LayoutParams(-1,-2));gap(c,20);c.addView(button(incomeForm()?"Revisar ingreso  →":"Revisar gasto  →",true,()->review()),new LinearLayout.LayoutParams(-1,-2));
  if(editId!=null){gap(c,8);c.addView(button("Cancelar edición",false,()->{clearDraft();render();}));}
  gap(body,14);TextView foot=text(db.owner().isEmpty()?"Guardado en este móvil · Comparte desde Ajustes":"Historial común · Los cambios sin conexión quedan pendientes",12,MUTED,false);foot.setGravity(Gravity.CENTER);body.addView(foot);body.setFocusableInTouchMode(true);body.requestFocus();
 }
 String dateLabel(LocalDate d){return d.equals(LocalDate.now())?"Hoy · "+d.format(DateTimeFormatter.ofPattern("d MMM",new Locale("es","ES"))):d.format(DateTimeFormatter.ofPattern("d MMM yyyy",new Locale("es","ES")));}
 void updateChips(){for(Button chip:chips){int id=(Integer)chip.getTag();chip.setBackground(bg(id==selected?GREEN:0xfff1f3ee,12));chip.setTextColor(id==selected?Color.WHITE:INK);chip.setContentDescription(formCats()[id]+(id==selected?", seleccionada":""));}}
 void review(){String name=concept.getText().toString().trim();if(name.isEmpty()){concept.setError("Escribe el concepto");concept.requestFocus();return;}long cents;try{cents=Money.parse(amount.getText().toString());}catch(Exception ex){amount.setError(ex.getMessage());amount.requestFocus();return;}hideKeyboard();ExpenseDb.Entry e=new ExpenseDb.Entry(editId==null?UUID.randomUUID().toString():editId,name,cents,selected,date.toString(),draftKind);new AlertDialog.Builder(this).setTitle(incomeForm()?"¿Guardamos este ingreso?":"¿Guardamos este gasto?").setMessage(Money.format(cents)+"\n\n"+name+"\n"+formCats()[selected]+"\n"+dateLabel(date)).setNegativeButton("Volver",null).setPositiveButton("Guardar",(d,w)->{try{db.save(e,draftBase);sync.sync();month=YearMonth.from(date);period=PeriodTotals.MONTH;summaryMode=0;clearDraft();screen="summary";render();toast(e.kind.equals("income")?"Ingreso guardado":"Gasto guardado");}catch(Exception ex){error("No se ha podido guardar. Tu formulario sigue disponible.");}}).show();}
 ArrayList<ExpenseDb.Entry> periodEntries(){ArrayList<ExpenseDb.Entry> es=new ArrayList<>();PeriodTotals range=new PeriodTotals(period,month,CATS.length);for(ExpenseDb.Entry e:db.all())if(range.includes(e.date))es.add(e);return es;}
 void periodPicker(){
  LinearLayout tabs=row();String[] labels={"Mes","Año","Siempre"};
  for(int i=0;i<labels.length;i++){final int target=i;Button b=button(labels[i],period==i,()->{period=target;render();});b.setContentDescription(labels[i]+(period==i?", seleccionado":""));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(50),1);lp.setMargins(dp(2),0,dp(2),0);tabs.addView(b,lp);}body.addView(tabs);gap(body,16);
  if(period==PeriodTotals.MONTH){monthPicker();return;}
  if(period==PeriodTotals.YEAR){LinearLayout r=row();Button prev=button("‹",false,()->{month=month.minusYears(1);render();});prev.setContentDescription("Año anterior");r.addView(prev,new LinearLayout.LayoutParams(dp(48),dp(48)));TextView year=text("Año "+month.getYear(),18,INK,true);year.setGravity(Gravity.CENTER);r.addView(year,new LinearLayout.LayoutParams(0,-2,1));Button next=button("›",false,()->{month=month.plusYears(1);render();});next.setContentDescription("Año siguiente");r.addView(next,new LinearLayout.LayoutParams(dp(48),dp(48)));body.addView(r);gap(body,16);}
  else{body.addView(text("Todo tu historial, sin límite de fechas",14,MUTED,false));gap(body,16);}
 }
 long total(List<ExpenseDb.Entry> es){long t=0;for(ExpenseDb.Entry e:es)t+=e.cents;return t;}
 void monthPicker(){LinearLayout r=row();r.addView(button("‹",false,()->{month=month.minusMonths(1);render();}),new LinearLayout.LayoutParams(dp(48),dp(48)));TextView t=text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","ES"))),17,INK,true);t.setGravity(Gravity.CENTER);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));r.addView(button("›",false,()->{month=month.plusMonths(1);render();}),new LinearLayout.LayoutParams(dp(48),dp(48)));body.addView(r);gap(body,16);}
 boolean incomeForm(){return draftKind.equals("income");}
 String[] formCats(){return incomeForm()?INCOME_CATS:CATS;}
 String categoryName(ExpenseDb.Entry e){return (e.kind.equals("income")?INCOME_CATS:CATS)[e.category];}
 interface Choice {void select(int index);}
 void choiceTabs(String[] labels,int active,Choice action){LinearLayout r=row();for(int i=0;i<labels.length;i++){final int index=i;Button b=button(labels[i],i==active,()->action.select(index));b.setTextSize(14);b.setContentDescription(labels[i]+(i==active?", seleccionado":""));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(2),0,dp(2),0);r.addView(b,lp);}body.addView(r);gap(body,14);}
 void summary(){
  heading(summaryMode==0?"Tu balance.":summaryMode==2?"Tus ingresos.":"Tus gastos.","Mes a mes, con todo a la vista.");periodPicker();
  choiceTabs(new String[]{"Balance","Gastos","Ingresos"},summaryMode,i->{summaryMode=i;render();});
  PeriodTotals stats=new PeriodTotals(period,month,CATS.length);ArrayList<ExpenseDb.Entry> entries=new ArrayList<>();
  for(ExpenseDb.Entry e:db.all()){stats.add(e.date,e.cents,e.category,e.kind.equals("income"));if(stats.includes(e.date)&&(summaryMode==0||(summaryMode==2)==e.kind.equals("income")))entries.add(e);}
  long amount=summaryMode==0?stats.balance():summaryMode==2?stats.income:stats.total;
  LinearLayout hero=card(body);hero.setBackground(bg(summaryMode==0&&amount<0?0xff92483e:GREEN,24));
  hero.addView(text(summaryMode==0?"BALANCE":summaryMode==2?"TOTAL INGRESADO":"TOTAL GASTADO",11,0xffd5e3d8,true));gap(hero,8);hero.addView(text(Money.format(amount),36,Color.WHITE,true));gap(hero,8);
  if(summaryMode==0){hero.addView(text("Ingresos menos gastos del periodo",13,Color.WHITE,false));gap(hero,16);balanceLine(hero,"Ingresos",stats.income,true);gap(hero,8);balanceLine(hero,"Gastos",stats.total,true);}
  else hero.addView(text(entries.size()+(summaryMode==2?" ingresos registrados":" gastos registrados"),14,0xffd5e3d8,false));
  if(period==PeriodTotals.ALL){gap(hero,12);hero.addView(text("Incluye todos los movimientos guardados y restaurados.",12,0xffd5e3d8,false));}
  gap(body,16);
  if(summaryMode!=0){
   LinearLayout c=card(body);c.addView(text(summaryMode==2?"¿De dónde viene tu dinero?":"¿Dónde se va tu dinero?",19,INK,true));gap(c,10);
   long[] sums=summaryMode==2?stats.incomeCategories:stats.categories;String[] names=summaryMode==2?INCOME_CATS:CATS;
   c.addView(new Chart(sums,false,names),new LinearLayout.LayoutParams(-1,dp(210)));
   if(entries.isEmpty())c.addView(text("No hay movimientos de este tipo en el periodo.",14,MUTED,false));
   else for(int i=0;i<names.length;i++)if(sums[i]>0){LinearLayout line=row();line.addView(text("●  "+names[i],13,COLORS[i],true),new LinearLayout.LayoutParams(0,-2,1));line.addView(text(Money.format(sums[i])+" · "+Math.round(sums[i]*100.0/amount)+"%",12,INK,false));c.addView(line);gap(c,12);}
   gap(body,16);
  }
  LinearLayout trends=card(body);trends.addView(text(period==PeriodTotals.ALL?"Por años":period==PeriodTotals.YEAR?"Los doce meses del año":"Últimos seis meses",19,INK,true));gap(trends,12);
  if(stats.buckets.isEmpty())trends.addView(text("La evolución comienza con tu primer movimiento.",14,MUTED,false));
  else{
   int n=stats.buckets.size(),index=0;String[] labels=new String[n];long[] expenses=new long[n],incomes=new long[n];
   for(String key:stats.buckets.keySet()){labels[index]=period==PeriodTotals.ALL?key:YearMonth.parse(key).format(DateTimeFormatter.ofPattern("MMM",new Locale("es","ES")));expenses[index]=stats.buckets.get(key);incomes[index]=stats.incomeBuckets.get(key);index++;}
   if(summaryMode==0)trends.addView(text("● Ingresos (verde)   ● Gastos (ocre)",12,MUTED,false));
   HorizontalScrollView graph=new HorizontalScrollView(this);graph.setFillViewport(true);View plot=summaryMode==0?new BalanceChart(incomes,expenses,labels):new Chart(summaryMode==2?incomes:expenses,true,labels);graph.addView(plot,new FrameLayout.LayoutParams(dp(Math.max(280,n*72)),dp(190)));trends.addView(graph,new LinearLayout.LayoutParams(-1,dp(190)));
   if(n>4)trends.addView(text("Desliza el gráfico para ver todos los periodos.",12,MUTED,false));
   if(summaryMode==0||period!=PeriodTotals.MONTH){gap(trends,16);for(String key:stats.buckets.keySet()){
    String name=period==PeriodTotals.ALL?key:YearMonth.parse(key).format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","ES")));long out=stats.buckets.get(key),in=stats.incomeBuckets.get(key);
    trends.addView(text(name,15,INK,true));gap(trends,5);
    if(summaryMode==0){balanceLine(trends,"Ingresos",in,false);balanceLine(trends,"Gastos",out,false);balanceLine(trends,"Balance",Math.subtractExact(in,out),false);}
    else balanceLine(trends,summaryMode==2?"Ingresos":"Gastos",summaryMode==2?in:out,false);gap(trends,14);
   }}
  }
  gap(body,20);body.addView(button("Ver movimientos del periodo",false,()->{kindFilter=summaryMode;filter=0;navigate("history");}));
  if(!entries.isEmpty()){gap(body,18);body.addView(text("Últimos movimientos",19,INK,true));gap(body,10);for(int i=0;i<Math.min(3,entries.size());i++)expenseRow(body,entries.get(i));}
 }
 void balanceLine(LinearLayout parent,String name,long value,boolean onGreen){LinearLayout r=row();int color=onGreen?Color.WHITE:value<0?0xff92483e:INK;r.addView(text(name,14,color,false),new LinearLayout.LayoutParams(0,-2,1));r.addView(text(Money.format(value),15,color,true));parent.addView(r);}
 class BalanceChart extends View {
  final long[] in,out;final String[] labels;final Paint paint=new Paint(3);
  BalanceChart(long[] income,long[] expenses,String[] names){super(MainActivity.this);in=income;out=expenses;labels=names;StringBuilder desc=new StringBuilder("Evolución de ingresos, gastos y balance. ");for(int i=0;i<in.length;i++)desc.append(labels[i]).append(": ingresos ").append(Money.format(in[i])).append(", gastos ").append(Money.format(out[i])).append(", balance ").append(Money.format(Math.subtractExact(in[i],out[i]))).append(". ");setContentDescription(desc.toString());setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
  protected void onDraw(Canvas c){super.onDraw(c);long max=0;for(int i=0;i<in.length;i++)max=Math.max(max,Math.max(in[i],out[i]));float step=getWidth()/(float)Math.max(1,in.length),base=getHeight()-dp(28),height=getHeight()-dp(48);for(int i=0;i<in.length;i++){
   for(int side=0;side<2;side++){long value=side==0?in[i]:out[i];float h=max==0?0:(float)(value/(double)max)*height;float x=i*step+dp(10)+side*(step/2-dp(6));paint.setColor(side==0?GREEN:0xffd0a253);c.drawRoundRect(x,base-Math.max(dp(2),h),x+step/2-dp(12),base,dp(4),dp(4),paint);}
   paint.setColor(MUTED);paint.setTextSize(dp(11));paint.setTextAlign(Paint.Align.CENTER);c.drawText(labels[i],i*step+step/2,getHeight()-dp(7),paint);
  }}
 }
 void expenseRow(LinearLayout parent,ExpenseDb.Entry e){LinearLayout r=row();r.setPadding(dp(14),dp(14),dp(14),dp(14));r.setBackground(bg(Color.WHITE,16));TextView icon=text((e.kind.equals("income")?INCOME_SYMBOLS:SYMBOLS)[e.category],23,COLORS[e.category],true);icon.setGravity(Gravity.CENTER);r.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(44)));LinearLayout info=column();info.setPadding(dp(8),0,dp(8),0);info.addView(text(e.concept,15,INK,true));gap(info,4);info.addView(text((e.kind.equals("income")?"Ingreso · ":"Gasto · ")+categoryName(e)+" · "+LocalDate.parse(e.date).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),11,MUTED,false));r.addView(info,new LinearLayout.LayoutParams(0,-2,1));r.addView(text((e.kind.equals("income")?"+":"−")+Money.format(e.cents),15,e.kind.equals("income")?GREEN:INK,true));r.setContentDescription(e.concept+", "+Money.format(e.cents)+", "+categoryName(e)+", "+e.date+". Toca para editar o eliminar.");r.setOnClickListener(v->details(e));parent.addView(r);gap(parent,8);}
 void details(ExpenseDb.Entry e){final long viewedVersion=db.version(e.id);new AlertDialog.Builder(this).setTitle(e.concept).setMessage(Money.format(e.cents)+" · "+categoryName(e)+"\n"+e.date).setPositiveButton("Editar",(d,w)->{draftConcept=e.concept;draftAmount=Money.input(e.cents);draftCat=e.category;draftDate=LocalDate.parse(e.date);draftId=e.id;draftKind=e.kind;draftBase=viewedVersion;screen="new";render();}).setNeutralButton("Eliminar",(d,w)->new AlertDialog.Builder(this).setTitle(e.kind.equals("income")?"¿Eliminar este ingreso?":"¿Eliminar este gasto?").setMessage(e.concept+" · "+Money.format(e.cents)).setNegativeButton("Cancelar",null).setPositiveButton("Eliminar",(a,b)->{try{db.delete(e.id,viewedVersion);sync.sync();render();toast("Movimiento eliminado");}catch(Exception ex){error("No se pudo eliminar el movimiento.");}}).show()).setNegativeButton("Cerrar",null).show();}
 boolean matchesFilter(ExpenseDb.Entry e){boolean income=e.kind.equals("income");if(kindFilter>0&&(kindFilter==2)!=income)return false;if(filter==0)return true;if(kindFilter>0)return e.category==filter-1;return income?filter==CATS.length+e.category+1:filter==e.category+1;}
 void history(){
  heading("Tus movimientos","Ingresos y gastos, en un mismo historial.");periodPicker();choiceTabs(new String[]{"Todos","Gastos","Ingresos"},kindFilter,i->{kindFilter=i;filter=0;render();});
  search=input("Buscar concepto…",InputType.TYPE_CLASS_TEXT);body.addView(search);gap(body,10);
  Spinner spinner=new Spinner(this);ArrayList<String> options=new ArrayList<>();options.add("Todas las categorías");if(kindFilter!=2)for(String c:CATS)options.add(kindFilter==0?"Gastos · "+c:c);if(kindFilter!=1)for(String c:INCOME_CATS)options.add(kindFilter==0?"Ingresos · "+c:c);
  spinner.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,options));if(filter>=options.size())filter=0;spinner.setSelection(filter);body.addView(spinner,new LinearLayout.LayoutParams(-1,dp(48)));
  historyTotal=text("",13,MUTED,true);gap(body,10);body.addView(historyTotal);gap(body,16);historyList=column();body.addView(historyList);
  spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){filter=pos;fillHistory();}public void onNothingSelected(AdapterView<?> p){}});
  search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int st,int b,int c){fillHistory();}public void afterTextChanged(android.text.Editable e){}});fillHistory();body.setFocusableInTouchMode(true);body.requestFocus();
 }
 void fillHistory(){
  historyList.removeAllViews();String q=search.getText().toString().toLowerCase(new Locale("es","ES"));ArrayList<ExpenseDb.Entry> filtered=new ArrayList<>();long income=0,expense=0;
  for(ExpenseDb.Entry e:periodEntries())if(matchesFilter(e)&&e.concept.toLowerCase(new Locale("es","ES")).contains(q)){filtered.add(e);if(e.kind.equals("income"))income=Math.addExact(income,e.cents);else expense=Math.addExact(expense,e.cents);}
  historyTotal.setText(filtered.size()+" movimientos\nIngresos "+Money.format(income)+" · Gastos "+Money.format(expense)+"\nBalance "+Money.format(Math.subtractExact(income,expense)));
  String previous="";for(ExpenseDb.Entry e:filtered){String group=period==PeriodTotals.ALL?e.date.substring(0,4):period==PeriodTotals.YEAR?YearMonth.from(LocalDate.parse(e.date)).format(DateTimeFormatter.ofPattern("MMMM yyyy",new Locale("es","ES"))):"";if(!group.equals(previous)){gap(historyList,12);historyList.addView(text(group,17,GREEN,true));gap(historyList,10);previous=group;}expenseRow(historyList,e);}
  if(filtered.isEmpty())historyList.addView(text("No hay movimientos con estos filtros.",16,MUTED,false));
 }
 void settings(){heading("A tu manera","Tu registro, siempre contigo.");syncSettings();
  LinearLayout quick=card(body);quick.addView(text("Añadir un gasto al instante",19,INK,true));gap(quick,12);
  quick.addView(text("Abre el formulario desde la pantalla de inicio o desde el panel de ajustes rápidos de tu móvil.",14,MUTED,false));gap(quick,16);
  quick.addView(button("Crear acceso en inicio",true,()->pinShortcut()));gap(quick,10);
  quick.addView(button("Añadir al panel rápido",false,()->addQuickTile()));gap(body,16);
  LinearLayout c=card(body);int guide=getPreferences(MODE_PRIVATE).getInt("device_guide",defaultGuide());
  String[] names={"Xiaomi / Redmi","Samsung","Otro Android"};
  c.addView(text("Acceso rápido · "+names[guide],19,INK,true));gap(c,12);
  String help;
  if(guide==0)help="Redmi Note 13 Pro 5G · HyperOS 3\n\nUsa los botones de arriba para añadir un acceso al inicio o al panel rápido. Si el sistema no muestra la confirmación, edita el Centro de control y busca Añadir gasto.\n\nDoble toque trasero: su disponibilidad depende del modelo y de la versión de MIUI o HyperOS. Busca Toque trasero en Ajustes. Solo podrás asignar Bolsillo si tu sistema ofrece abrir una aplicación.\n\nSi esa opción no aparece, usa el acceso de inicio o el panel rápido. RegiStar es para Samsung; no se necesita en Xiaomi.";
  else if(guide==1)help="1. Instala Good Lock desde Galaxy Store.\n\n2. Dentro de Good Lock, instala y abre RegiStar.\n\n3. Activa Back-Tap action (Toque posterior).\n\n4. Elige Double Tap → Open app → Bolsillo.\n\nHaz la prueba con el móvil desbloqueado. El gesto lo detecta RegiStar; Bolsillo abre el formulario de gasto. Los nombres y la disponibilidad dependen de tu versión de One UI.";
  else help="Puedes abrir Bolsillo desde su icono, el acceso Añadir gasto o el panel rápido.\n\nPara colocar el botón del panel manualmente, despliega los ajustes rápidos, pulsa Editar y arrastra Añadir gasto a los botones activos.\n\nLos gestos como el doble toque trasero dependen del fabricante y de la versión de Android.";
  c.addView(text(help,14,MUTED,false));gap(c,16);
  if(guide==1){c.addView(button("Abrir Good Lock en Galaxy Store",false,()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://galaxystore.samsung.com/detail/com.samsung.android.goodlock")));}catch(Exception ex){error("Busca Good Lock en Galaxy Store.");}}));gap(c,10);}
  c.addView(button("Cambiar teléfono",false,()->new AlertDialog.Builder(this).setTitle("Guía de acceso rápido").setSingleChoiceItems(names,guide,(dialog,which)->{getPreferences(MODE_PRIVATE).edit().putInt("device_guide",which).apply();dialog.dismiss();render();}).setNegativeButton("Cancelar",null).show()));gap(body,16);
  LinearLayout data=card(body);data.addView(text("Tus datos",19,INK,true));gap(data,10);data.addView(text("Sin compartir, los movimientos se guardan solo en este móvil. Si conectas tu cuenta, también se guardan en Supabase y aparecen en los otros móviles con esa cuenta. Conserva una copia JSON antes de actualizar o vincular. No hay conexión con Notion.",14,MUTED,false));gap(data,18);data.addView(button("Guardar copia de seguridad",true,()->export(false)));gap(data,10);data.addView(button("Restaurar copia",false,()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,103);}));gap(data,10);data.addView(button("Exportar movimientos a CSV",false,()->export(true)));gap(data,12);data.addView(text("La restauración añade movimientos nuevos y conserva los existentes con el mismo identificador. El CSV sirve para consultar en hojas de cálculo; para restaurar usa la copia JSON.",12,MUTED,false));gap(body,22);body.addView(text("Bolsillo 1.5 · EUR\nInspirado en el registro rápido del vídeo y la plantilla de Easlo.",12,MUTED,false));}
 void updateSyncStatus(){
  if(brandTag!=null)brandTag.setText(db.owner().isEmpty()?"PERSONAL":"COMPARTIDO");
  if(headerSync!=null)headerSync.setText(sync.status+(db.pending()>0?" · "+db.pending()+" pendientes":""));
  if(syncStatus!=null)syncStatus.setText(sync.status+(db.pending()>0?"\n"+db.pending()+" cambios guardados en este móvil pendientes de confirmar":""));
  if(conflictButton!=null)conflictButton.setText("Revisar cambios ("+db.conflicts()+")");
 }
 void syncSettings(){
  shownLogin=sync.signedIn();LinearLayout c=card(body);c.addView(text("Historial compartido",20,INK,true));gap(c,10);
  c.addView(text(db.owner().isEmpty()?"Conecta la misma cuenta de Bolsillo en los dos móviles para compartir todos los movimientos. Los movimientos actuales se conservarán y se incorporarán al historial común.":"Cuenta común: "+db.email()+"\nTodos los movimientos, cambios y eliminaciones se comparten.",14,MUTED,false));gap(c,12);
  syncStatus=text(sync.status,13,GREEN,true);c.addView(syncStatus);gap(c,12);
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
 int defaultGuide(){String maker=(Build.MANUFACTURER+" "+Build.BRAND).toLowerCase(Locale.ROOT);return maker.contains("xiaomi")||maker.contains("redmi")||maker.contains("poco")?0:maker.contains("samsung")?1:2;}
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
    for(int i=0;i<values.length;i++){float bh=max==0?0:(float)(values[i]*1.0/max)*(h-dp(64));float x=i*step+dp(9);p.setColor(i==values.length-1?GREEN:0xffc6d5c5);canvas.drawRoundRect(x,h-dp(28)-Math.max(dp(3),bh),x+step-dp(18),h-dp(28),dp(5),dp(5),p);p.setColor(MUTED);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(11));canvas.drawText(labels[i],i*step+step/2,h-dp(7),p);if(values[i]>0){p.setTextSize(dp(9));canvas.drawText(Money.format(values[i]),i*step+step/2,h-dp(36)-bh,p);}}
   }else{long sum=0;for(long v:values)sum+=v;float radius=Math.min(w,h)*.37f,cx=w/2,cy=h/2;RectF oval=new RectF(cx-radius,cy-radius,cx+radius,cy+radius);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(23));p.setColor(0xffe9eee5);canvas.drawOval(oval,p);float start=-90;if(sum>0)for(int i=0;i<values.length;i++){float angle=360f*values[i]/sum;p.setColor(COLORS[i]);canvas.drawArc(oval,start,angle,false,p);start+=angle;}p.setStyle(Paint.Style.FILL);p.setColor(INK);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextSize(dp(24));canvas.drawText(sum==0?(summaryMode==2?"Sin ingresos":"Sin gastos"):"100 %",cx,cy,p);p.setTypeface(Typeface.DEFAULT);p.setColor(MUTED);p.setTextSize(dp(12));canvas.drawText(sum==0?"en este periodo":summaryMode==2?"de tus ingresos":"de tus gastos",cx,cy+dp(22),p);}
  }
 }
}
