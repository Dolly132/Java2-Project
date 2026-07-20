package java_project.FlightAttendant;

import java.util.*;
import java_project.Employee.Employee;
import java_project.Flight.Flight;
import java_project.Utils.Constants;

public class FlightAttendant extends Employee
{
    private int flightsCount;
    private ArrayList<String> languages;

    private Flight flight = null;
    private int flightId = -1;

    public FlightAttendant(String name, int id, String nationality, int salary, String shift,
                int flightsCount, String[] languages)
    {
        super(name, id, nationality, salary, shift);
        this.flightsCount = flightsCount;

        if (languages != null && languages.length > 0)
        {
            this.languages = new ArrayList<>(Arrays.asList(languages));
        }
    }

    public FlightAttendant(String name, int id, int salary, int flightsCount)
    {
        this(name, id, "Unknown", salary, "None", flightsCount, new String[]{"English"});
    }

    public int getFlightsCount()
    {
        return flightsCount;
    }

    public void setFlightsCount(int flightsCount)
    {
        if (flightsCount < 0)
        {
            throw new IllegalArgumentException("Flights Count cannot be negative");
        }

        this.flightsCount = flightsCount;
    }

    public void increaseFlightsCountByOne()
    {
        ++flightsCount;
    }

    public String getLanguages()
    {
        if (languages != null)
            return String.join(", ", languages);

        return "English"; // By default
    }

    public void setLanguages(String[] languages)
    {
        this.languages = null;
        this.languages = new ArrayList<>(Arrays.asList(languages));
    }

    public Flight getFlight()
    {
        return flight;
    }

    public void setFlight(Flight flight)
    {
        // Stop if this was already assigned as the flight attendant's flight
        if (flight != null && flight == this.flight)
            return;

        Flight oldFlight = this.flight;
        if (oldFlight != null)
            oldFlight.setFlightAttendant(null, true);

        this.flight = flight;
        if (flight == null)
            return;

        flight.setFlightAttendant(this, true);
        flightId = flight.getId();
    }

    public int getFlightId()
    {
        return flightId;
    }

    public void setFlightId(int flightId)
    {
        this.flightId = flightId;
    }

    @Override
    public void displayInfo()
    {
        super.displayInfo(false);
        System.out.printf("Flights Count: %d\nLanguages: %s\n", flightsCount, getLanguages());
        System.out.println(Constants.INFO_SEPARATOR);
    }

    @Override
    public String toString()
    {
        return String.format("%s%s%d%s%s%s%d",
            super.toString(), Constants.FILE_INFO_SEPARATOR,
            getFlightsCount(), Constants.FILE_INFO_SEPARATOR,
            getLanguages(), Constants.FILE_INFO_SEPARATOR,
            getFlight() == null ? -1 : getFlight().getId()
        );
    }
};
