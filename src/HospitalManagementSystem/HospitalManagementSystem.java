package HospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class HospitalManagementSystem {
    private static final String url = "jdbc:mysql://localhost:3306/hospital";
    private static final String username = "root";
    private static final String password = "@Sarath23";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        Scanner scanner = new Scanner(System.in);
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            Patient patient = new Patient(connection, scanner);
            Doctor doctor = new Doctor(connection);
            while (true) {
                System.out.println("HOSPITAL MANAGEMENT SYSTEM");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3: Delete Patient");
                System.out.println("4: Add Doctor");
                System.out.println("5. View Doctors");
                System.out.println("6.Book Appointment");
                System.out.println("7: View Appointments");
                System.out.println("8: Cancel Appointment");
                System.out.println("9: Reschedule Appointment");
                System.out.println("10. Exit");
                System.out.print("Enter Your Choice: ");
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        patient.addPatient();
                        System.out.println();
                        break;
                    case 2:
                        patient.viewPatients();
                        System.out.println();
                        break;
                    case 3:
                        patient.deletePatient();
                        System.out.println();
                        break;
                    case 4:
                        doctor.addDoctor(scanner);
                        System.out.println();
                        break;
                    case 5:
                        doctor.viewDoctors();
                        System.out.println();
                        break;
                    case 6:
                        bookAppointments(patient, doctor, connection, scanner);
                        System.out.println();
                        break;
                    case 7:
                        viewAppointments(connection, scanner);
                        System.out.println();
                        break;
                    case 8:
                        cancelAppointment(connection, scanner);
                        System.out.println();
                        break;
                    case 9:
                        rescheduleAppointment(connection, scanner);
                        System.out.println();
                        break;
                    case 10:
                        return;
                    default:
                        System.out.println("Enter Valid Choice");
                        break;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void bookAppointments(Patient patient, Doctor doctor, Connection connection, Scanner scanner) {
        System.out.println("Enter Patient Id: ");
        int patientId = scanner.nextInt();
        System.out.println("Enter Doctor Id: ");
        int doctorId = scanner.nextInt();
        System.out.println("Enter Appointment date(YYYY-MM-DD) : ");
        String appointmentDate = scanner.next();
        if (patient.getPatientById(patientId) && doctor.getDoctorById(doctorId)) {
            if (checkDoctorAvailability(doctorId, appointmentDate, connection)) {
                String appointmentQuery = "INSERT INTO appointments(patient_Id, doctor_Id, appointment_date) VALUES(?, ?, ?)";
                try {
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1, patientId);
                    preparedStatement.setInt(2, doctorId);
                    preparedStatement.setString(3, appointmentDate);
                    int rowaAffected = preparedStatement.executeUpdate();
                    if (rowaAffected > 0) {
                        System.out.println("Appointment Booked Successfully");
                    } else {
                        System.out.println("Appointment Booking is Unsuccessfull");
                    }

                } catch (SQLException e) {
                    e.printStackTrace();
                }
            } else {
                System.out.println("Doctor is not available in this date.");
            }
        } else {
            System.out.println("Either the doctor or patient doesn't exist.");
        }
    }

    public static boolean checkDoctorAvailability(int doctorId, String appointmentDate, Connection connection) {
        String Query = "SELECT COUNT(*) FROM appointments WHERE doctor_Id = ? AND appointment_date = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(Query);
            preparedStatement.setInt(1, doctorId);
            preparedStatement.setString(2, appointmentDate);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                if (count == 0) {
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void viewAppointments(Connection connection, Scanner scanner) {

        System.out.print("Enter Doctor Id: ");
        int doctorId = scanner.nextInt();

        System.out.print("Enter Appointment Date (YYYY-MM-DD): ");
        String appointmentDate = scanner.next();

        String query = "SELECT appointments.Id, " +
                "patients.Name AS patient_name, " +
                "doctors.Name AS doctor_name, " +
                "appointments.Appointment_date " +
                "FROM appointments " +
                "JOIN patients ON appointments.patient_Id = patients.Id " +
                "JOIN doctors ON appointments.Doctor_Id = doctors.Id " +
                "WHERE appointments.Doctor_Id = ? " +
                "AND appointments.Appointment_date = ?";

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);

            preparedStatement.setInt(1, doctorId);
            preparedStatement.setString(2, appointmentDate);

            ResultSet resultSet = preparedStatement.executeQuery();

            System.out.println("\nAppointments:");
            System.out.println();
            System.out.printf("|%-10s|%-20s|%-20s|\n", "Appointment ID", "Patient Name", "Date");
            System.out.println();

            boolean found = false;

            while (resultSet.next()) {
                found = true;

                int appointmentId = resultSet.getInt("id");
                String patientName = resultSet.getString("patient_name");
                String date = resultSet.getString("appointment_date");

                System.out.printf("|%-14s|%-20s|%-20s|\n",
                        appointmentId, patientName, date);
            }

            if (!found) {
                System.out.println("No appointments found.");
            }

            System.out.println();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void cancelAppointment(Connection connection, Scanner scanner) {

        System.out.print("Enter Appointment Id: ");
        int appointmentId = scanner.nextInt();

        String query = "DELETE FROM appointments WHERE Id = ?";

        try {

            PreparedStatement preparedStatement = connection.prepareStatement(query);

            preparedStatement.setInt(1, appointmentId);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Appointment Cancelled Successfully");
            } else {
                System.out.println("Appointment Not Found");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public static void rescheduleAppointment(Connection connection, Scanner scanner) {
        System.out.print("Enter Appointment Id: ");
        int appointmentId = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter New Appointment Date (YYYY-MM-DD): ");
        String newDate = scanner.nextLine();

        String query = "UPDATE appointments SET Appointment_date = ? WHERE Id = ?";

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, newDate);
            preparedStatement.setInt(2, appointmentId);
            int rowsAffected = preparedStatement.executeUpdate();
            if(rowsAffected > 0) {
                System.out.println("Appointment Rescheduled Successfully");
            } else {
                System.out.println("Appointment Not Found");
            }
        } catch(SQLException e) {
            e.printStackTrace();
        }
    }
}