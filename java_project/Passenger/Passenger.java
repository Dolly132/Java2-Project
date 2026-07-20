package java_project.Passenger;

import java_project.Flight.Flight;
import java_project.Flight.Seat;
import java_project.Person;
import java_project.Utils.Constants;

public class Passenger extends Person
{
    private final int passportId;
    private final String passportEndDate;
    private String destination;

    private Flight flight;
    private int flightId = -1;

    private Seat seat;
    private int seatId = -1;

    public Passenger(String name, int id, String nationality,
                int passportId, String passportEndDate, String destination)
    {
        super(name, id, nationality);
        this.passportId = passportId;
        this.passportEndDate = passportEndDate;
        this.destination = destination;
        flight = null;
        seat = null;
    }

    // Getters only, we don't handle passport changes :D
    public int getPassportId()
    {
        return passportId;
    }

    public String getPassportEndDate()
    {
        return passportEndDate;
    }

    public String getDestination()
    {
        return destination;
    }

    public void setDestination(String destination)
    {
        this.destination = destination;
    }

    public Flight getFlight()
    {
        return flight;
    }

    public void setFlight(Flight flight)
    {
        this.flight = flight;
        this.flightId = (flight == null) ? -1 : flight.getId();
        if (flight == null)
            destination = "Unknown";
    }

    public int getFlightId()
    {
        return flightId;
    }

    public void setFlightId(int flightId)
    {
        this.flightId = flightId;
    }

    public Seat getSeat()
    {
        if (getFlight() == null)
            return null;

        return seat;
    }

    public void setSeat(Seat seat)
    {
        if (getFlight() == null)
            return;

        this.seat = seat;
        this.seatId = (seat == null) ? -1 : seat.getId();
    }

    public int getSeatId()
    {
        return seatId;
    }

    public void setSeatId(int seatId)
    {
        this.seatId = seatId;
    }

    @Override
    public void displayInfo()
    {
        super.displayInfo(false);
        System.out.print("Title: Passenger\n");
        System.out.printf("Passport ID: %d, Passport End Date: %s\nDestination: %s\n",
            passportId, passportEndDate, destination
        );
    }

    @Override
    public String toString()
    {
        return String.format("%s%s%d%s%s%s%s%s%d%s%d",
            super.toString(), Constants.FILE_INFO_SEPARATOR,
            getPassportId(), Constants.FILE_INFO_SEPARATOR,
            getPassportEndDate(), Constants.FILE_INFO_SEPARATOR,
            destination, Constants.FILE_INFO_SEPARATOR,
            getFlightId(), Constants.FILE_INFO_SEPARATOR,
            getSeatId()
        );
    }
};
