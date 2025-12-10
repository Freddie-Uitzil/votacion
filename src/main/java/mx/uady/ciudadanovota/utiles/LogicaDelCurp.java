package mx.uady.ciudadanovota.utiles;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

//aqui tenemos la logica de la curp
public class LogicaDelCurp {
    
    private static final String CODIGO_YUCATAN = "YN";
    
  
    public static boolean validarFormatoCurp(String curp) {
        if (curp == null || curp.length() != 18) {
            return false;
        }
        
        curp = curp.toUpperCase();
        
        
        String regex = "^[A-Z]{4}[0-9]{6}[HM]YN[B-DF-HJ-NP-TV-Z]{3}[A-Z0-9]{2}$";
        if (!Pattern.matches(regex, curp)) {
            return false;
        }
        
        // Validar que el estado sea YN (Yucatán)
        String codigoEstado = curp.substring(11, 13);
        if (!CODIGO_YUCATAN.equals(codigoEstado)) {
            return false;
        }
        
        // Validar que la fecha sea válida
        try {
            LocalDate fecha = extraerFechaNacimiento(curp);
            if (fecha.isAfter(LocalDate.now())) {
                return false; 
            }
        } catch (Exception e) {
            return false;
        }
        
        return true;
    }
    
    
    public static LocalDate extraerFechaNacimiento(String curp) {
        if (curp == null || curp.length() != 18) {
            throw new IllegalArgumentException("CURP inválida");
        }
        
        try {
            int anio = Integer.parseInt(curp.substring(4, 6));
            int mes = Integer.parseInt(curp.substring(6, 8));
            int dia = Integer.parseInt(curp.substring(8, 10));
            
          
            int anioActual = LocalDate.now().getYear() % 100;
            int anioCompleto = (anio <= anioActual) ? 2000 + anio : 1900 + anio;
            
            return LocalDate.of(anioCompleto, mes, dia);
        } catch (Exception e) {
            throw new IllegalArgumentException("Fecha inválida en la CURP: " + curp, e);
        }
    }
   
    public static String extraerSexo(String curp) {
        if (curp == null || curp.length() != 18) {
            throw new IllegalArgumentException("CURP inválida");
        }
        
        char sexo = curp.toUpperCase().charAt(10);
        return sexo == 'H' ? "Hombre" : "Mujer";
    }
    
   
    public static boolean esDeYucatan(String curp) {
        if (curp == null || curp.length() != 18) {
            return false;
        }
        return CODIGO_YUCATAN.equals(curp.toUpperCase().substring(11, 13));
    }
    
 
    public static int calcularEdad(String curp) {
        LocalDate fechaNacimiento = extraerFechaNacimiento(curp);
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }
    
    public static boolean esMenorDeEdad(String curp) {
        return calcularEdad(curp) < 18;
    }
    
    
    public static String determinarTipo(String curp) {
        return esMenorDeEdad(curp) ? "DEPENDIENTE" : "INDEPENDIENTE";
    }
}
