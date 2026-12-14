package ro.dam.salafitness.application.dtos;

import java.math.BigDecimal;
import java.time.YearMonth;

public record OreLucrateDTO(Integer idAngajat, YearMonth luna, BigDecimal oreLucrate) {
}
