import { Router, type IRouter } from "express";
import { eq, and, SQL } from "drizzle-orm";
import { db, prescriptionsTable, appointmentsTable, patientsTable, doctorsTable } from "@workspace/db";
import { CreatePrescriptionBody } from "@workspace/api-zod";
import { requireAuth } from "../middlewares/auth";

const router: IRouter = Router();

router.get("/prescriptions", requireAuth, async (req, res): Promise<void> => {
  const { patientId, doctorId } = req.query as Record<string, string>;
  const conditions: SQL[] = [];

  if (patientId) conditions.push(eq(prescriptionsTable.patientId, parseInt(patientId, 10)));
  if (doctorId) conditions.push(eq(prescriptionsTable.doctorId, parseInt(doctorId, 10)));

  const rows = await db
    .select()
    .from(prescriptionsTable)
    .where(conditions.length ? and(...conditions) : undefined)
    .orderBy(prescriptionsTable.createdAt);

  res.json(rows.map(formatPrescription));
});

router.post("/prescriptions", requireAuth, async (req, res): Promise<void> => {
  const parsed = CreatePrescriptionBody.safeParse(req.body);
  if (!parsed.success) { res.status(400).json({ error: parsed.error.message }); return; }

  const user = req.session.user!;
  const { appointmentId, medicines, notes, nextVisitDate } = parsed.data;

  const [appointment] = await db.select().from(appointmentsTable).where(eq(appointmentsTable.id, appointmentId));
  if (!appointment) { res.status(404).json({ error: "Appointment not found" }); return; }

  const [doctor] = await db.select().from(doctorsTable).where(eq(doctorsTable.userId, user.id));
  const [patient] = await db.select().from(patientsTable).where(eq(patientsTable.id, appointment.patientId));

  if (!doctor || !patient) { res.status(403).json({ error: "Only doctors can create prescriptions" }); return; }

  const [prescription] = await db
    .insert(prescriptionsTable)
    .values({
      appointmentId,
      patientId: patient.id,
      doctorId: doctor.id,
      patientName: patient.fullName,
      doctorName: doctor.fullName,
      medicines,
      notes,
      nextVisitDate,
    })
    .returning();

  res.status(201).json(formatPrescription(prescription));
});

router.get("/prescriptions/:id", requireAuth, async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const [prescription] = await db.select().from(prescriptionsTable).where(eq(prescriptionsTable.id, id));
  if (!prescription) { res.status(404).json({ error: "Prescription not found" }); return; }

  res.json(formatPrescription(prescription));
});

function formatPrescription(p: typeof prescriptionsTable.$inferSelect) {
  return {
    id: p.id,
    appointmentId: p.appointmentId,
    patientId: p.patientId,
    doctorId: p.doctorId,
    patientName: p.patientName,
    doctorName: p.doctorName,
    medicines: p.medicines,
    notes: p.notes ?? null,
    nextVisitDate: p.nextVisitDate ?? null,
    createdAt: p.createdAt.toISOString(),
  };
}

export default router;
