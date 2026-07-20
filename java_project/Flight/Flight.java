package java_project.Flight;

import java.util.ArrayList;
import java_project.FlightAttendant.FlightAttendant;
import java_project.Identifier;
import java_project.Passenger.Passenger;
import java_project.Pilot.Pilot;
import java_project.Utils.Constants;

enum FlightState
{
    STATE_SCHEDULED,
    STATE_BOARDING,
    STATE_DEPARTED,
    STATE_CANCELLED
};

public class Flight implements Identifier
{
    private static int flightsCount;
    private int id;
    private String destination;
    private final int maxSeats;
    private final Seat[] seats;
    private FlightState state;
    public final static String[] states = {"Scheduled", "Boarding", "Departed", "Cancelled"};

    private static int lastFlightIndex; // This is just to let the program know how to set the perfect unique id for this flight
    private Pilot pilot = null;
    private FlightAttendant flightAttendant = null;

    public static class FlightDuplicateIdException extends Exception
    {
        public FlightDuplicateIdException(String message)
        {
            super(message);
        }
    };

    public Flight(String destination, int maxSeats, int id)
    {
        this.id = id;
        this.destination = destination;
        this.maxSeats = maxSeats;

        seats = new Seat[maxSeats];
        ++flightsCount;
        lastFlightIndex = id;
    }

    public Flight(String destination, int maxSeats)
    {
        this(destination, maxSeats, lastFlightIndex == -1 ? flightsCount + 1 : lastFlightIndex + 1);
    }

    // As the project asked... tho I have no idea why this constructor is even needed...
    public Flight(int specificId)
    {
        this(Constants.DEFAULT_FLIGHT_DESTINATION, Constants.DEFAULT_FLIGHT_MAX_SEATS, specificId);
    }

    public String getStateStr()
    {
        for (int i = 0; i < FlightState.values().length; i++)
        {
            FlightState thisState = FlightState.values()[i];
            if (thisState == state)
                return states[i];
        }

        return states[states.length - 1];
    }

    private FlightState getStateFromStr(String str)
    {
        for (int i = 0; i < states.length; i++)
        {
            if (str.equalsIgnoreCase(states[i]))
                return FlightState.values()[i];
        }

        return FlightState.STATE_CANCELLED;
    }

    private void setState(FlightState state)
    {
        this.state = state;
    }

    public void setState(String state)
    {
        setState(getStateFromStr(state));
    }

    public boolean isFlightCancelled()
    {
        return state == FlightState.STATE_CANCELLED;
    }

    public String[] getAvailableStates()
    {
        ArrayList<String> availableStates = new ArrayList<>();

        boolean getThis = false;
        for (int i = 0; i < FlightState.values().length; i++)
        {
            FlightState thisState = FlightState.values()[i];
            if (thisState == state)
            {
                getThis = true;
            }

            if (getThis)
            {
                availableStates.add(states[i]);
            }
        }

        if (availableStates.isEmpty())
            return null;

        return availableStates.toArray(new String[0]);
    }

    @Override
    public int getId()
    {
        return id;
    }

    @Override
    public void setId(int id)
    {
        this.id = id;
    }

    // Getter only, can't change it...
    public int getMaxSeats()
    {
        return maxSeats;
    }

    public String getDestination()
    {
        return destination;
    }

    public void setDestination(String destination)
    {
        this.destination = destination;
    }

    public Pilot getPilot()
    {
        return pilot;
    }

    public void setPilot(Pilot pilot)
    {
        setPilot(pilot, false);
    }

    public void setPilot(Pilot pilot, boolean dontCallMe)
    {
        // Just stop if the pilot was already assigned
        if (pilot != null && pilot == this.pilot)
            return;

        Pilot oldPilot = this.pilot;
        if (!dontCallMe && oldPilot != null && oldPilot.getFlight() != null)
            oldPilot.setFlight(null);

        this.pilot = pilot;
        if (pilot == null)
            return;

        pilot.setFlight(this);
    }

    public FlightAttendant getFlightAttendant()
    {
        return flightAttendant;
    }

    public void setFlightAttendant(FlightAttendant flightAttendant)
    {
        setFlightAttendant(flightAttendant, false);
    }

    public void setFlightAttendant(FlightAttendant flightAttendant, boolean dontCallMe)
    {
        // Just stop if the flight attendant was already assigned
        if (flightAttendant != null && flightAttendant == this.flightAttendant)
            return;

        FlightAttendant oldFlightAttendant = this.flightAttendant;
        if (!dontCallMe && oldFlightAttendant != null && oldFlightAttendant.getFlight() != null)
            oldFlightAttendant.setFlight(null);

        this.flightAttendant = flightAttendant;
        if (flightAttendant == null)
            return;

        flightAttendant.setFlight(this);
    }

    public int getAvailableSeatsCount()
    {
        int count = 0;
        for (int i = 0; i < maxSeats; i++)
        {
            Seat seat = seats[i];
            if (seat == null || seat.isAvailable())
                count++;
        }

        return count;
    }

    public int getReservedSeatsCount()
    {
        return maxSeats - getAvailableSeatsCount();
    }

    public void reserveSeat(Passenger passenger, int id) throws Exception
    {
        // The flight is already full!
        if (getAvailableSeatsCount() == 0)
            throw new FlightFullException("Flight cannot accept more passengers, exceeded the maximum: "+ maxSeats);

        // Pick the first possible seat available
        if (id == -1)
        {
            // If the passenger already has a seat in this flight.
            if (this == passenger.getFlight() && passenger.getSeatId() >= 0)
            {
                throw new DuplicatePassengerException(passenger.getName() + " already has a seat in this flight.");
            }

            for (int i = 0; i < seats.length; i++)
            {
                Seat seat = seats[i];
                if (seat == null)
                {
                    seat = Seat.reserveMe(this, passenger, i);
                    seats[i] = seat;
                    break;
                }
            }

            return;
        }

        Seat seat = seats[id];

        // Just a safety check
        if (seat != null && seat.getPassenger() != passenger)
        {
            throw new FlightSeatAlreadyReserved("Seat is already taken ["+id+"] By: " + seat.getPassenger().getName());
        }

        seat = Seat.reserveMe(this, passenger, id);
        seats[id] = seat;
    }

    // This is just to make this passenger take the first available seat.
    public void reserveSeat(Passenger passenger) throws Exception
    {
        reserveSeat(passenger, -1);
    }

    public void removePassenger(Passenger passenger)
    {
        if (passenger == null)
            return;

        for (int i = 0; i < maxSeats; i++)
        {
            if (passenger.getSeatId() == i)
            {
                seats[i] = null;
                passenger.setSeat(null);
                passenger.setFlight(null);
                break;
            }
        }
    }

    public void removeAllPassengers()
    {
        for (int i = 0; i < maxSeats; i++)
        {
            if (seats[i] == null)
                continue;

            Passenger passenger = seats[i].getPassenger();
            if (passenger == null)
                continue;

            seats[i] = null;
            passenger.setSeat(null);
            passenger.setFlight(null);
        }
    }

    public Seat getSeatAtIndex(int i)
    {
        return seats[i];
    }

    @Override
    public String toString()
    {
        return String.format("%d%s%s%s%d%s%s",
            getId(), Constants.FILE_INFO_SEPARATOR,
            getDestination(), Constants.FILE_INFO_SEPARATOR,
            getMaxSeats(), Constants.FILE_INFO_SEPARATOR,
            getStateStr()
        );
    }
}
