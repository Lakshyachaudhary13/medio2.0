import { Router, type IRouter } from "express";
import { count, eq, and, sql } from "drizzle-orm";
import { db, doctorsTable, patientsTable, appointmentsTable, prescriptionsTable } from "@workspace/db";
import { requireAuth } from "../middlewares/auth";

const router: IRouter = Router();

router.get("/stats/admin", requireAuth, async (req, res): Promise<void> => {
  const today = new Date().toISOString().slice(0, 10);

  const [[{ totalDoctors }], [{ totalPatients }], [{ totalAppointments }], [{ todayAppointments }], [{ pendingAppointments }], [{ completedAppointments }]] =
    await Promise.all([
      db.select({ totalDoctors: count() }).from(doctorsTable),
      db.select({ totalPatients: count() }).from(patientsTable),
      db.select({ totalAppointments: count() }).from(appointmentsTable),
      db.select({ todayAppointments: count() }).from(appointmentsTable).where(eq(appointmentsTable.appointmentDate, today)),
      db.select({ pendingAppointments: count() }).from(appointmentsTable).where(eq(appointmentsTable.status, "pending")),
      db.select({ completedAppointments: count() }).from(appointmentsTable).where(eq(appointmentsTable.status, "completed")),
    ]);

  const revenueResult = await db
    .select({ total: sql<string>`sum(consultation_fee)` })
    .from(appointmentsTable)
    .where(eq(appointmentsTable.status, "completed"));

  const totalRevenue = parseFloat(revenueResult[0]?.total ?? "0");

  const recentAppointments = await db
    .select()
    .from(appointmentsTable)
    .orderBy(appointmentsTable.createdAt)
    .limit(10);

  res.json({
    totalDoctors,
    totalPatients,
    totalAppointments,
    todayAppointments,
    pendingAppointments,
    completedAppointments,
    totalRevenue,
    recentAppointments: recentAppointments.map((a) => ({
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
    })),
  });
});

router.get("/stats/doctor", requireAuth, async (req, res): Promise<void> => {
  const user = req.session.user!;
  const today = new Date().toISOString().slice(0, 10);

  const [doctor] = await db.select().from(doctorsTable).where(eq(doctorsTable.userId, user.id));
  if (!doctor) { res.status(403).json({ error: "Doctor profile not found" }); return; }

  const [[{ todayAppointments }], [{ pendingAppointments }], [{ completedAppointments }], [{ emergencyCount }]] =
    await Promise.all([
      db.select({ todayAppointments: count() }).from(appointmentsTable).where(and(eq(appointmentsTable.doctorId, doctor.id), eq(appointmentsTable.appointmentDate, today))),
      db.select({ pendingAppointments: count() }).from(appointmentsTable).where(and(eq(appointmentsTable.doctorId, doctor.id), eq(appointmentsTable.status, "pending"))),
      db.select({ completedAppointments: count() }).from(appointmentsTable).where(and(eq(appointmentsTable.doctorId, doctor.id), eq(appointmentsTable.status, "completed"))),
      db.select({ emergencyCount: count() }).from(appointmentsTable).where(and(eq(appointmentsTable.doctorId, doctor.id), eq(appointmentsTable.isEmergency, true), eq(appointmentsTable.status, "pending"))),
    ]);

  const patientIds = await db
    .selectDistinct({ patientId: appointmentsTable.patientId })
    .from(appointmentsTable)
    .where(eq(appointmentsTable.doctorId, doctor.id));

  const upcomingAppointments = await db
    .select()
    .from(appointmentsTable)
    .where(and(eq(appointmentsTable.doctorId, doctor.id), eq(appointmentsTable.status, "approved")))
    .orderBy(appointmentsTable.appointmentDate)
    .limit(10);

  res.json({
    todayAppointments,
    pendingAppointments,
    totalPatients: patientIds.length,
    completedAppointments,
    emergencyCount,
    upcomingAppointments: upcomingAppointments.map((a) => ({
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
    })),
  });
});

router.get("/stats/patient", requireAuth, async (req, res): Promise<void> => {
  const user = req.session.user!;

  const [patient] = await db.select().from(patientsTable).where(eq(patientsTable.userId, user.id));
  if (!patient) { res.status(403).json({ error: "Patient profile not found" }); return; }

  const [[{ totalAppointments }], [{ pendingAppointments }], [{ completedAppointments }], [{ totalPrescriptions }]] =
    await Promise.all([
      db.select({ totalAppointments: count() }).from(appointmentsTable).where(eq(appointmentsTable.patientId, patient.id)),
      db.select({ pendingAppointments: count() }).from(appointmentsTable).where(and(eq(appointmentsTable.patientId, patient.id), eq(appointmentsTable.status, "pending"))),
      db.select({ completedAppointments: count() }).from(appointmentsTable).where(and(eq(appointmentsTable.patientId, patient.id), eq(appointmentsTable.status, "completed"))),
      db.select({ totalPrescriptions: count() }).from(prescriptionsTable).where(eq(prescriptionsTable.patientId, patient.id)),
    ]);

  const upcomingAppointments = await db
    .select()
    .from(appointmentsTable)
    .where(and(eq(appointmentsTable.patientId, patient.id), eq(appointmentsTable.status, "approved")))
    .orderBy(appointmentsTable.appointmentDate)
    .limit(5);

  res.json({
    totalAppointments,
    pendingAppointments,
    completedAppointments,
    totalPrescriptions,
    upcomingAppointments: upcomingAppointments.map((a) => ({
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
    })),
  });
});

export default router;
