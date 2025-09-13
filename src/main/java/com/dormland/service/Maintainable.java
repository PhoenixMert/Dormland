package com.dormland.service;

import java.util.List;

import com.dormland.model.MaintenanceReport;
import com.dormland.model.Student;

/**
 * Interface for maintenance-related operations
 */
public interface Maintainable {

    /**
     * Submit a new maintenance request
     *
     * @param student The student submitting the request
     * @param description Description of the maintenance issue
     * @param imagePath Optional path to an image attachment
     * @return The created maintenance report
     */
    MaintenanceReport submitRequest(Student student, String description, String imagePath);

    /**
     * Get all maintenance reports for a student
     *
     * @param student The student
     * @return List of maintenance reports
     */
    List<MaintenanceReport> getStudentReports(Student student);

    /**
     * Update the status of a maintenance request
     *
     * @param reportId ID of the report to update
     * @param newStatus New status for the report
     * @return true if update was successful, false otherwise
     */
    boolean updateRequestStatus(String reportId, String newStatus);

    /**
     * Cancel a maintenance request
     *
     * @param reportId ID of the report to cancel
     * @return true if cancellation was successful, false otherwise
     */
    boolean cancelRequest(String reportId);

    /**
     * Get all maintenance reports in the system
     *
     * @return List of all maintenance reports
     */
    List<MaintenanceReport> getAllReports();
}
