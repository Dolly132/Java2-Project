package java_project;

// This is the interface that has the important methods for all objects

public interface Identifier
{
    int getId();
    void setId(int id);

    @Override
    String toString();
};
