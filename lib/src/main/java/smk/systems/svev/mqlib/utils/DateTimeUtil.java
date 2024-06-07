package smk.systems.svev.mqlib.utils;

import lombok.NonNull;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;

import javax.xml.datatype.XMLGregorianCalendar;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.regex.Pattern;

public class DateTimeUtil {

    private DateTimeUtil() {}

    private static final Locale RU = Locale.forLanguageTag("ru");

    private static final ZoneId TZ = ZoneId.systemDefault();

    public static final ZoneOffset DEFAULT_ZONE_OFFSET = ZoneOffset.ofHours( 3 );

    public static final String DATE_PATTERN_FOR_PATH = "yyyy-MM-dd";
    public static final String DATE_PATTERN = "dd.MM.yyyy";
    public static final String DATE_TIME_PATTERN = "dd.MM.yyyy HH:mm";
    public static final String FORM_DATE_PATTERN = "yyyy-MM-dd";

    public static final Pattern REGEXP_TIME_PATTERN     = Pattern.compile(".*\\d{2}:\\d{2}.*");
    public static final Pattern REGEXP_PERIOD_PATTERN   = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}(\\s+\\d{2}:\\d{2}(:\\d+)?)?)?\\s*-\\s*(\\d{2}\\.\\d{2}\\.\\d{4}(\\s+\\d{2}:\\d{2}(:\\d+)?)?)?");

    /**
     * Формат: yyyy.MM.dd hh:mm
     */
    public static final DateTimeFormatter DATE_TIME_FORMATTER = ofPattern( DATE_TIME_PATTERN ).withZone( TZ );
    public static final DateTimeFormatter XML_GREGORIAN_FORMATTER = ofPattern( "yyyy-MM-dd'T'HH:mm:ss.SSS" );

    public static final DateTimeFormatter ISO_8601_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx")
            .withZone( TZ );

    /**
     * Формат: dd.MM.yyyy
     */
    public static final DateTimeFormatter DATE_FORMATTER = ofPattern( DATE_PATTERN );


    public static DateTimeFormatter ofPattern(@NonNull String pattern) {
        return DateTimeFormatter.ofPattern( pattern ).withLocale( RU ).withZone( TZ );
    }

    public static String format(@NonNull String pattern, LocalDate date ) {
        if ( date == null ) return "";
        return ofPattern( pattern ).format( date );
    }
/*
    @SneakyThrows
    public static XMLGregorianCalendar toXMLGregorianCalendar(LocalDate localDate) {
        GregorianCalendar calendar = GregorianCalendar.from( localDate.atStartOfDay( TZ ));
        XMLGregorianCalendar xmlGregorianCalendar = DatatypeFactory.newInstance().newXMLGregorianCalendar(calendar);
        xmlGregorianCalendar.setTimezone(DatatypeConstants.FIELD_UNDEFINED);
        return xmlGregorianCalendar;
    }
*/
    @SneakyThrows
    public static LocalDate toLocalDate(XMLGregorianCalendar xmlGregorianCalendar) {
        if (xmlGregorianCalendar == null) return null;
        GregorianCalendar calendar = xmlGregorianCalendar.toGregorianCalendar();
        ZonedDateTime zonedDateTime = calendar.toZonedDateTime();
        return zonedDateTime.toLocalDate();
    }

    @SneakyThrows
    public static String formatXMLGregorianCalendar(LocalDate localDate) {
        if ( localDate == null ) return null;
        OffsetDateTime odt = localDate.atStartOfDay( TZ ).toOffsetDateTime();
        return XML_GREGORIAN_FORMATTER.format( odt );
    }

    public static boolean hasTime(String date) {
        return REGEXP_TIME_PATTERN.matcher( date ).matches();
    }

    public static boolean isPeriod(String s) {
        return REGEXP_PERIOD_PATTERN.matcher( s ).matches();
    }

    public static ImmutablePair<OffsetDateTime, OffsetDateTime> splitToOffsetDateTimePair(String str) {
        if (StringUtils.isNotBlank( str )) {
            String[] dates = str.split("\\s*-\\s*");
            if (dates.length > 0 && dates.length <= 2) {
                OffsetDateTime d1 = toOffsetDateTime(dates[0]);
                OffsetDateTime d2;
                if (dates.length > 1 || DateTimeUtil.isPeriod(str))
                    d2 = dates.length == 2 ? toOffsetDateTime(dates[1]) : null;
                else
                    d2 = d1;
                return ImmutablePair.of(d1, d2);
            }
        }
        return ImmutablePair.nullPair();
    }

    public static ImmutablePair<LocalDate, LocalDate> splitToLocalDatePair(String str) {
        if (StringUtils.isNotBlank( str )) {
            String[] dates = str.split("\\s*-\\s*");
            if (dates.length > 0 && dates.length <= 2) {
                LocalDate d1 = toLocalDate(dates[0]);
                LocalDate d2;
                if (dates.length > 1 || DateTimeUtil.isPeriod(str))
                    d2 = dates.length == 2 ? toLocalDate(dates[1]) : null;
                else
                    d2 = d1;
                return ImmutablePair.of(d1, d2);
            }
        }
        return ImmutablePair.nullPair();
    }

    public static LocalDate toLocalDate(String date) {
        return toLocalDate( date, DateTimeUtil.DATE_FORMATTER, null );
    }

    public static LocalDate toLocalDate(String date, DateTimeFormatter formatter, LocalDate defValue) {
        return StringUtils.isNotBlank(date) ? LocalDate.parse(date, formatter) : defValue;
    }

    public static OffsetDateTime toOffsetDateTime(String date) {
        return toOffsetDateTime( date, DateTimeUtil.DATE_TIME_FORMATTER, null );
    }

    public static OffsetDateTime toOffsetDateTime(String date, DateTimeFormatter formatter, OffsetDateTime defValue) {
        return (StringUtils.isNotBlank(date)) ? ZonedDateTime.parse(date, formatter).toOffsetDateTime() : defValue;
    }

    public static String toString(LocalDate date){
        return date != null ? DateTimeUtil.format(DateTimeUtil.DATE_PATTERN, date) : null;
    }

    public static ImmutablePair<OffsetDateTime, OffsetDateTime> createOffsetDateTimePair(LocalDate date){
        if(date == null){
            return ImmutablePair.nullPair();
        }
        return new ImmutablePair<>
                (DateTimeUtil.toOffsetDateTime(date, LocalTime.MIN), DateTimeUtil.toOffsetDateTime(date, LocalTime.MAX));
    }

    public static OffsetDateTime toOffsetDateTime(LocalDate date, LocalTime time) {
        return date != null ? OffsetDateTime.of(date, time, DEFAULT_ZONE_OFFSET ) : null;
    }


    public static boolean isBeforeOrEqual(LocalDate date, LocalDate compareToDate) {
        if (date == null || compareToDate == null) {
            return false;
        }
        return !compareToDate.isAfter(date);
    }

    public static boolean isAfterOrEqual(LocalDate date, LocalDate compareToDate) {
        if (date == null || compareToDate == null) {
            return false;
        }
        return !compareToDate.isBefore(date);
    }
}

