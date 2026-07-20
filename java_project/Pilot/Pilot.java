package java_project.Pilot;

import java.util.*;
import java_project.Employee.Employee;
import java_project.Flight.Flight;
import java_project.Utils.Constants;

public class Pilot extends Employee
{
    private int flyHours;
    private ArrayList<String> certificates;
    private ArrayList<String> licenses;

    private Flight flight = null;
    private int flightId = -1;

    public Pilot(String name, int id, String nationality, int salary, String shift,
                int flyHours, String[] certificates, String[] licenses)
    {
        super(name, id, nationality, salary, shift);
        this.flyHours = flyHours;
        if (certificates != null && certificates.length > 0)
        {
            this.certificates = new ArrayList<>(Arrays.asList(certificates));
        }

        if (licenses != null && licenses.length > 0)
        {
            this.licenses = new ArrayList<>(Arrays.asList(licenses));
        }
    }

    public Pilot(String name, int id, String nationality)
    {
        this(name, id, nationality, 0, "None", 0, null, null);
    }

    public Pilot(String name, int id, int salary, int flyHours)
    {
        this(name, id, "Unknown", salary, "None", flyHours, null, null);
    }

    public int getFlyHours()
    {
        return flyHours;
    }

    public void increaseFlyHours(int x)
    {
        try
        {
            increaseFlyHoursEx(x);
        }
        catch (PilotFlyHoursException e)
        {
            // There is seriously nothing I can do about it...
        }
    }

    public void increaseFlyHoursEx(int x) throws PilotFlyHoursException
    {
        if (x > 0)
        {
            flyHours += x;
            return;
        }

        throw new PilotFlyHoursException("Invalid increment number for Pilot Fly hours!");
    }

    public void setFlyHours(int flyHours)
    {
        if (flyHours < 0)
            throw new IllegalArgumentException("Cannot set fly hours to negative");

        this.flyHours = flyHours;
    }

    public String getLicenses()
    {
        if (licenses != null)
            return String.join(", ", licenses);

        return "";
    }

    public String getCertificates()
    {
        if (certificates != null)
            return String.join(", ", certificates);

        return "";
    }

    public void addLicense(String license)
    {
        if (licenses == null)
        {
            licenses = new ArrayList<>();
        }

        licenses.add(license);
    }

    public void addCertificate(String certificate)
    {
        if (certificates == null)
        {
            certificates = new ArrayList<>();
        }

        certificates.add(certificate);
    }

    public void setCertificates(String[] certificates)
    {
        this.certificates = null;
        this.certificates = new ArrayList<>(Arrays.asList(certificates));
    }

    public void setLicenses(String[] licenses)
    {
        this.licenses = null;
        this.licenses = new ArrayList<>(Arrays.asList(licenses));
    }

    public Flight getFlight()
    {
        return flight;
    }

    public void setFlight(Flight flight)
    {
        // Stop if this was already assigned as the pilot's flight
        if (flight != null && flight == this.flight)
            return;

        Flight oldFlight = this.flight;
        if (oldFlight != null)
            oldFlight.setPilot(null, true);

        this.flight = flight;
        if (flight == null)
            return;

        flight.setPilot(this, true);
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
        System.out.print("Title: Pilot\n");
        System.out.printf("Fly Hours: %d\nCertificates: %s\nLicenses: %s\n",
            flyHours, getCertificates(), getLicenses()
        );

        System.out.print(Constants.INFO_SEPARATOR);
    }

    @Override
    public String toString()
    {
        return String.format("%s%s%d%s%s%s%s%s%d",
            super.toString(), Constants.FILE_INFO_SEPARATOR,
            getFlyHours(), Constants.FILE_INFO_SEPARATOR,
            getCertificates(), Constants.FILE_INFO_SEPARATOR,
            getLicenses(), Constants.FILE_INFO_SEPARATOR,
            getFlight() == null ? -1 : getFlight().getId()
        );
    }
};
