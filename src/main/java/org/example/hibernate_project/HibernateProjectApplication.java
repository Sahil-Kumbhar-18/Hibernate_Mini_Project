package org.example.hibernate_project;

import jakarta.persistence.TypedQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;
import java.util.Scanner;

public class HibernateProjectApplication {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // 1. Create SessionFactory once
        Configuration cfg = new Configuration();
        cfg.addAnnotatedClass(Student.class);
        cfg.configure("hibernate.cfg.xml");
        SessionFactory sf = cfg.buildSessionFactory();

        while (true) {
            System.out.println("\nEnter your choice:");
            System.out.println("1. Insert Data");
            System.out.println("2. Update Data");
            System.out.println("3. Delete Data");
            System.out.println("4. Show Data");
            System.out.println("5. Exit");
            int choice = sc.nextInt();

            Session session = sf.openSession();
            Transaction tx = session.beginTransaction();

            try {
                if (choice == 1) {
                    // Insert
                    Student stud = new Student();
                    System.out.println("Enter Student ID:");
                    int id = sc.nextInt();
                    System.out.println("Enter Student Name:");
                    String name = sc.next();
                    System.out.println("Enter Student Age:");
                    int age = sc.nextInt();

                    stud.setId(id);
                    stud.setName(name);
                    stud.setAge(age);

                    session.persist(stud);
                    tx.commit();
                    System.out.println("Student inserted successfully.");

                } else if (choice == 2) {
                    // Update
                    System.out.println("Enter Student ID to be Updated:");
                    int id = sc.nextInt();
                    Student stud = session.find(Student.class, id);

                    if (stud != null) {
                        System.out.println("Enter new Name:");
                        String name = sc.next();
                        System.out.println("Enter new Age:");
                        int age = sc.nextInt();

                        stud.setName(name);
                        stud.setAge(age);

                        session.merge(stud);
                        tx.commit();
                        System.out.println("Student record updated successfully.");
                    } else {
                        System.out.println("Student not found with ID: " + id);
                        tx.rollback();
                    }

                } else if (choice == 3) {
                    // Delete
                    System.out.println("Enter Student ID to be Deleted:");
                    int id = sc.nextInt();
                    Student stud = session.find(Student.class, id);

                    if (stud != null) {
                        session.remove(stud);
                        tx.commit();
                        System.out.println("Student record deleted successfully for ID: " + id);
                    } else {
                        System.out.println("Student not found with ID: " + id);
                        tx.rollback();
                    }

                } else if (choice == 4) {
                    // Show all
                    List<Student> students = session.createQuery("from Student", Student.class).list();
                    System.out.println("\nAll Students:");
                    for (Student s : students) {
                        System.out.println(s.getId() + " " + s.getName() + " " + s.getAge());
                    }
                    tx.commit();

                } else if (choice == 5) {
                    break;
                } else {
                    System.out.println("Invalid Choice!");
                    tx.rollback();
                }

            } catch (Exception e) {
                if (tx != null) tx.rollback();
                e.printStackTrace();
            } finally {
                session.close();
            }
        }

        sf.close();
        sc.close();
    }
}
