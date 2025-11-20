package Hospitalmanagementsystem;

import javax.print.Doc;
import java.sql.*;
import java.util.Scanner;

public class Hospitalmanagementsystem {
    private static final String url = "jdbc:mysql://localhost:3306/Hospital";
    private static final String username = "root";
    private static final String password = "123456";


    public static void main(String[] args) {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch(ClassNotFoundException e){
            e.printStackTrace();
        }
        Scanner scanner= new Scanner(System.in);
        try{
            Connection connection = DriverManager.getConnection(url,username,password);
            Patient patient = new Patient(connection,scanner);
            Doctors doctors = new Doctors(connection);

            while(true){
                System.out.println("Hospital Management System");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. View Doctor");
                System.out.println("4. Book Appointment");
                System.out.println("5. Exit");


                System.out.print("Enter your choice: ");
                int choice = scanner.nextInt();
                switch (choice){
                    case 1:
                        //ADD Patients
                        patient.addPatient();
                        System.out.println();
                        break;
                    case 2:
                        // View Patients
                        patient.viewPatient();
                        System.out.println();
                        break;
                    case 3:
                        // View Doctors
                        doctors.viewDoctors();
                        System.out.println();
                        break;
                    case 4:
                        // Book Appointment
                        bookAppointment(patient,doctors,connection,scanner);
                        System.out.println();
                        break;
                    case 5:
                        //Exit
                        return;
                    default:
                        System.out.println("Invalid choice");
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public static void bookAppointment(Patient patient, Doctors doctors, Connection connection, Scanner scanner){
        System.out.println("Enter Patient ID");
        int patientID = scanner.nextInt();
        System.out.println("Enter Doctor ID");
        int doctorID = scanner.nextInt();
        System.out.println("Enter appointment date (YYYY-MM-DD): ");
        String appointmentDate = scanner.next();
        String appointmentTime = scanner.next();

        if(patient.getPatientById(patientID) && doctors.getDoctotsById(doctorID)){
            if(checkDoctorAvailability(doctorID,appointmentDate,connection)){
                String appointmentQuery = "Insert INTO appointments(patient_id,doctor_id,appointment_date) VALUES (?,?,?)";

                try{
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                    preparedStatement.setInt(1,patientID);
                    preparedStatement.setInt(2,doctorID);
                    preparedStatement.setString(3,appointmentDate);
                    int rowsAffected = preparedStatement.executeUpdate();
                    if(rowsAffected>0){
                        System.out.println("Appointment booked successfully");
                    }else{
                        System.out.println("Failed to book Appointment");
                    }

                }catch(SQLException e){
                    e.printStackTrace();
                }
            }else{
                System.out.println("Doctor is not available on this Date");
            }
        }else{
            System.out.println("Either Doctor ID or Patient ID is invalid");
        }
    }
    public static boolean checkDoctorAvailability(int doctorID,String appointmentDate,Connection connection) {
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appointment_date = ?";

        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, doctorID);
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
}
