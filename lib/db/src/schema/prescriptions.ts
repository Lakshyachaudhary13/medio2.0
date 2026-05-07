import { pgTable, text, serial, integer, timestamp } from "drizzle-orm/pg-core";
import { appointmentsTable } from "./appointments";
import { patientsTable } from "./patients";
import { doctorsTable } from "./doctors";

export const prescriptionsTable = pgTable("prescriptions", {
  id: serial("id").primaryKey(),
  appointmentId: integer("appointment_id").notNull().references(() => appointmentsTable.id),
  patientId: integer("patient_id").notNull().references(() => patientsTable.id),
  doctorId: integer("doctor_id").notNull().references(() => doctorsTable.id),
  patientName: text("patient_name").notNull(),
  doctorName: text("doctor_name").notNull(),
  medicines: text("medicines").notNull(),
  notes: text("notes"),
  nextVisitDate: text("next_visit_date"),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
});

export type Prescription = typeof prescriptionsTable.$inferSelect;
