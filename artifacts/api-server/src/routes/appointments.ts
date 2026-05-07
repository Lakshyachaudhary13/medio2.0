import { Router, type IRouter } from "express";
import { eq, and, SQL } from "drizzle-orm";
import { db, appointmentsTable, doctorsTable, patientsTable } from "@workspace/db";
import { CreateAppointmentBody, UpdateAppointmentStatusBody } from "@workspace/api-zod";
import { requireAuth } from "../middlewares/auth";

const router: IRouter = Router();

router.get("/appointments", requireAuth, async (req, res): Promise<void> => {
  const { patientId, doctorId, status, date } = req.query as Record<string, string>;
  const conditions: SQL[] = [];

  if (patientId) conditions.push(eq(appointmentsTable.patientId, parseInt(patientId, 10)));
  if (doctorId) conditions.push(eq(appointmentsTable.doctorId, parseInt(doctorId, 10)));
  if (status) conditions.push(eq(appointmentsTable.status, status as "pending" | "approved" | "rejected" | "completed" | "cancelled"));
  if (date) conditions.push(eq(appointmentsTable.appointmentDate, date));

  const rows = await db
    .select()
    .from(appointmentsTable)
    .where(conditions.length ? and(...conditions) : undefined)
    .orderBy(appointmentsTable.createdAt);

  res.json(rows.map(formatAppointment));
});

router.post("/appointments", requireAuth, async (req, res): Promise<void> => {
  const parsed = CreateAppointmentBody.safeParse(req.body);
  if (!parsed.success) { res.status(400).json({ error: parsed.error.message }); return; }

  const user = req.session.user!;
  const { doctorId, appointmentDate, appointmentTime, symptoms, isEmergency } = parsed.data;

  const [doctor] = await db.select().from(doctorsTable).where(eq(doctorsTable.id, doctorId));
  if (!doctor) { res.status(404).json({ error: "Doctor not found" }); return; }

  const [patient] = await db.select().from(patientsTable).where(eq(patientsTable.userId, user.id));
  if (!patient) { res.status(403).json({ error: "Only patients can book appointments" }); return; }

  const [conflict] = await db
    .select()
    .from(appointmentsTable)
    .where(
      and(
        eq(appointmentsTable.doctorId, doctorId),
        eq(appointmentsTable.appointmentDate, appointmentDate),
        eq(appointmentsTable.appointmentTime, appointmentTime),
        eq(appointmentsTable.status, "approved"),
      ),
    );

  if (conflict) { res.status(409).json({ error: "This slot is already taken" }); return; }

  const priorityLevel = isEmergency ? 3 : 1;

  const [appointment] = await db
    .insert(appointmentsTable)
    .values({
      patientId: patient.id,
      doctorId,
      patientName: patient.fullName,
      doctorName: doctor.fullName,
      specialization: doctor.specialization,
      appointmentDate,
      appointmentTime,
      symptoms,
      isEmergency: isEmergency ?? false,
      priorityLevel,
      consultationFee: doctor.consultationFee,
    })
    .returning();

  res.status(201).json(formatAppointment(appointment));
});

router.get("/appointments/:id", requireAuth, async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const [appointment] = await db.select().from(appointmentsTable).where(eq(appointmentsTable.id, id));
  if (!appointment) { res.status(404).json({ error: "Appointment not found" }); return; }

  res.json(formatAppointment(appointment));
});

router.delete("/appointments/:id", requireAuth, async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const [appointment] = await db
    .update(appointmentsTable)
    .set({ status: "cancelled" })
    .where(eq(appointmentsTable.id, id))
    .returning();

  if (!appointment) { res.status(404).json({ error: "Appointment not found" }); return; }

  res.json({ message: "Appointment cancelled" });
});

router.patch("/appointments/:id/status", requireAuth, async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const parsed = UpdateAppointmentStatusBody.safeParse(req.body);
  if (!parsed.success) { res.status(400).json({ error: parsed.error.message }); return; }

  const [appointment] = await db
    .update(appointmentsTable)
    .set({ status: parsed.data.status })
    .where(eq(appointmentsTable.id, id))
    .returning();

  if (!appointment) { res.status(404).json({ error: "Appointment not found" }); return; }

  res.json(formatAppointment(appointment));
});

function formatAppointment(a: typeof appointmentsTable.$inferSelect) {
  return {
    id: a.id,
    patientId: a.patientId,
    doctorId: a.doctorId,
    patientName: a.patientName,
    doctorName: a.doctorName,
    specialization: a.specialization,
    appointmentDate: a.appointmentDate,
    appointmentTime: a.appointmentTime,
    symptoms: a.symptoms ?? null,
    status: a.status,
    isEmergency: a.isEmergency,
    priorityLevel: a.priorityLevel,
    consultationFee: parseFloat(a.consultationFee ?? "0"),
    createdAt: a.createdAt.toISOString(),
  };
}

export default router;
