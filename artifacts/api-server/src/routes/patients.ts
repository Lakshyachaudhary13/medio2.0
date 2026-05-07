import { Router, type IRouter } from "express";
import { eq, ilike } from "drizzle-orm";
import { db, patientsTable } from "@workspace/db";
import { UpdatePatientBody } from "@workspace/api-zod";

const router: IRouter = Router();

router.get("/patients", async (req, res): Promise<void> => {
  const { search } = req.query as Record<string, string>;

  const rows = await db
    .select()
    .from(patientsTable)
    .where(search ? ilike(patientsTable.fullName, `%${search}%`) : undefined)
    .orderBy(patientsTable.fullName);

  res.json(rows.map(formatPatient));
});

router.get("/patients/:id", async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const [patient] = await db.select().from(patientsTable).where(eq(patientsTable.id, id));
  if (!patient) { res.status(404).json({ error: "Patient not found" }); return; }

  res.json(formatPatient(patient));
});

router.patch("/patients/:id", async (req, res): Promise<void> => {
  const id = parseInt(Array.isArray(req.params.id) ? req.params.id[0] : req.params.id, 10);
  if (isNaN(id)) { res.status(400).json({ error: "Invalid id" }); return; }

  const parsed = UpdatePatientBody.safeParse(req.body);
  if (!parsed.success) { res.status(400).json({ error: parsed.error.message }); return; }

  const updates: Partial<typeof patientsTable.$inferInsert> = {};
  if (parsed.data.fullName !== undefined) updates.fullName = parsed.data.fullName;
  if (parsed.data.phone !== undefined) updates.phone = parsed.data.phone;
  if (parsed.data.age !== undefined) updates.age = parsed.data.age;
  if (parsed.data.gender !== undefined) updates.gender = parsed.data.gender;
  if (parsed.data.bloodGroup !== undefined) updates.bloodGroup = parsed.data.bloodGroup;
  if (parsed.data.address !== undefined) updates.address = parsed.data.address;

  const [patient] = await db.update(patientsTable).set(updates).where(eq(patientsTable.id, id)).returning();
  if (!patient) { res.status(404).json({ error: "Patient not found" }); return; }

  res.json(formatPatient(patient));
});

function formatPatient(p: typeof patientsTable.$inferSelect) {
  return {
    id: p.id,
    fullName: p.fullName,
    email: p.email,
    phone: p.phone,
    age: p.age,
    gender: p.gender,
    bloodGroup: p.bloodGroup ?? null,
    address: p.address ?? null,
    createdAt: p.createdAt.toISOString(),
  };
}

export default router;
