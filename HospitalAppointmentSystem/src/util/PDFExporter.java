package util;

import model.Prescription;
import model.Appointment;

import java.io.*;
import java.time.LocalDate;

/**
 * PDF-like text export for prescriptions.
 *
 * NOTE: For actual PDF generation, add iTextPDF to /lib:
 *   itext-core-8.x.x.jar (or itextpdf-5.5.x.jar for legacy)
 *
 * This class demonstrates File Handling (Java I/O) and acts as a
 * plug-in point for iTextPDF integration.
 */
public class PDFExporter {

    /**
     * Export prescription to a plain-text report file.
     * Replace body with iTextPDF calls after adding the JAR.
     */
    public static void exportPrescription(Prescription rx, String outputPath) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("===========================================================\n");
        sb.append("          MEDISLOT HOSPITAL MANAGEMENT SYSTEM              \n");
        sb.append("                   PRESCRIPTION REPORT                     \n");
        sb.append("===========================================================\n\n");

        sb.append("Prescription ID : ").append(rx.getPrescriptionId()).append("\n");
        sb.append("Patient Name    : ").append(rx.getPatientName()).append("\n");
        sb.append("Doctor Name     : ").append(rx.getDoctorName()).append("\n");
        sb.append("Visit Date      : ").append(rx.getAppointmentDateStr()).append("\n");
        sb.append("Generated On    : ").append(LocalDate.now()).append("\n");
        sb.append("\n-----------------------------------------------------------\n");
        sb.append("MEDICINES / DOSAGE:\n");
        sb.append(rx.getMedicines()).append("\n");
        sb.append("\n-----------------------------------------------------------\n");
        sb.append("DOCTOR NOTES:\n");
        sb.append(rx.getNotes() != null ? rx.getNotes() : "None").append("\n");
        sb.append("\n-----------------------------------------------------------\n");
        sb.append("NEXT VISIT DATE: ");
        sb.append(rx.getNextVisitDate() != null ? rx.getNextVisitDate().toString() : "Not scheduled").append("\n");
        sb.append("\n===========================================================\n");
        sb.append("This is a computer-generated prescription from MediSlot.\n");
        sb.append("===========================================================\n");

        // File Handling — write to disk
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write(sb.toString());
        }
    }

    /**
     * Export appointment summary to a text report.
     */
    public static void exportAppointmentSummary(Appointment appt, String outputPath) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("===========================================================\n");
        sb.append("          MEDISLOT — APPOINTMENT CONFIRMATION              \n");
        sb.append("===========================================================\n\n");
        sb.append("Appointment ID   : ").append(appt.getAppointmentId()).append("\n");
        sb.append("Patient          : ").append(appt.getPatientName()).append("\n");
        sb.append("Doctor           : ").append(appt.getDoctorName()).append("\n");
        sb.append("Specialization   : ").append(appt.getSpecialization()).append("\n");
        sb.append("Date             : ").append(appt.getAppointmentDate()).append("\n");
        sb.append("Time             : ").append(appt.getAppointmentTime()).append("\n");
        sb.append("Status           : ").append(appt.getAppointmentStatus().display()).append("\n");
        sb.append("Consultation Fee : ₹").append(String.format("%.2f", appt.getConsultationFee())).append("\n");
        sb.append("Emergency        : ").append(appt.isEmergency() ? "YES" : "No").append("\n");
        sb.append("\n===========================================================\n");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath))) {
            writer.write(sb.toString());
        }
    }

    /*
     * ── iTextPDF Integration (requires itextpdf-5.5.x.jar in /lib) ──
     *
     * To generate actual PDF, replace the file write above with:
     *
     * import com.itextpdf.text.*;
     * import com.itextpdf.text.pdf.*;
     *
     * Document doc = new Document();
     * PdfWriter.getInstance(doc, new FileOutputStream(outputPath));
     * doc.open();
     * doc.add(new Paragraph("MediSlot Prescription", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
     * doc.add(new Paragraph("Patient: " + rx.getPatientName()));
     * // ... add more content
     * doc.close();
     */
}
