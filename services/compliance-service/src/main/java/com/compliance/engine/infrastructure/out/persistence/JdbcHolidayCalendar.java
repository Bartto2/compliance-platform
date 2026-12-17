package com.compliance.engine.infrastructure.out.persistence;

import com.compliance.engine.domain.model.DateRange;
import com.compliance.engine.domain.model.WorkingDayCalendar;
import com.compliance.engine.domain.port.out.HolidayCalendar;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;

/** Lee los festivos de la tabla {@code holiday}: los nacionales ('ES'), los de la comunidad y los del municipio. */
@Component
class JdbcHolidayCalendar implements HolidayCalendar {

    /** Se amplía un mes por si un plazo de fin de rango se traslada al mes siguiente. */
    private static final String HOLIDAYS = """
            select day from holiday
            where region_code in ('ES', :region, :municipality)
              and day between cast(:from as date) and cast(:to as date) + 31""";

    private final JdbcClient jdbc;

    JdbcHolidayCalendar(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public WorkingDayCalendar forLocation(String regionCode, String municipalityCode, DateRange range) {
        var days = jdbc.sql(HOLIDAYS)
                .param("region", regionCode)
                .param("municipality", municipalityCode)
                .param("from", range.from())
                .param("to", range.to())
                .query(LocalDate.class)
                .list();
        return new WorkingDayCalendar(new HashSet<>(days));
    }
}
