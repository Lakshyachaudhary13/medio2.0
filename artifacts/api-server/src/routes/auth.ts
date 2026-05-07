import { Router, type IRouter } from "express";
import bcrypt from "bcrypt";
import { eq } from "drizzle-orm";
import { db, usersTable, doctorsTable, patientsTable } from "@workspace/db";
import { LoginBody, RegisterBody } from "@workspace/api-zod";
import { requireAuth } from "../middlewares/auth";

const router: IRouter = Router();

router.post("/auth/login", async (req, res): Promise<void> => {
  const parsed = LoginBody.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.message });
    return;
  }

  const { role, identifier, password } = parsed.data;

  const [user] = await db
    .select()
    .from(usersTable)
    .where(eq(usersTable.email, identifier));

  if (!user || user.role !== role) {
    res.status(401).json({ error: "Invalid credentials" });
    return;
  }

  const valid = await bcrypt.compare(password, user.passwordHash);
  if (!valid) {
    res.status(401).json({ error: "Invalid credentials" });
    return;
  }

  let profileId = 0;
  if (role === "doctor") {
    const [doc] = await db.select().from(doctorsTable).where(eq(doctorsTable.userId, user.id));
    profileId = doc?.id ?? 0;
  } else if (role === "patient") {
    const [pat] = await db.select().from(patientsTable).where(eq(patientsTable.userId, user.id));
    profileId = pat?.id ?? 0;
  }

  req.session.user = { id: user.id, role: user.role, fullName: user.fullName, email: user.email, profileId };

  res.json({ id: profileId || user.id, role: user.role, fullName: user.fullName, email: user.email });
});

router.post("/auth/register", async (req, res): Promise<void> => {
  const parsed = RegisterBody.safeParse(req.body);
  if (!parsed.success) {
    res.status(400).json({ error: parsed.error.message });
    return;
  }

  const { fullName, email, password, age, gender, phone, address, bloodGroup } = parsed.data;

  const [existing] = await db.select().from(usersTable).where(eq(usersTable.email, email));
  if (existing) {
    res.status(400).json({ error: "Email already registered" });
    return;
  }

  const passwordHash = await bcrypt.hash(password, 10);

  const [user] = await db
    .insert(usersTable)
    .values({ fullName, email, passwordHash, role: "patient" })
    .returning();

  const [patient] = await db
    .insert(patientsTable)
    .values({ userId: user.id, fullName, email, phone, age, gender, bloodGroup, address })
    .returning();

  req.session.user = { id: user.id, role: "patient", fullName, email, profileId: patient.id };

  res.status(201).json({ id: patient.id, role: "patient", fullName, email });
});

router.post("/auth/logout", async (req, res): Promise<void> => {
  req.session.destroy(() => {
    res.json({ message: "Logged out" });
  });
});

router.get("/auth/me", requireAuth, async (req, res): Promise<void> => {
  const u = req.session.user!;
  res.json({ id: u.profileId || u.id, role: u.role, fullName: u.fullName, email: u.email });
});

export default router;
