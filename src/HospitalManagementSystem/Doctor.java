package HospitalManagementSystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Doctor {
    private Connection connection;

    public Doctor(Connection connection){
        this.connection = connection;
    }

    public void addDoctor(Scanner scanner) {

        scanner.nextLine();

        System.out.print("Enter Doctor Name: ");
        String name = scanner.nextLine();

        System.out.print("Enter Department: ");
        String department = scanner.nextLine();

        String query = "INSERT INTO doctors(Name, Department) VALUES(?, ?)";

        try {

            PreparedStatement preparedStatement = connection.prepareStatement(query);

            preparedStatement.setString(1, name);
            preparedStatement.setString(2, department);

            int rowsAffected = preparedStatement.executeUpdate();

            if(rowsAffected > 0) {
                System.out.println("Doctor Added Successfully");
            } else {
                System.out.println("Failed To Add Doctor");
            }

        } catch(SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewDoctors(){
        String query = "SELECT * FROM doctors";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Doctors: ");
            System.out.println();
            System.out.println("|Doctor ID      |Name               |Department             |");
            System.out.println();
            while(resultSet.next()){
                int id = resultSet.getInt("Id");
                String name = resultSet.getString("name");
                String department = resultSet.getString("department");
                System.out.printf("|%-15s|%-19s|%-23s|\n", id, name, department);
                System.out.println();
            }

        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    public boolean getDoctorById(int id){
        String query = "SELECT * FROM Doctors WHERE id = ?";
        try{
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1,id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return true;
            }else {
                return false;
            }
        } catch(SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}
