package java_project.Utils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.time.LocalDate;

import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;

import java_project.Employee.Employee;
import java_project.Flight.Flight;
import java_project.FlightAttendant.FlightAttendant;
import java_project.Identifier;
import java_project.Passenger.Passenger;
import java_project.Person;
import java_project.Pilot.Pilot;
import java_project.Utils.ReportGenerator.ReportInfo;

/*
 * Final Class for Helper Functions to maintain the logic of the whole project.
 */
public final class Manager
{
    private static final ArrayList<Person>          m_arNormalPeople        = new ArrayList<>();
    private static final ArrayList<Employee>        m_arEmployees           = new ArrayList<>();
    private static final ArrayList<Flight>          m_arFlights             = new ArrayList<>();
    private static final ArrayList<Passenger>       m_arPassengers          = new ArrayList<>();
    private static final ArrayList<FlightAttendant> m_arFlightAttendants    = new ArrayList<>();
    private static final ArrayList<Pilot>           m_arPilots              = new ArrayList<>();

    private static MyPrintWriter m_pwNormalPeople;
    private static MyPrintWriter m_pwEmployees;
    private static MyPrintWriter m_pwFlights;
    private static MyPrintWriter m_pwPassengers;
    private static MyPrintWriter m_pwFlightAttendants;
    private static MyPrintWriter m_pwPilots;

    private Manager()
    {
    }

    /*
     * A custom class to freely change the printwriter handle across the class.
     */
    private static class MyPrintWriter
    {
        private PrintWriter writer;

        public MyPrintWriter(PrintWriter writer)
        {
            this.writer = writer;
        }

        public PrintWriter get()
        {
            return writer;
        }

        public void set(PrintWriter newWriter)
        { 
            this.writer = newWriter;
        }
    }

    /*
     * Retrieves the specified class object's class info (PrintHandler and the arraylist of the class type.).
     *
     * @param obj           The object of the class. (It's dynamically checked in the method's body)
     * 
     * @return              A map object contains the ClassType alongisde another Map containing print handler and ArrayList.
     */
    private static Map<Constants.ClassType, Map<MyPrintWriter, ArrayList<?>>> getClassHandlers(Object obj)
    {
        if (obj == null)
        {
            throw new IllegalArgumentException("Object is a null pointer");
        }

        if (obj instanceof Pilot)
            return Map.of(Constants.ClassType.CLASS_PILOT, Map.of(m_pwPilots, m_arPilots));

        if (obj instanceof FlightAttendant)
            return Map.of(Constants.ClassType.CLASS_FLIGHTATTENDANT, Map.of(m_pwFlightAttendants, m_arFlightAttendants));

        if (obj instanceof Employee)
            return Map.of(Constants.ClassType.CLASS_EMPLOYEE, Map.of(m_pwEmployees, m_arEmployees));

        if (obj instanceof Passenger)
            return Map.of(Constants.ClassType.CLASS_PASSENGER, Map.of(m_pwPassengers, m_arPassengers));

        if (obj instanceof Person)
            return Map.of(Constants.ClassType.CLASS_NORMAL_PERSON, Map.of(m_pwNormalPeople, m_arNormalPeople));

        if (obj instanceof Flight)
            return Map.of(Constants.ClassType.CLASS_FLIGHT, Map.of(m_pwFlights, m_arFlights));

        throw new IllegalArgumentException("Unknown object type: " + obj.getClass());
    }

    /*
     * Saves a specific identifier object (That has an Id) to its class's arraylist and its related file (Based on a flag).
     *
     * @param obj           The identifier object.
     * @param saveToFile    Whether or not to save the object to its relevant file.
     * 
     * @noreturn
     */
    public static void saveObj(Identifier obj, boolean saveToFile)
    {
        Map<Constants.ClassType, Map<MyPrintWriter, ArrayList<?>>> classInfo = getClassHandlers(obj);

        // Get the main entry
        Map.Entry<Constants.ClassType, Map<MyPrintWriter, ArrayList<?>>> outerEntry = 
            classInfo.entrySet().iterator().next();

        // Get the handlers entry
        Map.Entry<MyPrintWriter, ArrayList<?>> handlers = 
            outerEntry.getValue().entrySet().iterator().next();

        MyPrintWriter printHandler = handlers.getKey();
        ArrayList<?> arrayList = handlers.getValue();

        if (saveToFile && printHandler != null && printHandler.get() != null)
        {
            printHandler.get().println(obj.toString());
        }

        addItemToArrayList(arrayList, obj);
    }

