import { pgTable, text, serial, integer, numeric, boolean, timestamp } from "drizzle-orm/pg-core";
import { doctorsTable } from "./doctors";
import { patientsTable } from "./patients";

export const appointmentsTable = pgTable("appointments", {
  id: serial("id").primaryKey(),
  patientId: integer("patient_id").notNull().references(() => patientsTable.id),
  doctorId: integer("doctor_id").notNull().references(() => doctorsTable.id),
  patientName: text("patient_name").notNull(),
  doctorName: text("doctor_name").notNull(),
  specialization: text("specialization").notNull(),
  appointmentDate: text("appointment_date").notNull(),
  appointmentTime: text("appointment_time").notNull(),
  symptoms: text("symptoms"),
  status: text("status", {
    enum: ["pending", "approved", "rejected", "completed", "cancelled"],
  }).notNull().default("pending"),
  isEmergency: boolean("is_emergency").notNull().default(false),
  priorityLevel: integer("priority_level").notNull().default(1),
  consultationFee: numeric("consultation_fee", { precision: 10, scale: 2 }).notNull().default("0"),
  createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
});

export type Appointment = typeof appointmentsTable.$inferSelect;
