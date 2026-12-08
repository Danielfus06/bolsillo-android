package es.bolsillo.app;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.SortedMap;
import java.util.TreeMap;

/** All amounts remain integer cents; periods follow the expense date. */
public final class PeriodTotals {
 public static final int MONTH=0, YEAR=1, ALL=2;
 public final int period;
 public final YearMonth anchor;
 public long total;
 public long income;
 public int count;
 public int incomeCount;
 public final long[] categories;
 public final long[] incomeCategories=new long[10];
 public final SortedMap<String,Long> buckets=new TreeMap<>();
 public final SortedMap<String,Long> incomeBuckets=new TreeMap<>();
 public LocalDate first,last;

 public PeriodTotals(int period,YearMonth anchor,int categoryCount){
  if(period<MONTH||period>ALL)throw new IllegalArgumentException("Periodo inválido");
  this.period=period;this.anchor=anchor;categories=new long[categoryCount];
  if(period==MONTH)for(int i=5;i>=0;i--)buckets.put(anchor.minusMonths(i).toString(),0L);
  if(period==YEAR)for(int i=1;i<=12;i++)buckets.put(YearMonth.of(anchor.getYear(),i).toString(),0L);
  for(String key:buckets.keySet())incomeBuckets.put(key,0L);
 }
 public boolean includes(String date){
  LocalDate d=LocalDate.parse(date);
  return period==ALL||(period==YEAR?d.getYear()==anchor.getYear():YearMonth.from(d).equals(anchor));
 }
 public void add(String date,long cents,int category){
  add(date,cents,category,false);
 }
 public long balance(){return Math.subtractExact(income,total);}
 public void add(String date,long cents,int category,boolean isIncome){
  if(cents<=0||category<0||category>=(isIncome?incomeCategories.length:categories.length))throw new IllegalArgumentException("Movimiento no válido");
  LocalDate d=LocalDate.parse(date);
  String key=period==ALL?String.format(java.util.Locale.ROOT,"%04d",d.getYear()):YearMonth.from(d).toString();
  if(period==ALL||buckets.containsKey(key)){
   buckets.putIfAbsent(key,0L);incomeBuckets.putIfAbsent(key,0L);
   SortedMap<String,Long> target=isIncome?incomeBuckets:buckets;target.put(key,Math.addExact(target.get(key),cents));
  }
  if(!includes(date))return;
  if(isIncome){income=Math.addExact(income,cents);incomeCount++;incomeCategories[category]=Math.addExact(incomeCategories[category],cents);}
  else{total=Math.addExact(total,cents);count++;categories[category]=Math.addExact(categories[category],cents);}
  if(first==null||d.isBefore(first))first=d;
  if(last==null||d.isAfter(last))last=d;
 }
}