    /*
     * Just a helper function to add a specific person and save it.
     *
     * @param person        The person object.
     * @param saveToFile    Whether or not to save the person object to the file.
     * 
     * @noreturn
     */
    public static void addPerson(Person person, boolean saveToFile)
    {
        saveObj(person, saveToFile);
    }

    /*
     * Just a helper function to add a specific flight and save it.
     *
     * @param person        The flight object.
     * @param saveToFile    Whether or not to save the flight object to the file.
     * 
     * @noreturn
     */
    public static void addFlight(Flight flight, boolean saveToFile)
    {
        saveObj(flight, saveToFile);
    }

    /*
     * Just a helper function to add a specific person and save it (Overloaded).
     *
     * @param person        The person object.
     * 
     * @noreturn
     */
    public static void addPerson(Person person)
    {
        saveObj(person, true);
    }

    /*
     * Just a helper function to add a specific flight and save it (Overloaded).
     *
     * @param person        The flight object.
     * 
     * @noreturn
     */
    public static void addFlight(Flight flight)
    {
        saveObj(flight, true);
    }

    /*
     * Dynamically adds a specific object to its relevant arraylist.
     * Angle operator was used to identify the class's type.
     * 
     * @param arrayList     The desired ArrayList to add the object to.
     * @param obj           The object.
     * 
     * @noreturn
     */
    @SuppressWarnings("unchecked")
    private static <T> void addItemToArrayList(ArrayList<T> arrayList, Object obj)
    {
        arrayList.add((T)obj);
    }

    /*
     * Removes a specific identifier object (That has an ID) from both the arraylist and file.
     *
     * @param obj       The identifier object.
     * 
     * @noreturn
     */
    private static void removeObj(Identifier obj)
    {
        Map<Constants.ClassType, Map<MyPrintWriter, ArrayList<?>>> classInfo = getClassHandlers(obj);

        // Get the main entry
        Map.Entry<Constants.ClassType, Map<MyPrintWriter, ArrayList<?>>> outerEntry = 
            classInfo.entrySet().iterator().next();

        Constants.ClassType classType = outerEntry.getKey();

        // Get the handlers entry
        Map.Entry<MyPrintWriter, ArrayList<?>> handlers =
            outerEntry.getValue().entrySet().iterator().next();

        MyPrintWriter printHandler = handlers.getKey();
        @SuppressWarnings("unchecked")
        ArrayList<Object> arrayList = (ArrayList<Object>)handlers.getValue();

        PrintWriter oldPw = printHandler.get();

        oldPw.close();

        try
        {
            File file = new File(Constants.getClassesMap().get(classType));
            FileWriter fileWriter = new FileWriter(file);
            PrintWriter newPw = new PrintWriter(fileWriter, false);

            arrayList.remove(obj);

            for (int i = 0; i < arrayList.size(); i++)
            {
                newPw.println(arrayList.get(i).toString());
            }

            newPw.flush();

            printHandler.set(newPw);
        }
        catch (IOException e)
        {
            System.err.println("Error while deleting "+(Object)obj.getClass()+": "+e.getMessage());
        }
    }

    /*
     * Removes a specific identifier (Person) object, this is the same as removeObj but with
     * more work related to Person class and its subclasses.
     * 
     * @param obj       The person object.
     * 
     * @noreturn
     */
    public static void removePerson(Identifier obj)
    {
        removeObj(obj);

        // If this is a passenger, then clear the seats of all flights assigned to this passenger.
        if (obj instanceof Passenger passenger)
        {
            for (int i = 0; i < getFlightsCount(); i++)
            {
                Flight flight = getFlight(i);
                if (flight.getId() == passenger.getFlightId())
                {
                    flight.removePassenger(passenger);
                    break;
                }
            }
        }

        // If this is a pilot, set the pilot's flight's pilot to null.
        if (obj instanceof Pilot)
        {
            ((Pilot)obj).setFlight(null);
        }

        // If this is a flight attendant, set the flight's flight attendant to null.
        if (obj instanceof FlightAttendant)
        {
            ((FlightAttendant)obj).setFlight(null);
        }
    }

    /*
     * Removes a specific flight object, this is the same as removeObj but with
     * more work related to flight class.
     * 
     * @param flight       The flight object.
     * 
     * @noreturn
     */
    public static void removeFlight(Flight flight)
    {
        removeObj(flight);

        // Flight has been deleted, remove all passengers!
        flight.removeAllPassengers();

        // Also remove the assignment from pilot and flight attendant
        flight.setPilot(null);
        flight.setFlightAttendant(null);
    }

    /*
     * Retrieves the size of Normal People ArrayList.
     *
     * @noparams
     * 
     * @return          The size of Normal People ArrayList.
     */
    public static int getNormalPeopleCount()
    {
        return m_arNormalPeople.size();
    }

