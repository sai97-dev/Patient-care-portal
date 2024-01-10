import React, { useEffect, useState } from 'react';
import usePatientData from '../hooks/usePatientData';
import AppointmentScheduler from './AppointmentScheduler';
import PrescriptionTracker from './PrescriptionTracker';
import MedicalRecords from './MedicalRecords';

const TABS = ['Overview', 'Appointments', 'Prescriptions', 'Records'];

const PatientDashboard = ({ patientId }) => {
  const { patient, loading, error, refetch } = usePatientData(patientId);
  const [activeTab, setActiveTab] = useState('Overview');

  if (loading) return <DashboardSkeleton />;
  if (error)   return <ErrorBanner message={error} onRetry={refetch} />;
  if (!patient) return null;

  return (
    <div className="patient-dashboard">
      {/* Header */}
      <div className="dashboard-header">
        <div className="patient-avatar">
          {patient.firstName[0]}{patient.lastName[0]}
        </div>
        <div className="patient-info">
          <h1>{patient.firstName} {patient.lastName}</h1>
          <div className="patient-meta">
            <span>MRN: {patient.mrn}</span>
            <span>DOB: {formatDate(patient.dateOfBirth)}</span>
            <span>Age: {calculateAge(patient.dateOfBirth)}</span>
            <StatusBadge status={patient.status} />
          </div>
        </div>
        <div className="patient-insurance">
          <label>Insurance</label>
          <span>{patient.insuranceProvider || 'Not on file'}</span>
          <span className="member-id">{patient.insuranceMemberId}</span>
        </div>
      </div>

      {/* Tab Navigation */}
      <nav className="tab-nav" role="tablist">
        {TABS.map((tab) => (
          <button
            key={tab}
            role="tab"
            aria-selected={activeTab === tab}
            className={`tab-btn ${activeTab === tab ? 'active' : ''}`}
            onClick={() => setActiveTab(tab)}
          >
            {tab}
          </button>
        ))}
      </nav>

      {/* Tab Content */}
      <div className="tab-content" role="tabpanel">
        {activeTab === 'Overview'      && <OverviewPanel patient={patient} />}
        {activeTab === 'Appointments'  && <AppointmentScheduler patientId={patientId} />}
        {activeTab === 'Prescriptions' && <PrescriptionTracker patientId={patientId} />}
        {activeTab === 'Records'       && <MedicalRecords patientId={patientId} />}
      </div>
    </div>
  );
};

const OverviewPanel = ({ patient }) => (
  <div className="overview-panel">
    <div className="info-grid">
      <InfoCard label="Phone" value={patient.phoneNumber || '—'} />
      <InfoCard label="Email" value={patient.email} />
      <InfoCard label="Address" value={patient.address || '—'} />
      <InfoCard label="Primary Physician" value={patient.primaryPhysicianId || '—'} />
    </div>
  </div>
);

const InfoCard = ({ label, value }) => (
  <div className="info-card">
    <label>{label}</label>
    <span>{value}</span>
  </div>
);

const StatusBadge = ({ status }) => (
  <span className={`status-badge status-${status?.toLowerCase()}`}>
    {status}
  </span>
);

const DashboardSkeleton = () => (
  <div className="dashboard-skeleton">
    <div className="skeleton header-skeleton" />
    <div className="skeleton tab-skeleton" />
    <div className="skeleton content-skeleton" />
  </div>
);

const ErrorBanner = ({ message, onRetry }) => (
  <div className="error-banner" role="alert">
    <span>⚠ {message || 'Failed to load patient data'}</span>
    <button onClick={onRetry}>Retry</button>
  </div>
);

const formatDate = (dateStr) => {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleDateString('en-US', {
    month: 'long', day: 'numeric', year: 'numeric',
  });
};

const calculateAge = (dob) => {
  if (!dob) return '—';
  const diff = Date.now() - new Date(dob).getTime();
  return Math.floor(diff / (1000 * 60 * 60 * 24 * 365.25));
};

export default PatientDashboard;
