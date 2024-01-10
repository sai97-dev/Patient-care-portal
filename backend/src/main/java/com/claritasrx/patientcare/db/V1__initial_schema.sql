-- Patient Care Portal - Initial Schema
-- PostgreSQL 15+ / Flyway Migration V1

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Patients
CREATE TABLE patients (
  id                   UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  first_name           VARCHAR(100) NOT NULL,
  last_name            VARCHAR(100) NOT NULL,
  email                VARCHAR(255) UNIQUE NOT NULL,
  phone_number         VARCHAR(20),
  date_of_birth        DATE NOT NULL,
  gender               VARCHAR(20),
  address              TEXT,
  mrn                  VARCHAR(30) UNIQUE,
  insurance_provider   VARCHAR(255),
  insurance_member_id  VARCHAR(100),
  primary_physician_id UUID,
  status               VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at           TIMESTAMPTZ DEFAULT NOW(),
  updated_at           TIMESTAMPTZ DEFAULT NOW()
);

-- Appointments
CREATE TABLE appointments (
  id                   UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  patient_id           UUID NOT NULL REFERENCES patients(id),
  provider_id          UUID NOT NULL,
  appointment_date     TIMESTAMPTZ NOT NULL,
  duration_minutes     INTEGER NOT NULL DEFAULT 30,
  type                 VARCHAR(50) NOT NULL,
  status               VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
  reason               TEXT,
  notes                TEXT,
  location             VARCHAR(255),
  is_virtual           BOOLEAN DEFAULT FALSE,
  video_link           VARCHAR(500),
  reminder_sent        BOOLEAN DEFAULT FALSE,
  created_at           TIMESTAMPTZ DEFAULT NOW(),
  updated_at           TIMESTAMPTZ DEFAULT NOW()
);

-- Prescriptions
CREATE TABLE prescriptions (
  id                     UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  patient_id             UUID NOT NULL REFERENCES patients(id),
  prescribing_provider_id UUID NOT NULL,
  medication_name        VARCHAR(255) NOT NULL,
  ndc_code               VARCHAR(20),
  dosage                 VARCHAR(100) NOT NULL,
  frequency              VARCHAR(100) NOT NULL,
  quantity               INTEGER,
  refills_remaining      INTEGER DEFAULT 0,
  instructions           TEXT,
  start_date             DATE NOT NULL,
  end_date               DATE,
  status                 VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
  pharmacy_name          VARCHAR(255),
  pharmacy_id            VARCHAR(100),
  diagnosis_code         VARCHAR(20),
  is_controlled_substance BOOLEAN DEFAULT FALSE,
  created_at             TIMESTAMPTZ DEFAULT NOW(),
  updated_at             TIMESTAMPTZ DEFAULT NOW()
);

-- Medical History
CREATE TABLE medical_history (
  id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  patient_id   UUID NOT NULL REFERENCES patients(id),
  provider_id  UUID,
  visit_date   DATE NOT NULL,
  visit_type   VARCHAR(50),
  diagnosis    TEXT,
  icd10_codes  VARCHAR(500),
  notes        TEXT,
  created_at   TIMESTAMPTZ DEFAULT NOW()
);

-- Lab Results
CREATE TABLE lab_results (
  id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  patient_id     UUID NOT NULL REFERENCES patients(id),
  order_id       UUID,
  test_name      VARCHAR(255) NOT NULL,
  test_code      VARCHAR(50),
  result_value   VARCHAR(255),
  reference_range VARCHAR(100),
  unit           VARCHAR(50),
  status         VARCHAR(30) DEFAULT 'FINAL',
  result_date    DATE NOT NULL,
  lab_name       VARCHAR(255),
  document_key   VARCHAR(500), -- S3 key for attached report
  created_at     TIMESTAMPTZ DEFAULT NOW()
);

-- Audit Logs (HIPAA required)
CREATE TABLE audit_logs (
  id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id      UUID,
  action       VARCHAR(100) NOT NULL,
  entity_type  VARCHAR(50),
  entity_id    VARCHAR(100),
  ip_address   INET,
  user_agent   TEXT,
  details      JSONB,
  created_at   TIMESTAMPTZ DEFAULT NOW()
);

-- Performance Indexes
CREATE INDEX idx_patients_email ON patients(email);
CREATE INDEX idx_patients_mrn ON patients(mrn);
CREATE INDEX idx_patients_status ON patients(status);
CREATE INDEX idx_appointments_patient_id ON appointments(patient_id);
CREATE INDEX idx_appointments_provider_id ON appointments(provider_id);
CREATE INDEX idx_appointments_date ON appointments(appointment_date DESC);
CREATE INDEX idx_appointments_status ON appointments(status);
CREATE INDEX idx_prescriptions_patient_id ON prescriptions(patient_id);
CREATE INDEX idx_prescriptions_status ON prescriptions(status);
CREATE INDEX idx_lab_results_patient_id ON lab_results(patient_id);
CREATE INDEX idx_lab_results_result_date ON lab_results(result_date DESC);
CREATE INDEX idx_medical_history_patient_id ON medical_history(patient_id);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at DESC);
