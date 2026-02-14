package gt.com.chn.prestamos.domain.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class CalculadoraPrestamo {

    private static final MathContext PRECISION = new MathContext(10, RoundingMode.HALF_UP);
    private static final int MESES_POR_ANIO = 12;

    private CalculadoraPrestamo() {}

    public static BigDecimal calcularCuotaMensual(BigDecimal montoAprobado, BigDecimal tasaInteresAnual, int plazoMeses) {
        if (tasaInteresAnual.compareTo(BigDecimal.ZERO) == 0) {
            return montoAprobado.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        }

        BigDecimal tasaMensual = tasaInteresAnual
                .divide(BigDecimal.valueOf(100), PRECISION)
                .divide(BigDecimal.valueOf(MESES_POR_ANIO), PRECISION);

        BigDecimal unoMasTasa = BigDecimal.ONE.add(tasaMensual);
        BigDecimal potencia = unoMasTasa.pow(plazoMeses, PRECISION);
        BigDecimal numerador = montoAprobado.multiply(tasaMensual).multiply(potencia);
        BigDecimal denominador = potencia.subtract(BigDecimal.ONE);

        return numerador.divide(denominador, 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calcularMontoTotal(BigDecimal cuotaMensual, int plazoMeses) {
        return cuotaMensual.multiply(BigDecimal.valueOf(plazoMeses)).setScale(2, RoundingMode.HALF_UP);
    }
}
