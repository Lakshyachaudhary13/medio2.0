import bcrypt from "bcrypt";
import pg from "pg";

const { Client } = pg;

const client = new Client({ connectionString: process.env.DATABASE_URL });
await client.connect();

const adminHash = await bcrypt.hash("Admin@123", 10);
const doctorHash = await bcrypt.hash("Doctor@123", 10);
const patientHash = await bcrypt.hash("Patient@123", 10);

await client.query(`
  INSERT INTO users (full_name, email, password_hash, role)
  VALUES ('System Administrator', 'admin@medislot.com', $1, 'admin')
  ON CONFLICT (email) DO NOTHING
`, [adminHash]);

const docRes = await client.query(`
  INSERT INTO users (full_name, email, password_hash, role)
  VALUES ('Dr. Sarah Johnson', 'sarah.johnson@medislot.com', $1, 'doctor')
  ON CONFLICT (email) DO NOTHING RETURNING id
`, [doctorHash]);

if (docRes.rows[0]) {
  const docUserId = docRes.rows[0].id;
  await client.query(`
    INSERT INTO doctors (user_id, full_name, email, phone, specialization, experience, consultation_fee, availability_status, qualifications)
    VALUES ($1, 'Dr. Sarah Johnson', 'sarah.johnson@medislot.com', '+1-555-0101', 'Cardiology', 12, 150, 'Available', 'MBBS, MD Cardiology')
    ON CONFLICT (email) DO NOTHING
  `, [docUserId]);
}

const doc2Res = await client.query(`
  INSERT INTO users (full_name, email, password_hash, role)
  VALUES ('Dr. Michael Chen', 'michael.chen@medislot.com', $1, 'doctor')
  ON CONFLICT (email) DO NOTHING RETURNING id
`, [doctorHash]);

if (doc2Res.rows[0]) {
  const doc2UserId = doc2Res.rows[0].id;
  await client.query(`
    INSERT INTO doctors (user_id, full_name, email, phone, specialization, experience, consultation_fee, availability_status, qualifications)
    VALUES ($1, 'Dr. Michael Chen', 'michael.chen@medislot.com', '+1-555-0102', 'Neurology', 8, 180, 'Available', 'MBBS, MD Neurology')
    ON CONFLICT (email) DO NOTHING
  `, [doc2UserId]);
}

const patRes = await client.query(`
  INSERT INTO users (full_name, email, password_hash, role)
  VALUES ('John Patient', 'john@example.com', $1, 'patient')
  ON CONFLICT (email) DO NOTHING RETURNING id
`, [patientHash]);

if (patRes.rows[0]) {
  const patUserId = patRes.rows[0].id;
  await client.query(`
    INSERT INTO patients (user_id, full_name, email, phone, age, gender, blood_group)
    VALUES ($1, 'John Patient', 'john@example.com', '+1-555-0201', 35, 'Male', 'O+')
    ON CONFLICT (email) DO NOTHING
  `, [patUserId]);
}

console.log("Seeded successfully!");
console.log("Admin:   admin@medislot.com / Admin@123");
console.log("Doctor:  sarah.johnson@medislot.com / Doctor@123");
console.log("Doctor:  michael.chen@medislot.com / Doctor@123");
console.log("Patient: john@example.com / Patient@123");

await client.end();
