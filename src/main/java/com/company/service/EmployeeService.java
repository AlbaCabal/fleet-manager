package com.company.service;

import com.company.database.EmployeeDAO;
import com.company.database.JobCategoryDAO;
import com.company.database.JobPositionDAO;
import com.company.model.Employee;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;

public class EmployeeService {
    private final EmployeeDAO employeeDAO;
    private final JobPositionDAO jobPositionDAO;
    private final JobCategoryDAO jobCategoryDAO;

    public EmployeeService() {
        this(new EmployeeDAO(), new JobPositionDAO(), new JobCategoryDAO());
    }

    public EmployeeService(EmployeeDAO employeeDAO, JobPositionDAO jobPositionDAO, JobCategoryDAO jobCategoryDAO) {
        this.employeeDAO = employeeDAO;
        this.jobPositionDAO = jobPositionDAO;
        this.jobCategoryDAO = jobCategoryDAO;
    }

    /**
     * Create employee. Validates the data and delegates the insertion to the DAO.
     * @param employee object Employee
     * @return null if everything went well, otherwise an error message
     */
    public String createEmployee(Employee employee) {
        String validation = validateEmployeeData(employee);
        if (validation != null) return validation;

        if (existsNationalId(employee.getNationalId())) {
            return "An employee with the National ID " + employee.getNationalId() + " already exists.";
        }

        boolean ok = employeeDAO.insert(employee);
        return ok ? null : "Error saving the employee to the database (is the corporate email already in use?).";
    }

    /**
     * Update employee. Validates the data and delegates the update to the DAO.
     * @param employee object Employee
     * @return null if everything went well, otherwise an error message
     */
    public String updateEmployee(Employee employee) {
        String validation = validateEmployeeData(employee);
        if (validation != null) return validation;

        if (!existsNationalId(employee.getNationalId())) {
            return "There isn't an employee with the National ID " + employee.getNationalId() + ".";
        }

        boolean ok = employeeDAO.update(employee);
        return ok ? null : "Error updating the employee (is the corporate email already in use?).";
    }

    /**
     * Delete employee.
     * @param nationalId of the employee
     * @return null if everything went well, otherwise an error message
     */
    public String deleteEmployee(String nationalId) {
        if (nationalId == null || nationalId.isBlank()) {
            return "The National ID can't be blank.";
        }

        if (!existsNationalId(nationalId)) {
            return "There isn't an employee with the National ID " + nationalId + ".";
        }

        boolean ok = employeeDAO.deleteByNationalId(nationalId.trim().toUpperCase());
        return ok ? null
                : "The employee could not be deleted. They probably have a user account or reservations linked to them.";
    }

    /**
     * Retrieving all employees.
     * @return a list with Employee objects
     */
    public ArrayList<Employee> getAll() {
        return employeeDAO.getAll();
    }

    /**
     * Search employee by National ID.
     * @param nationalId of the employee
     * @return the employee, or null if the ID is blank or does not exist
     */
    public Employee getByNationalId(String nationalId) {
        if (nationalId == null || nationalId.isBlank()) return null;
        return employeeDAO.searchByName(nationalId.trim().toUpperCase());
    }

    /**
     * Get employees with a specific job category.
     * @return a list of Employee objects
     */
    public ArrayList<Employee> getByJobCategory(long jobCategoryId) {
        if (jobCategoryId <= 0) return new ArrayList<>();
        return employeeDAO.searchByJobCategory(jobCategoryId);
    }

    /**
     * Get employees with a specific job position.
     * @return a list of Employee objects
     */
    public ArrayList<Employee> getByJobPosition(long jobPositionId) {
        if (jobPositionId <= 0) return new ArrayList<>();
        return employeeDAO.searchByJobPosition(jobPositionId);
    }

    // AUXILIARY METHODS

    /**
     * Checks that the required fields for an employee are correct.
     * @return null if everything is valid, or an error message if not.
     */
    private String validateEmployeeData(Employee e) {
        if (e == null) return "The employee can't be null.";

        if (!isNationalIdValid(e.getNationalId())) {
            return "The National ID must be 8 digits followed by a letter (e.g. 12345678A).";
        }
        if (!isJobCategoryValid(e.getCurrentCategoryId())) {
            return "The job category does not exist.";
        }
        if (!isJobPositionValid(e.getCurrentPositionId())) {
            return "The job position does not exist.";
        }
        if (e.getName() == null || e.getName().isBlank()) {
            return "The employee's name cannot be left blank.";
        }
        if (e.getCorporateEmail() == null || e.getCorporateEmail().isBlank()) {
            return "The corporate email address cannot be left blank.";
        }
        if (!isEmailValid(e.getCorporateEmail())) {
            return "The corporate email address is not valid.";
        }
        if (e.getPersonalEmail() != null && !e.getPersonalEmail().isBlank() && !isEmailValid(e.getPersonalEmail())) {
            return "The personal email address is not valid.";
        }
        if (isInTheFuture(e.getBirthDate())) {
            return "The date of birth cannot be in the future.";
        }
        if (e.getStartDate() != null && e.getEndDate() != null && e.getEndDate().isBefore(e.getStartDate())) {
            return "The end date cannot be earlier than the start date.";
        }
        return null;
    }

    public boolean isJobPositionValid(long jobPositionId) {
        if (jobPositionId <= 0) {
            return false;
        }
        return jobPositionDAO.searchById(jobPositionId) != null;
    }

    public boolean isJobCategoryValid(long jobCategoryId) {
        if (jobCategoryId <= 0) {
            return false;
        }
        return jobCategoryDAO.searchById(jobCategoryId) != null;
    }

    public boolean isNationalIdValid(String nationalId) {
        return nationalId != null && nationalId.matches("\\d{8}[A-Za-z]");
    }

    public boolean isEmailValid(String email) {
        return email != null && email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }

    private boolean isInTheFuture(Date date) {
        return date != null && date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                .isAfter(LocalDate.now());
    }

    private boolean existsNationalId(String nationalId) {
        if (nationalId == null || nationalId.isBlank()) {
            return false;
        }
        return employeeDAO.searchByName(nationalId.trim().toUpperCase()) != null;
    }

    public boolean existsId(Long id) {
        if (id == null) {
            return false;
        }
        return employeeDAO.searchById(id) != null;
    }
}
