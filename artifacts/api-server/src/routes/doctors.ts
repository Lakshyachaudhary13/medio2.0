import { Router, type IRouter } from "express";
import bcrypt from "bcrypt";
import { eq, ilike, and, SQL } from "drizzle-orm";
import { db, usersTable, doctorsTable } from "@workspace/db";
import { CreateDoctorBody, UpdateDoctorBody } from "@workspace/api-zod";

const router: IRouter = Router();

router.get("/doctors/specializations", async (_req, res): Promise<void> => {
  const rows = await db
    .selectDistinct({ specialization: doctorsTable.specialization })
    .from(doctorsTable)
    .orderBy(doctorsTable.specialization);
  res.json(rows.map((r) => r.specialization));
});

router.get("/doctors", async (req, res): Promise<void> => {
  const { search, specialization, availability } = req.query as Record<string, string>;
  const conditions: SQL[] = [];
  if (search) conditions.push(ilike(doctorsTable.fullName, `%${search}%`));
  if (specialization) conditions.push(eq(doctorsTable.specialization, specialization));
  if (availability) conditions.push(eq(doctorsTable.availabilityStatus, availability as "Available" | "Unavailable" | "On Leave"));

  const rows = await db
    .select()
    .from(doctorsTable)
    .where(conditions.length ? and(...conditions) : undefined)
    .orderBy(doctorsTable.fullName);

  res.json(rows.map(formatDoctor));
});

router.post("/doctors", async (req, res): Promise<void> => {
  const parsed = CreateDoctorBody.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.message });
    return;
  }

  const { fullName, email, phone, specialization, experience, consultationFee, qualifications } = parsed.data;

  const [existing] = await db.select().from(usersTable).where(eq(usersTable.email, email));
  if (existing) {
    res.status(400).json({ error: "Email already registered" });
    return;
  }

  const passwordHash = await bcrypt.hash("Doctor@123", 10);
  const [user] = await db
    .insert(usersTable)
    .values({ fullName, email, passwordHash, role: "doctor" })
    .returning();

  const [doctor] = await db
    .insert(doctorsTable)
    .values({
      userId: user.id,
      fullName,
      email,
      phone,
      specialization,
      experience,
      consultationFee: String(consultationFee),
      qualifications,
    })
    .returning();

  res.status(201).json(formatDoctor(doctor));
});

router.get("/doctors/:id", async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const [doctor] = await db.select().from(doctorsTable).where(eq(doctorsTable.id, id));
  if (!doctor) { res.status(404).json({ error: "Doctor not found" }); return; }

  res.json(formatDoctor(doctor));
});

router.patch("/doctors/:id", async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const parsed = UpdateDoctorBody.safeParse(req.body);
  if (!parsed.success) { res.status(400).json({ error: parsed.error.message }); return; }

  const updates: Partial<typeof doctorsTable.$inferInsert> = {};
  if (parsed.data.fullName !== undefined) updates.fullName = parsed.data.fullName;
  if (parsed.data.phone !== undefined) updates.phone = parsed.data.phone;
  if (parsed.data.specialization !== undefined) updates.specialization = parsed.data.specialization;
  if (parsed.data.experience !== undefined) updates.experience = parsed.data.experience;
  if (parsed.data.consultationFee !== undefined) updates.consultationFee = String(parsed.data.consultationFee);
  if (parsed.data.availabilityStatus !== undefined) updates.availabilityStatus = parsed.data.availabilityStatus;
  if (parsed.data.qualifications !== undefined) updates.qualifications = parsed.data.qualifications;

  const [doctor] = await db.update(doctorsTable).set(updates).where(eq(doctorsTable.id, id)).returning();
  if (!doctor) { res.status(404).json({ error: "Doctor not found" }); return; }

  res.json(formatDoctor(doctor));
});

router.delete("/doctors/:id", async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const [doctor] = await db.delete(doctorsTable).where(eq(doctorsTable.id, id)).returning();
  if (!doctor) { res.status(404).json({ error: "Doctor not found" }); return; }

  await db.delete(usersTable).where(eq(usersTable.id, doctor.userId));
  res.json({ message: "Doctor deleted" });
});

function formatDoctor(d: typeof doctorsTable.$inferSelect) {
  return {
    id: d.id,
    fullName: d.fullName,
    email: d.email,
    phone: d.phone,
    specialization: d.specialization,
    experience: d.experience,
    consultationFee: parseFloat(d.consultationFee ?? "0"),
    availabilityStatus: d.availabilityStatus,
    qualifications: d.qualifications ?? undefined,
  };
}

export default router;
