package es.bolsillo.app;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
public final class Money {
 public static long parse(String value) {
  String s=value.trim();
  if(!s.matches("[0-9]{1,7}([,.][0-9]{1,2})?")) throw new IllegalArgumentException("Introduce un importe válido, con hasta 2 decimales (ej. 12,50).");
  long n=new BigDecimal(s.replace(',','.')).movePointRight(2).longValueExact();
  if(n<=0 || n>999999999L) throw new IllegalArgumentException("El importe debe estar entre 0,01 y 9.999.999,99 €.");
  return n;
 }
 public static String format(long cents) {return NumberFormat.getCurrencyInstance(new Locale("es","ES")).format(BigDecimal.valueOf(cents,2));}
 public static String input(long cents) {return BigDecimal.valueOf(cents,2).toPlainString().replace('.',',');}
}
