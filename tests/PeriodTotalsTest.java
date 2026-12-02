import es.bolsillo.app.PeriodTotals;
import java.time.YearMonth;

public class PeriodTotalsTest {
 static void eq(long actual,long expected){if(actual!=expected)throw new AssertionError(actual+" != "+expected);}
 static void ok(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  String[] dates={"2024-12-31","2025-01-01","2025-02-28","2025-12-31","2026-01-01"};
  long[] money={100,201,302,403,504};
  PeriodTotals month=new PeriodTotals(0,YearMonth.of(2025,1),3);
  PeriodTotals year=new PeriodTotals(1,YearMonth.of(2025,7),3);
  PeriodTotals all=new PeriodTotals(2,YearMonth.of(2030,7),3);
  for(int i=0;i<dates.length;i++){month.add(dates[i],money[i],i%3);year.add(dates[i],money[i],i%3);all.add(dates[i],money[i],i%3);}
  eq(month.total,201);eq(month.count,1);eq(month.buckets.size(),6);eq(month.buckets.get("2024-12"),100);eq(month.buckets.get("2025-01"),201);
  eq(year.total,906);eq(year.count,3);eq(year.buckets.size(),12);eq(year.buckets.get("2025-06"),0);eq(year.buckets.get("2025-12"),403);
  eq(all.total,1510);eq(all.count,5);eq(all.buckets.size(),3);eq(all.buckets.get("2025"),906);eq(all.buckets.get("2026"),504);
  ok(all.first.toString().equals("2024-12-31"));ok(all.last.toString().equals("2026-01-01"));
  long categorySum=0;for(long c:all.categories)categorySum+=c;eq(categorySum,all.total);
  ok(!year.includes("2024-12-31"));ok(year.includes("2025-12-31"));ok(!year.includes("2026-01-01"));
  PeriodTotals leap=new PeriodTotals(1,YearMonth.of(2024,1),1);leap.add("2024-02-29",1,0);eq(leap.total,1);eq(leap.buckets.get("2024-02"),1);
  PeriodTotals empty=new PeriodTotals(2,YearMonth.now(),1);eq(empty.total,0);eq(empty.buckets.size(),0);ok(empty.first==null);
  PeriodTotals large=new PeriodTotals(2,YearMonth.now(),1);for(int i=0;i<5;i++)large.add("2020-01-01",999999999L,0);eq(large.total,4999999995L);
  PeriodTotals otherAnchor=new PeriodTotals(2,YearMonth.of(1900,1),3);for(int i=dates.length-1;i>=0;i--)otherAnchor.add(dates[i],money[i],i%3);eq(otherAnchor.total,all.total);ok(otherAnchor.buckets.equals(all.buckets));
  System.out.println("PASS: month/year/all totals, year boundaries, empty months, leap day, categories, large totals, restored older records");
 }
}
