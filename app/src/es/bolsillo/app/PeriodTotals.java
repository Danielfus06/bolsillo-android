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
 public int count;
 public final long[] categories;
 public final SortedMap<String,Long> buckets=new TreeMap<>();
 public LocalDate first,last;

 public PeriodTotals(int period,YearMonth anchor,int categoryCount){
  if(period<MONTH||period>ALL)throw new IllegalArgumentException("Periodo inválido");
  this.period=period;this.anchor=anchor;categories=new long[categoryCount];
  if(period==MONTH)for(int i=5;i>=0;i--)buckets.put(anchor.minusMonths(i).toString(),0L);
  if(period==YEAR)for(int i=1;i<=12;i++)buckets.put(YearMonth.of(anchor.getYear(),i).toString(),0L);
 }
 public boolean includes(String date){
  LocalDate d=LocalDate.parse(date);
  return period==ALL||(period==YEAR?d.getYear()==anchor.getYear():YearMonth.from(d).equals(anchor));
 }
 public void add(String date,long cents,int category){
  LocalDate d=LocalDate.parse(date);
  String key=period==ALL?String.format(java.util.Locale.ROOT,"%04d",d.getYear()):YearMonth.from(d).toString();
  if(period==ALL||buckets.containsKey(key))buckets.put(key,Math.addExact(buckets.getOrDefault(key,0L),cents));
  if(!includes(date))return;
  total=Math.addExact(total,cents);count++;categories[category]=Math.addExact(categories[category],cents);
  if(first==null||d.isBefore(first))first=d;
  if(last==null||d.isAfter(last))last=d;
 }
}
