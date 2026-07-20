package java_project.Utils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java_project.Flight.Flight;

/**
 * Class to generate daily reports.
 */
public class ReportGenerator
{
    private final ArrayList<Flight> flights;

    public ReportGenerator(ArrayList<Flight> flights)
    {
        this.flights = flights;
    }

    /**
     * Class for Report Info (Date, passengers count, flights count)
     */
    public static class ReportInfo
    {
        private final String date;
        private final int passengersCount;
        private final int flightsCount;

        public ReportInfo(String date, int passengersCount, int flightsCount)
        {
            this.date = date;
            this.passengersCount = passengersCount;
            this.flightsCount = flightsCount;
        }

        // Getters only
        public String getDate()
        {
            return date;
        }

        public int getPassengersCount()
        {
            return passengersCount;
        }

        public int getFlightsCount()
        {
            return flightsCount;
        }
    };

    /*
     * Exception when a duplicated daily report occurs.
     */
    public static class ReportAlreadyExistsException extends Exception
    {
        public ReportAlreadyExistsException(String message)
        {
            super(message);
        }
    };

    /**
     * Generates a summary report for all flights given in the arraylist.
     * 
     * @param date         The date string
     * @param info         (C++ hack) 0 = Passengers count, 1 = flights count, this is to store the info.
     * 
     * @return             The report text string.
     */
    private String generateDailySummaryString(String date, int[] info)
    {
        StringBuilder sb = new StringBuilder();

        int totalFlights = flights.size();
        int activeFlights = 0;
        int cancelledFlights = 0;
        int totalPassengers = 0;
        int totalCapacity = 0;

        // The flights that dont have a pilot or a flightattendant
        ArrayList<Flight> understaffedFlights = new ArrayList<>();

        for (Flight flight : flights)
        {
            if ("Cancelled".equalsIgnoreCase(flight.getStateStr()))
                cancelledFlights++;
            else
                activeFlights++;

            // Accumulate capacity & occupancy
            totalPassengers += flight.getReservedSeatsCount();
            totalCapacity += flight.getMaxSeats();

            // Check staffing status
            if (flight.getPilot() == null || flight.getFlightAttendant() == null)
                understaffedFlights.add(flight);
        }

        info[0] = totalPassengers;
        info[1] = totalFlights;

        // Calculate Average Occupancy Rate
        double avgOccupancy = totalCapacity > 0 
            ? ((double) totalPassengers / totalCapacity) * 100 
            : 0.0;

        // --- Build Report ---
        sb.append("====================================================\n");
        sb.append("          DAILY FLIGHT OPERATIONS REPORT            \n");
        sb.append("          Date: ").append(date).append("\n");
        sb.append("====================================================\n\n");

        sb.append("--- OPERATIONAL SUMMARY ---\n");
        sb.append(String.format("Total Monitored Flights : %d\n", totalFlights));
        sb.append(String.format("Active / Boarding       : %d\n", activeFlights));
        sb.append(String.format("Cancelled Flights       : %d\n", cancelledFlights));
        sb.append(String.format("Total Booked Passengers : %d\n", totalPassengers));
        sb.append(String.format("Average Occupancy Rate  : %.2f%%\n\n", avgOccupancy));

        sb.append("--- DETAILED FLIGHTS MANIFEST ---\n");
        sb.append(String.format("%-10s | %-20s | %-12s | %-10s\n", "Flight ID", "Destination", "Occupancy", "Status"));
        sb.append("----------------------------------------------------\n");
        for (Flight flight : flights)
        {
            String occupancyStr = String.format("%d/%d", flight.getReservedSeatsCount(), flight.getMaxSeats());
            sb.append(String.format("%-10d | %-20s | %-12s | %-10s\n", 
                flight.getId(), flight.getDestination(), occupancyStr, flight.getStateStr()));
        }

        sb.append("\n");

        sb.append("--- STAFFING AND COMPLIANCE WARNINGS ---\n");
        if (understaffedFlights.isEmpty())
        {
            sb.append("[OK] All active flights are fully staffed.\n");
        } 
        else
        {
            sb.append("[WARNING] The following flights are understaffed:\n");
            for (Flight flight : understaffedFlights)
            {
                ArrayList<String> missing = new ArrayList<>();
                if (flight.getPilot() == null)
                    missing.add("PILOT");
                if (flight.getFlightAttendant() == null)
                    missing.add("FLIGHT ATTENDANT");

                sb.append(String.format("  - Flight %d to %s is missing: %s\n", 
                    flight.getId(), flight.getDestination(), String.join(" and ", missing)));
            }
        }
        sb.append("====================================================\n");

        return sb.toString();
    }

    /**
     * Writes the report out to a local text file.
     * 
     * @param date       The date string.
     * 
     * @return          True on success, false otherwise
     */
    public boolean exportReportToFile(String date)
    {
        // 0 = Flights Count, 1 = Passengers Count
        int[] info = new int[2];
        String reportContent = generateDailySummaryString(date, info);
        String fileName = String.format("%s_%d_%d", date, info[0], info[1]);

        File folder = new File(Constants.REPORTS_FOLDER);
        if (!folder.exists())
            folder.mkdir();

        try
        {
            File file = new File(Constants.REPORTS_FOLDER + "/" + fileName + ".txt");

            if (!file.createNewFile())
                return false;

            PrintWriter out = new PrintWriter(new FileWriter(file));
            out.print(reportContent);
            out.close();

            System.out.println("Report successfully written to: " + fileName);
            return true;
        } 
        catch (IOException e) 
        {
            System.err.println("Error writing daily report file: " + e.getMessage());
        }

        return false;
    }
};
