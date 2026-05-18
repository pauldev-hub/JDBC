package com.ems.model;

import java.sql.Date;

/**
 * POJO representing a row in the employees table.
 */
public class Employee {
    private int id;
    private String name;
    private String email;
    private String department;
    private String designation;
    private double salary;
    private String phone;
    private Date joinDate;

    /** Creates an empty Employee instance. */
    public Employee() {
    }

    /**
     * Creates an Employee without an id (useful for inserts).
     * @param name employee name
     * @param email employee email
     * @param department employee department
     * @param designation employee designation
     * @param salary employee salary
     * @param phone employee phone
     * @param joinDate employee join date
     */
    public Employee(String name, String email, String department, String designation,
                    double salary, String phone, Date joinDate) {
        this.name = name;
        this.email = email;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
        this.phone = phone;
        this.joinDate = joinDate;
    }

    /**
     * Creates an Employee with an id (useful for reads).
     * @param id employee id
     * @param name employee name
     * @param email employee email
     * @param department employee department
     * @param designation employee designation
     * @param salary employee salary
     * @param phone employee phone
     * @param joinDate employee join date
     */
    public Employee(int id, String name, String email, String department, String designation,
                    double salary, String phone, Date joinDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
        this.phone = phone;
        this.joinDate = joinDate;
    }

    /** @return employee id */
    public int getId() {
        return id;
    }

    /** @param id employee id */
    public void setId(int id) {
        this.id = id;
    }

    /** @return employee name */
    public String getName() {
        return name;
    }

    /** @param name employee name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return employee email */
    public String getEmail() {
        return email;
    }

    /** @param email employee email */
    public void setEmail(String email) {
        this.email = email;
    }

    /** @return employee department */
    public String getDepartment() {
        return department;
    }

    /** @param department employee department */
    public void setDepartment(String department) {
        this.department = department;
    }

    /** @return employee designation */
    public String getDesignation() {
        return designation;
    }

    /** @param designation employee designation */
    public void setDesignation(String designation) {
        this.designation = designation;
    }

    /** @return employee salary */
    public double getSalary() {
        return salary;
    }

    /** @param salary employee salary */
    public void setSalary(double salary) {
        this.salary = salary;
    }

    /** @return employee phone */
    public String getPhone() {
        return phone;
    }

    /** @param phone employee phone */
    public void setPhone(String phone) {
        this.phone = phone;
    }

    /** @return employee join date */
    public Date getJoinDate() {
        return joinDate;
    }

    /** @param joinDate employee join date */
    public void setJoinDate(Date joinDate) {
        this.joinDate = joinDate;
    }
}