    /*
     * Retrieves the size of Normal Employees ArrayList.
     *
     * @noparams
     * 
     * @return          The size of Normal Employees ArrayList.
     */
    public static int getEmployeesCount()
    {
        return m_arEmployees.size();
    }

    /*
     * Retrieves the size of Flights ArrayList.
     *
     * @noparams
     * 
     * @return          The size of Flights ArrayList.
     */
    public static int getFlightsCount()
    {
        return m_arFlights.size();
    }

    /*
     * Retrieves the size of Passengers ArrayList.
     *
     * @noparams
     * 
     * @return          The size of Passengers ArrayList.
     */
    public static int getPassengersCount()
    {
        return m_arPassengers.size();
    }

    /*
     * Retrieves the size of Flight Attendants ArrayList.
     *
     * @noparams
     * 
     * @return          The size of Flight Attendants ArrayList.
     */
    public static int getFlightAttendantsCount()
    {
        return m_arFlightAttendants.size();
    }

    /*
     * Retrieves the size of Pilots ArrayList.
     *
     * @noparams
     * 
     * @return          The size of Pilots ArrayList.
     */
    public static int getPilotsCount()
    {
        return m_arPilots.size();
    }

    /*
     * Retrieves the person object from a specified id within a class type.
     *
     * @param id        The person ID to search for.
     * @param classType The class type of which this person ID belongs to.
     * 
     * @return          The person object.
     */
    public static Person getPersonFromId(int id, Constants.ClassType classType)
    {
        ArrayList<?> arrayList = getArrayListByType(classType);
        for (int i = 0; i < arrayList.size(); i++)
        {
            Person person = (Person)arrayList.get(i);
            if (person.getPersonId() == id)
                return person;
        }

        return null;
    }

    /*
     * Retrieves a normal person from Normal People arraylist at given index.
     *
     * @param index         The arraylist index.
     * 
     * @return              The person object.
     */
    public static Person getNormalPerson(int index)
    {
        if (index < 0 || index >= getNormalPeopleCount())
            return null;

        return m_arNormalPeople.get(index);
    }

    /*
     * Retrieves a normal employee from Normal Employees arraylist at given index.
     *
     * @param index         The arraylist index.
     * 
     * @return              The employee object.
     */
    public static Employee getEmployee(int index) 
    {
        if (index < 0 || index >= getEmployeesCount())
            return null;

        return m_arEmployees.get(index);
    }

    /*
     * Retrieves a flight from flights arraylist at given index.
     *
     * @param index         The arraylist index.
     * 
     * @return              The flight object.
     */
    public static Flight getFlight(int index) 
    {
        if (index < 0 || index >= getFlightsCount())
            return null;

        return m_arFlights.get(index);
    }

    /*
     * Retrieves the flight object from a specified id.
     *
     * @param id        The flight ID to search for.
     * 
     * @return          The flight object.
     */
    public static Flight getFlightFromId(int id)
    {
        for (Flight flight : m_arFlights)
        {
            if (flight.getId() == id)
                return flight;
        }

        return null;
    }

    /*
     * Retrieves a passenger from Passengers arraylist at given index.
     *
     * @param index         The arraylist index.
     * 
     * @return              The passenger object.
     */
    public static Passenger getPassenger(int index) 
    {
        if (index < 0 || index >= getPassengersCount())
            return null;

        return m_arPassengers.get(index);
    }

    /*
     * Retrieves a flight attendant from Flight Attendants arraylist at given index.
     *
     * @param index         The arraylist index.
     * 
     * @return              The Flight Attendant object.
     */
    public static FlightAttendant getFlightAttendant(int index) 
    {
        if (index < 0 || index >= getFlightAttendantsCount())
            return null;

        return m_arFlightAttendants.get(index);
    }

    /*
     * Retrieves a pilot from Pilots arraylist at given index.
     *
     * @param index         The arraylist index.
     * 
     * @return              The Pilot object.
     */
    public static Pilot getPilot(int index)
    {
        if (index < 0 || index >= getPilotsCount())
            return null;

        return m_arPilots.get(index);
    }

    /*
     * Retrieves the string array of all flights with shortened identifier string.
     *
     * @param showUnAssigned        Whther or not to show Not Assigned within the string array.
     * 
     * @return                      The string array of all flights shortened.
     */
    public static String[] getAllFlightsShortened(boolean showUnAssigned)
    {
        int count = getFlightsCount();
        if (showUnAssigned)
            count += 1;

        String[] flightsStr = new String[count];

        for (int i = 0; i < count; i++)
        {
            Flight flight = getFlight(i);
            flightsStr[i] = getFlightStr(flight);
        }

        if (showUnAssigned)
            flightsStr[count - 1] = "Not Assigned";

        return flightsStr;
    }

