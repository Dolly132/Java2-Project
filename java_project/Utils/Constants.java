package java_project.Utils;

import java.util.Map;

/**
 * Class for Important static constants as well as ClassType enum.
 */
public final class Constants
{
    public static final String  INFO_SEPARATOR                      = "-----------------------------";
    public static final int     DEFAULT_FLIGHT_MAX_SEATS            = 20;
    public static final String  DEFAULT_FLIGHT_DESTINATION          = "Gaza"; // bruh xD
    public static final String  FILE_INFO_SEPARATOR                 = "||";
    public static final String  FILE_INFO_SEPARATOR_REGEX           = "\\|\\|";
    public static final int     CLASS_NORMAL_PERSON_ATTRS_COUNT     = 4;
    public static final int     CLASS_EMPLOYEE_ATTRS_COUNT          = 6;
    public static final int     CLASS_PILOT_ATTRS_COUNT             = 10;
    public static final int     CLASS_FLIGHTATTENDANT_ATTRS_COUNT   = 9;
    public static final int     CLASS_PASSENGER_ATTRS_COUNT         = 8;
    public static final int     CLASS_FLIGHT_ATTRS_COUNT            = 4;
    public static final String  REPORTS_FOLDER                      = "./reports";

    public static final String  PROJECT_NAME                        = "Airport System";
    public enum ClassType
    {
        CLASS_NORMAL_PERSON, // A normal person (Unemployed)
        CLASS_EMPLOYEE, // A normal employee with no specific title (Not a pilot nor a flight attendant)
        CLASS_FLIGHT, // A flight
        CLASS_PASSENGER, // A passenger
        CLASS_FLIGHTATTENDANT, // A flight attendant
        CLASS_PILOT, // A Pilot...
    }

    private static final Map<ClassType, String> FILE_MAP = Map.of(
        ClassType.CLASS_NORMAL_PERSON, "./data/normal_people_log.txt",
        ClassType.CLASS_EMPLOYEE, "./data/employees_log.txt",
        ClassType.CLASS_FLIGHT, "./data/flights.txt",
        ClassType.CLASS_PASSENGER, "./data/passengers.txt",
        ClassType.CLASS_FLIGHTATTENDANT, "./data/flight_attendants.txt",
        ClassType.CLASS_PILOT, "./data/pilots.txt"
    );

    public static Map<ClassType, String> getClassesMap()
    {
        return FILE_MAP;
    }
};
