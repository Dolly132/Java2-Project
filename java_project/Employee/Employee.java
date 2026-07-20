package java_project.Employee;

import java_project.FlightAttendant.FlightAttendant;
import java_project.Person;
import java_project.Pilot.Pilot;
import java_project.Utils.Constants;

public class Employee extends Person
{
    private int salary;
    private String shift;

    public Employee(String name, int id, String nationality, int salary, String shift)
    {
        super(name, id, nationality);
        this.salary = salary;
        this.shift = shift;
    }

    public Employee(String name, int id, int salary, String shift)
    {
        this(name, id, "Unknown", salary, shift);
    }

    public Employee(String name, int id)
    {
        this(name, id, "Unknown", 0, "Unknown");
    }

    public int getSalary()
    {
        return salary;
    }

    public void setSalary(int salary)
    {
        this.salary = salary;
    }

    public String getShift()
    {
        return shift;
    }

    public void setShift(String shift)
    {
        try
        {
            setShiftEx(shift);
        }
        catch (EmplyeeShiftException e)
        {
            System.err.println(e.getMessage());
        }
    }

    public void setShiftEx(String shift) throws EmplyeeShiftException
    {
        if (shift.equalsIgnoreCase("Morning") || shift.equalsIgnoreCase("Evening") || shift.equalsIgnoreCase("Night"))
        {
            this.shift = shift;
        }
        else
        {
            throw new EmplyeeShiftException("Invalid shift. Please enter 'Morning', 'Evening', or 'Night'.");
        }
    }

    public boolean isPilot()
    {
        return this instanceof Pilot;
    }

    public boolean isFlightAttendant()
    {
        return this instanceof FlightAttendant;
    }

    @Override
    public void displayInfo()
    {
        super.displayInfo(false);

        System.out.println("Job Title: " + this.getClass().getSimpleName());
        System.out.println(Constants.INFO_SEPARATOR);
    }

    @Override
    public String toString()
    {
        return String.format("%s%s%d%s%s",
            super.toString(), Constants.FILE_INFO_SEPARATOR,
            getSalary(), Constants.FILE_INFO_SEPARATOR,
            getShift()
        );
    }
};