    /*
     * Retrieves the specified flight's identifier string.
     *
     * @param flight        The flight object.
     * 
     * @return              The flight identifier string.
     */
    public static String getFlightStr(Flight flight)
    {
        if (flight == null)
            return "";

        return "#" + flight.getId() + " - " + flight.getDestination();
    }

    /*
     * Retrieves a flight from a given identifier string.
     *
     * @param str           The identifier string.
     * 
     * @return              The flight object.
     */
    public static Flight getFlightFromStr(String str)
    {
        if (str == null || !str.startsWith("#"))
            return null;

        try
        {
            String[] parts = str.split(" - ");
            
            String idStr = parts[0].substring(1).trim();
            
            int id = Integer.parseInt(idStr);

            for (int i = 0; i < getFlightsCount(); i++)
            {
                Flight flight = getFlight(i);
                if (flight.getId() == id)
                    return flight;
            }
        } 
        catch (Exception e)
        {
            System.err.println("Failed to parse flight string: " + str);
        }

        return null;
    }

    /*
     * Retrieves the arraylist handle of the specified class type.
     *
     * @param classType         The class type.
     * 
     * @return                  The arraylist handle of the specified type.
     */
    private static ArrayList<?> getArrayListByType(Constants.ClassType classType)
    {
        switch (classType)
        {
        case Constants.ClassType.CLASS_NORMAL_PERSON:
            return m_arNormalPeople;
        case Constants.ClassType.CLASS_EMPLOYEE:
            return m_arEmployees;
        case Constants.ClassType.CLASS_PILOT:
            return m_arPilots;
        case Constants.ClassType.CLASS_FLIGHTATTENDANT:
            return m_arFlightAttendants;
        case Constants.ClassType.CLASS_PASSENGER:
            return m_arPassengers;
        default: break;
        }

        return null;
    }

    /*
     * Retrieves the string array of all people classified to a specific class type with shortened identifier string.
     *
     * @param classType             The person type.
     * @param showUnAssigned        Whther or not to show Not Assigned within the string array.
     * 
     * @return                      The string array of all people shortened.
     */
    public static String[] getAllPeopleShortened(Constants.ClassType classType, boolean showUnAssigned)
    {
        ArrayList<?> arrayList = getArrayListByType(classType);
        if (arrayList == null)
            return new String[]{"Not Assigned"};

        int count = arrayList.size();
        if (showUnAssigned)
            count += 1;

        String[] peopleStr = new String[count];

        for (int i = 0; i < arrayList.size(); i++)
        {
            Person person = (Person)arrayList.get(i);
            peopleStr[i] = getPersonStr(person);
        }

        if (showUnAssigned)
            peopleStr[count - 1] = "Not Assigned";

        return peopleStr;
    }

    /*
     * Retrieves the specified person's identifier string.
     *
     * @param person        The person object.
     * 
     * @return              The person identifier string.
     */
    public static String getPersonStr(Person person)
    {
        if (person == null)
            return "";

        return "#" + person.getPersonId() + " - " + person.getName();
    }

    /*
     * Retrieves a person from a given identifier string.
     *
     * @param str           The identifier string.
     * @param classType     The person class type.
     * 
     * @return              The person object.
     */
    public static Person getPersonFromStr(String str, Constants.ClassType classType)
    {
        if (str == null || !str.startsWith("#"))
            return null;

        try
        {
            String[] parts = str.split(" - ");
            
            String idStr = parts[0].substring(1).trim();
            
            int id = Integer.parseInt(idStr);

            ArrayList<?> arrayList = getArrayListByType(classType);
            if (arrayList == null)
                return null;

            for (int i = 0; i < arrayList.size(); i++)
            {
                Person person = (Person)arrayList.get(i);
                if (person.getPersonId() == id)
                    return person;
            }
        } 
        catch (Exception e)
        {
            System.err.println("Failed to parse flight string: " + str);
        }

        return null;
    }

