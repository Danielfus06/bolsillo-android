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
  PeriodTotals balanceMonth=new PeriodTotals(0,YearMonth.of(2026,1),9);
  PeriodTotals balanceYear=new PeriodTotals(1,YearMonth.of(2026,1),9);
  PeriodTotals balanceAll=new PeriodTotals(2,YearMonth.of(2026,1),9);
  for(PeriodTotals t:new PeriodTotals[]{balanceMonth,balanceYear,balanceAll}){
   t.add("2026-01-03",100000,0,true);t.add("2026-01-04",10000,0,false);
   t.add("2025-12-01",50000,1,true);t.add("2025-12-02",60000,1,false);
   t.add("2026-03-01",20000,2,true);t.add("2026-03-02",30000,2,false);
  }
  eq(balanceMonth.income,100000);eq(balanceMonth.total,10000);eq(balanceMonth.balance(),90000);
  eq(balanceMonth.incomeCount,1);eq(balanceMonth.count,1);eq(balanceMonth.incomeCategories[0],100000);
  eq(balanceMonth.incomeBuckets.get("2025-12"),50000);eq(balanceMonth.buckets.get("2025-12"),60000);
  eq(balanceYear.income,120000);eq(balanceYear.total,40000);eq(balanceYear.balance(),80000);
  eq(balanceYear.incomeBuckets.get("2026-02"),0);eq(balanceYear.buckets.size(),12);
  eq(balanceAll.income,170000);eq(balanceAll.total,100000);eq(balanceAll.balance(),70000);
  eq(balanceAll.incomeBuckets.get("2025")-balanceAll.buckets.get("2025"),-10000);
  PeriodTotals salaryOnly=new PeriodTotals(2,YearMonth.now(),9);salaryOnly.add("2020-02-29",1,5,true);
  eq(salaryOnly.balance(),1);eq(salaryOnly.buckets.get("2020"),0);eq(salaryOnly.incomeBuckets.get("2020"),1);
  PeriodTotals spentOnly=new PeriodTotals(0,YearMonth.of(2026,1),9);spentOnly.add("2026-01-01",100,8);eq(spentOnly.balance(),-100);
  eq(new PeriodTotals(1,YearMonth.now(),9).balance(),0);
  large.add("2020-01-01",999999999L,0,true);eq(large.balance(),-3999999996L);
  PeriodTotals people=new PeriodTotals(2,YearMonth.now(),9);
  for(int category=6;category<=9;category++){people.add("2026-12-01",100,category,true);eq(people.incomeCategories[category],100);}
  eq(people.balance(),400);people.add("2026-12-01",50,0,true);eq(people.incomeCategories[0],50);eq(people.balance(),450);
  System.out.println("PASS: expense/income/balance by month/year/all, no monthly carry, negative/empty balances, categories, cents, leap day and large totals");
 }
}
