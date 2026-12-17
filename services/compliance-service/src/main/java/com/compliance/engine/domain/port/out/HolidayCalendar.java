package com.compliance.engine.domain.port.out;

import com.compliance.engine.domain.model.DateRange;
import com.compliance.engine.domain.model.WorkingDayCalendar;

/** Festivos nacionales, autonómicos y locales que afectan a una empresa. */
public interface HolidayCalendar {

    WorkingDayCalendar forLocation(String regionCode, String municipalityCode, DateRange range);
}