    /*
     * Loads all data files.
     *
     * @noparam
     * 
     * @return          True on success, false otherwise.
     */
    public static boolean loadFiles() throws Person.PersonDuplicateIdException, Flight.FlightDuplicateIdException
    {
        Constants.getClassesMap().forEach((type, path) ->
        {
            File file = new File(path);

            switch (type)
            {
            case Constants.ClassType.CLASS_NORMAL_PERSON:
                {
                    try
                    {
                        m_pwNormalPeople = new MyPrintWriter(new PrintWriter(new FileWriter(file, true)));
                    }
                    catch (FileNotFoundException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }
                    catch (IOException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }

                    break;
                }

            case Constants.ClassType.CLASS_EMPLOYEE:
                {
                    try
                    {
                        m_pwEmployees = new MyPrintWriter(new PrintWriter(new FileWriter(file, true)));
                    }
                    catch (FileNotFoundException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }
                    catch (IOException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }

                    break;
                }

            case Constants.ClassType.CLASS_PILOT:
                {
                    try
                    {
                        m_pwPilots = new MyPrintWriter(new PrintWriter(new FileWriter(file, true)));
                    }
                    catch (FileNotFoundException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }
                    catch (IOException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }

                    break;
                }

            case Constants.ClassType.CLASS_FLIGHTATTENDANT:
                {
                    try
                    {
                        m_pwFlightAttendants = new MyPrintWriter(new PrintWriter(new FileWriter(file, true)));
                    }
                    catch (FileNotFoundException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }
                    catch (IOException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }

                    break;
                }

            case Constants.ClassType.CLASS_PASSENGER:
                {
                    try
                    {
                        m_pwPassengers = new MyPrintWriter(new PrintWriter(new FileWriter(file, true)));
                    }
                    catch (FileNotFoundException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }
                    catch (IOException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }

                    break;
                }

            case Constants.ClassType.CLASS_FLIGHT:
                {
                    try
                    {
                        m_pwFlights = new MyPrintWriter(new PrintWriter(new FileWriter(file, true)));
                    }
                    catch (FileNotFoundException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }
                    catch (IOException e)
                    {
                        System.err.println("File '"+path+"' not found, changes won't be saved!");
                    }

                    break;
                }
            }

            if (file.exists())
            {
                loadThisFile(file, type);
            }
            else
            {
                try
                {
                    file.createNewFile();
                }
                catch (IOException e)
                {
                    System.err.println("Error while trying to create new file (" + path + "): " + e.getMessage());
                }
            }
        });

        /*
         * Validity check, check if all people and flights got unique IDs, otherwise stop!
         */
        ArrayList<Integer> reservedIds = new ArrayList<>();
        for (Person person : m_arNormalPeople)
        {
            int id = person.getPersonId();
            if (reservedIds.contains(id))
                throw new Person.PersonDuplicateIdException("ID " + id + " is duplicated within 2 people or more, please check the data files.");

            reservedIds.add(id);
        }

        for (Employee employee : m_arEmployees)
        {
            int id = employee.getPersonId();
            if (reservedIds.contains(id))
                throw new Person.PersonDuplicateIdException("ID " + id + " is duplicated within 2 people or more, please check the data files.");

            reservedIds.add(id);
        }

        /*
         * Initialize the relationships between classes
         *
         * For example, a Passenger has an assigned flight and a seat.
         * A pilot has an assigned flight (And vice versa)
         * A flight attendant has an assigned flight (And vice versa)
         */
        for (Passenger passenger : m_arPassengers)
        {
            int id = passenger.getPersonId();
            if (reservedIds.contains(id))
                throw new Person.PersonDuplicateIdException("ID " + id + " is duplicated within 2 people or more, please check the data files.");

            reservedIds.add(id);

            Flight flight = getFlightFromId(passenger.getFlightId());
            if (flight == null)
                continue;

            passenger.setFlight(flight);
            int seatId = passenger.getSeatId();
            if (seatId == -1)
                continue;

            try
            {
                flight.reserveSeat(passenger, seatId);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }

        for (Pilot pilot : m_arPilots)
        {
            int id = pilot.getPersonId();
            if (reservedIds.contains(id))
                throw new Person.PersonDuplicateIdException("ID " + id + " is duplicated within 2 people or more, please check the data files.");

            reservedIds.add(id);

            Flight flight = getFlightFromId(pilot.getFlightId());
            if (flight == null)
                continue;

            pilot.setFlight(flight);
        }

        for (FlightAttendant flightAttendant : m_arFlightAttendants)
        {
            int id = flightAttendant.getPersonId();
            if (reservedIds.contains(id))
                throw new Person.PersonDuplicateIdException("ID " + id + " is duplicated within 2 people or more, please check the data files.");

            reservedIds.add(id);

            Flight flight = getFlightFromId(flightAttendant.getFlightId());
            if (flight == null)
                continue;

            flightAttendant.setFlight(flight);
        }

        reservedIds.clear();

        for (Flight flight : m_arFlights)
        {
            int id = flight.getId();
            if (reservedIds.contains(id))
                throw new Flight.FlightDuplicateIdException("ID " + id + " is duplicated within 2 flights or more, please check the data file");

            reservedIds.add(id);
        }

        return true;
    }

    /*
     * Loads a specific file for a given class type.
     *
     * @param file          The file object.
     * @param type          The class type.
     * 
     * @noreturn
     */
    private static void loadThisFile(File file, Constants.ClassType type)
    {
        try (Scanner reader = new Scanner(file))
        {
            while (reader.hasNextLine())
            {
                String line = reader.nextLine();
                String[] attrs = line.split(Constants.FILE_INFO_SEPARATOR_REGEX);

                switch(type)
                {
                case Constants.ClassType.CLASS_NORMAL_PERSON:
                    {
                        // We dont have enough strings in the file (Someone must have touched it...)
                        if (attrs.length < Constants.CLASS_NORMAL_PERSON_ATTRS_COUNT)
                        {
                            System.err.printf("\nCorrupted File '%s', please delete it and try again.", file.getPath());
                            break;
                        }

                        /*
                         * 0 = Person ID
                         * 1 = Person Name
                         * 2 = Person Identity card ID
                         * 3 = Person Nationality
                         */
                        Person person = new Person(attrs[1], Integer.parseInt(attrs[2]), attrs[3]);
                        person.setPersonId(Integer.parseInt(attrs[0]));
                        addPerson(person, false);
                        break;
                    }
                case Constants.ClassType.CLASS_EMPLOYEE:
                    {
                        // We dont have enough strings in the file (Someone must have touched it...)
                        if (attrs.length < Constants.CLASS_EMPLOYEE_ATTRS_COUNT)
                        {
                            System.err.printf("\nCorrupted File '%s', please delete it and try again.", file.getPath());
                            break;
                        }

                        /*
                         * 0 = Person ID
                         * 1 = Person Name
                         * 2 = Person Identity card ID
                         * 3 = Person Nationality
                         * 4 = Employee Salary
                         * 5 = Employee Shifts
                         */
                        Employee emp = new Employee(
                            attrs[1], Integer.parseInt(attrs[2]), attrs[3],
                            Integer.parseInt(attrs[4]),
                            attrs[5]
                        );
                        emp.setPersonId(Integer.parseInt(attrs[0]));
                        addPerson(emp, false);
                        break;
                    }

                case Constants.ClassType.CLASS_PILOT:
                    {
                        // We dont have enough strings in the file (Someone must have touched it...)
                        if (attrs.length < Constants.CLASS_PILOT_ATTRS_COUNT)
                        {
                            System.err.printf("\nCorrupted File '%s', please delete it and try again.", file.getPath());
                            break;
                        }

                        /*
                         * 0 = Person ID
                         * 1 = Person Name
                         * 2 = Person Identity card ID
                         * 3 = Person Nationality
                         * 4 = Employee Salary
                         * 5 = Employee Shifts
                         * 6 = Pilot Fly Hours
                         * 7 = Pilot Certificates String Array
                         * 8 = Pilot Licenses String Array
                         * 9 = Flight ID
                         */
                        String[] certificates = attrs[7].split(",\\s*");
                        String[] licenses = attrs[8].split(",\\s*");
                        Pilot pilot = new Pilot(
                            attrs[1], Integer.parseInt(attrs[2]), attrs[3],
                            Integer.parseInt(attrs[4]),
                            attrs[5], Integer.parseInt(attrs[6]),
                            certificates, licenses
                        );
                        pilot.setPersonId(Integer.parseInt(attrs[0]));

                        int flightId = Integer.parseInt(attrs[9]);
                        pilot.setFlightId(flightId);

                        addPerson(pilot, false);
                        break;
                    }

                case Constants.ClassType.CLASS_FLIGHTATTENDANT:
                    {
                        // We dont have enough strings in the file (Someone must have touched it...)
                        if (attrs.length < Constants.CLASS_FLIGHTATTENDANT_ATTRS_COUNT)
                        {
                            System.err.printf("\nCorrupted File '%s', please delete it and try again.", file.getPath());
                            break;
                        }

                        /*
                         * 0 = Person ID
                         * 1 = Person Name
                         * 2 = Person Identity card ID
                         * 3 = Person Nationality
                         * 4 = Employee Salary
                         * 5 = Employee Shifts
                         * 6 = FlightAttendant Flights Count
                         * 7 = FlightAttendant Languages String Array
                         * 8 = Flight ID
                         */
                        String[] languages = attrs[7].split(",\\s*");
                        FlightAttendant flightAttendant = new FlightAttendant(
                            attrs[1], Integer.parseInt(attrs[2]), attrs[3],
                            Integer.parseInt(attrs[4]),
                            attrs[5], Integer.parseInt(attrs[6]),
                            languages
                        );

                        flightAttendant.setPersonId(Integer.parseInt(attrs[0]));
                        int flightId = Integer.parseInt(attrs[8]);
                        flightAttendant.setFlightId(flightId);

                        addPerson(flightAttendant, false);
                        break;
                    }

                case Constants.ClassType.CLASS_PASSENGER:
                    {
                        // We dont have enough strings in the file (Someone must have touched it...)
                        if (attrs.length < Constants.CLASS_PASSENGER_ATTRS_COUNT)
                        {
                            System.err.printf("\nCorrupted File '%s', please delete it and try again.", file.getPath());
                            break;
                        }

                        /*
                         * 0 = Person ID
                         * 1 = Person Name
                         * 2 = Person Identity card ID
                         * 3 = Person Nationality
                         * 4 = Passenger Passport ID
                         * 5 = Passenger Passport End Date
                         * 6 = Passenger Flight Destination
                         * 7 = Passenger Flight ID
                         * 8 = Passenger Seat ID
                         */
                        Passenger passenger = new Passenger(
                            attrs[1], Integer.parseInt(attrs[2]), attrs[3],
                            Integer.parseInt(attrs[4]), attrs[5], attrs[6]
                        );

                        passenger.setPersonId(Integer.parseInt(attrs[0]));

                        int flightId = Integer.parseInt(attrs[7]);
                        if (flightId == -1)
                        {
                            passenger.setDestination("Unknown");
                        }

                        passenger.setFlightId(flightId);

                        if (flightId != -1)
                        {
                            int seatIndex = Integer.parseInt(attrs[8]);
                            passenger.setSeatId(seatIndex);
                        }

                        addPerson(passenger, false);
                        break;
                    }

                case Constants.ClassType.CLASS_FLIGHT:
                    {
                        // We dont have enough strings in the file (Someone must have touched it...)
                        if (attrs.length < Constants.CLASS_FLIGHT_ATTRS_COUNT)
                        {
                            System.err.printf("\nCorrupted File '%s', please delete it and try again.", file.getPath());
                            break;
                        }

                        /*
                         * 0 = Flight ID
                         * 1 = Flight Destination
                         * 2 = Flight Max Seats Count
                         * 3 = Flight Current State
                         */
                        Flight flight = new Flight(attrs[1], Integer.parseInt(attrs[2]), Integer.parseInt(attrs[0]));
                        flight.setState(attrs[3]);

                        // Add the passengers to this flight.
                        for (int i = 0; i < Manager.getPassengersCount(); i++)
                        {
                            Passenger passenger = Manager.getPassenger(i);
                            if (passenger.getFlightId() == flight.getId())
                            {
                                try
                                {
                                    flight.reserveSeat(passenger, passenger.getSeatId());
                                }
                                catch (Exception e)
                                {
                                    System.err.println("Unexpected error occured... " + e.getMessage());
                                }

                                break;
                            }
                        }

                        addFlight(flight, false);
                        break;
                    }

                default: break;

                }

            }
        }
        catch (IOException e)
        {
            System.err.println("Error reading data: " + e.getMessage());
        }
    }

    /*
     * Saves all data before quitting the program.
     *
     * @noparam
     * 
     * @noreturn
     */
    public static void saveAll()
    {
        if (m_pwNormalPeople != null && m_pwNormalPeople.get() != null)
        {
            m_pwNormalPeople.get().close();
        }
        if (m_pwEmployees != null && m_pwEmployees.get() != null)
        {
            m_pwEmployees.get().close();
        }
        if (m_pwFlights != null && m_pwFlights.get() != null)
        {
            m_pwFlights.get().close();
        }
        if (m_pwPassengers != null && m_pwPassengers.get() != null)
        {
            m_pwPassengers.get().close();
        }
        if (m_pwFlightAttendants != null && m_pwFlightAttendants.get() != null)
        {
            m_pwFlightAttendants.get().close();
        }
        if (m_pwPilots != null && m_pwPilots.get() != null)
        {
            m_pwPilots.get().close();
        }

        rewriteFile(Constants.ClassType.CLASS_NORMAL_PERSON, m_arNormalPeople);
        rewriteFile(Constants.ClassType.CLASS_EMPLOYEE, m_arEmployees);
        rewriteFile(Constants.ClassType.CLASS_FLIGHT, m_arFlights);
        rewriteFile(Constants.ClassType.CLASS_PASSENGER, m_arPassengers);
        rewriteFile(Constants.ClassType.CLASS_FLIGHTATTENDANT, m_arFlightAttendants);
        rewriteFile(Constants.ClassType.CLASS_PILOT, m_arPilots);
    }

    /*
     * Rewrites a specific data file so they are up to date with the program and the user's management.
     *
     * @param classType         The class type.
     * @param arrayList         The class's arraylist.
     * 
     * @noreturn
     */
    private static void rewriteFile(Constants.ClassType classType, ArrayList<?> arrayList)
    {
        try
        {
            File file = new File(Constants.getClassesMap().get(classType));
            FileWriter fileWriter = new FileWriter(file, false);
            PrintWriter newPw = new PrintWriter(fileWriter, false);

            for (int i = 0; i < arrayList.size(); i++)
            {
                newPw.println(arrayList.get(i).toString());
            }

            newPw.flush();
            newPw.close();
        }
        catch (IOException e)
        {
            System.err.println("Error while rewriting data for " + classType + ": " + e.getMessage());
        }
    }

    /*
     * Retrieves the array of all current reports that are saved.
     *
     * @noparams
     * 
     * @return              The array of reports info that currently exist.
     */
    private static ReportGenerator.ReportInfo[] getCurrentReportsEx()
    {
        File folder = new File(Constants.REPORTS_FOLDER);
        if (!folder.exists())
            return null;

        File[] files = folder.listFiles();
        ArrayList<ReportGenerator.ReportInfo> res = new ArrayList<>();
        for (File thisFile : files)
        {
            if (!thisFile.isFile())
                continue;

            String fileName = thisFile.getName();
            fileName = fileName.replace(".txt", "");
            String[] info = fileName.split("_");

            if (info.length < 3)
                continue;

            String date = info[0];
            int passengersCount = Integer.parseInt(info[1]);
            int flightsCount = Integer.parseInt(info[2]);
            ReportGenerator.ReportInfo reportInfo = new ReportGenerator.ReportInfo(date, passengersCount, flightsCount);
            res.add(reportInfo);
        }

        if (res.isEmpty())
            return null;

        return res.toArray(new ReportGenerator.ReportInfo[0]);
    }

    /*
     * Retrieves the array of all current reports that are saved.
     *
     * @noparams
     * 
     * @return              the array of reports info that currently exist.
     */
    public static ReportGenerator.ReportInfo[] getCurrentReports()
    {
        return getCurrentReportsEx();
    }

    /*
     * Checks whether if a report for this specified date already exists or not.
     *
     * @param date          The date string. (YY-MM-DD format)
     * 
     * @return              True if file exists, false otherwise.
     */
    private static boolean doesReportExist(String date)
    {
        ReportGenerator.ReportInfo[] currentReports = getCurrentReportsEx();
        if (currentReports != null)
        {
            for (ReportGenerator.ReportInfo report : currentReports)
            {
                String thisDate = report.getDate();
                if (date.equals(thisDate))
                    return true;
            }
        }

        return false;
    }

    /*
     * Generate Today's Report, Throws ReportAlreadyExistsException on failure.
     *
     * @noparam
     * 
     * @return              True on success, false otherwise.
     */
    public static boolean generateTodayReport() throws ReportGenerator.ReportAlreadyExistsException
    {
        String today = LocalDate.now().toString();

        // Check if we already have a log for today.
        if (doesReportExist(today))
            throw new ReportGenerator.ReportAlreadyExistsException("There is already a report made today, please wait for tomorrow to generate a new report!");

        ReportGenerator generator = new ReportGenerator(m_arFlights);
        return generator.exportReportToFile(today);
    }

    /*
     * Retrieves the specified report file name (Formatted as DATE_PASSENGERSCOUNT_FLIGHTSCOUNT)
     *
     * @param info      The report info object.
     * 
     * @return          The formatted string.
     */
    public static String getReportFileName(ReportInfo info)
    {
        return String.format("%s_%d_%d.txt",
            Constants.REPORTS_FOLDER + "/" + info.getDate(), info.getPassengersCount(), info.getFlightsCount());
    }

    /*
     * Deletes a specific report.
     *
     * @param info          The report info object.
     * 
     * @return              True on success, false otherwise.
     */
    public static boolean deleteReport(ReportInfo info)
    {
        String fileName = getReportFileName(info);

        File file = new File(fileName);
        if (!file.exists())
            return false;

        return file.delete();
    }

    /*
     * Retrieves of the text inside the report's file.
     *
     * @param info          The report info object.
     * 
     * @return              The file's content string.
     */
    public static String getReportText(ReportInfo info)
    {
        File file = new File(getReportFileName(info));
        
        try 
        {
            String content = Files.readString(file.toPath());
            return content;
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }

        return "";
    }
};
