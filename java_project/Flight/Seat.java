package java_project.Flight;

import java_project.Passenger.Passenger;

public class Seat
{
    private int id;
    private Flight flight = null;
    private Passenger passenger = null;

    public Seat(Flight flight, Passenger passenger, int id)
    {
        this.flight = flight;
        this.passenger = passenger;
        this.id = id;
    }

    public static Seat reserveMe(Flight flight, Passenger passenger, int id)
    {
        Seat seat = new Seat(flight, passenger, id);
        if (passenger != null)
        {
            passenger.setFlight(flight);
            passenger.setSeat(seat);
        }

        return seat;
    }

    public int getId()
    {
        return id;
    }

    public Flight getFlight()
    {
        return flight;
    }

    public Passenger getPassenger()
    {
        return passenger;
    }

    public boolean isAvailable()
    {
        if (flight == null)
            return false;

        return passenger == null;
    }
};
