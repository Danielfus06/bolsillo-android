import es.bolsillo.app.Money;
public class MoneyTest {
 public static void main(String[] args){
  check(Money.parse("12,50")==1250);check(Money.parse("0.01")==1);check(Money.parse(" 52 ")==5200);check(Money.parse("9999999,99")==999999999L);
  for(String s:new String[]{"0","-1","1,234","1.000,00","NaN","1e3","","10000000",".5","1,2.3"}){boolean failed=false;try{Money.parse(s);}catch(IllegalArgumentException e){failed=true;}check(failed);}
  check(Money.parse(Money.input(123456))==123456);check(Money.format(1250).contains("12,50"));
  System.out.println("16 money validation checks passed");
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
}
