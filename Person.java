package java_project;

import java_project.Employee.Employee;
import java_project.Passenger.Passenger;
import java_project.Utils.Constants;

public class Person implements Identifier
{
    private String name;
    private int id;
    private int personId;
    private static int peopleCount;
    private static int lastPersonId = -1;

    private String nationality;
    private int startIndex; // This is just for files, the start char index for this person info
    private int endIndex; // Same as above, but for the end char index, I just love having to deal with chars

    public static class PersonDuplicateIdException extends Exception
    {
        public PersonDuplicateIdException(String message)
        {
            super(message);
        }
    };

    public Person(String name, int id, String nationality)
    {
        this.name = name;
        this.id = id;
        this.nationality = nationality;

        ++peopleCount;

        this.personId = lastPersonId == -1 ? peopleCount : lastPersonId + 1;
        lastPersonId = this.personId;
    }

    public Person(String name, int id)
    {
        this(name, id, "Unknown");
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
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

    public int getPersonId()
    {
        return personId;
    }

    public void setPersonId(int id)
    {
        personId = id;
    }

    public String getNationality()
    {
        return nationality;
    }

    public void setNationality(String nationality)
    {
        this.nationality = nationality;
    }

    public int getStartIndex()
    {
        return startIndex;
    }

    public void setStartIndex(int index)
    {
        if (index < 0)
            return;

        startIndex = index;
    }

    public int getEndIndex()
    {
        return endIndex;
    }

    public void setEndIndex(int index)
    {
        if (index < 0)
            return;

        endIndex = index;
    }

    public boolean isEmployed()
    {
        return this instanceof Employee;
    }

    public boolean isPassenger()
    {
        return this instanceof Passenger;
    }

    public void displayInfo(boolean endInfo)
    {
        System.out.println(Constants.INFO_SEPARATOR + "PERSON INFO" + Constants.INFO_SEPARATOR);
        System.out.println("Name: " + name);
        System.out.println("Person ID: " + personId);
        System.out.println("Identity card ID: " + id);

        if (!nationality.isEmpty())
            System.out.println("Nationality: " + nationality);

        if (endInfo)
            System.out.println(Constants.INFO_SEPARATOR);
    }

    public void displayInfo()
    {
        displayInfo(true);
    }

    @Override
    public String toString()
    {
        return String.format("%d%s%s%s%d%s%s",
            getPersonId(), Constants.FILE_INFO_SEPARATOR,
            getName(), Constants.FILE_INFO_SEPARATOR,
            getId(), Constants.FILE_INFO_SEPARATOR,
            getNationality()
        );
    }
};
