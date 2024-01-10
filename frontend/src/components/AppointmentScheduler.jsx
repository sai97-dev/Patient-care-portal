import React, { useEffect, useState, useCallback } from 'react';
import api from '../utils/api';

const APPOINTMENT_TYPES = [
  'GENERAL_CHECKUP', 'SPECIALIST_CONSULTATION',
  'FOLLOW_UP', 'LAB_REVIEW', 'VACCINATION', 'TELEHEALTH',
];

const AppointmentScheduler = ({ patientId }) => {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading]           = useState(true);
  const [showForm, setShowForm]         = useState(false);
  const [filters, setFilters]           = useState({ status: '', page: 1 });
  const [pagination, setPagination]     = useState({});
  const [form, setForm] = useState({
    providerId: '', appointmentDate: '', type: 'GENERAL_CHECKUP',
    reason: '', isVirtual: false, durationMinutes: 30,
  });

  const fetchAppointments = useCallback(async () => {
    setLoading(true);
    try {
      const params = { patientId, ...filters };
      const { data } = await api.get('/appointments', { params });
      setAppointments(data.data);
      setPagination(data.pagination);
    } catch (err) {
      console.error('Failed to fetch appointments:', err);
    } finally {
      setLoading(false);
    }
  }, [patientId, filters]);

  useEffect(() => { fetchAppointments(); }, [fetchAppointments]);

  const handleBook = async (e) => {
    e.preventDefault();
    try {
      await api.post('/appointments', { ...form, patient: { id: patientId } });
      setShowForm(false);
      setForm({ providerId: '', appointmentDate: '', type: 'GENERAL_CHECKUP',
                reason: '', isVirtual: false, durationMinutes: 30 });
      fetchAppointments();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to book appointment');
    }
  };

  const handleCancel = async (id) => {
    if (!window.confirm('Cancel this appointment?')) return;
    try {
      await api.delete(`/appointments/${id}`, { params: { reason: 'Cancelled by patient' } });
      fetchAppointments();
    } catch (err) {
      alert('Failed to cancel appointment');
    }
  };

  return (
    <div className="appointment-scheduler">
      <div className="section-header">
        <h3>Appointments</h3>
        <button className="btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Cancel' : '+ Book Appointment'}
        </button>
      </div>

      {/* Booking Form */}
      {showForm && (
        <form className="booking-form" onSubmit={handleBook}>
          <div className="form-grid">
            <div className="form-group">
              <label>Appointment Type</label>
              <select value={form.type}
                onChange={(e) => setForm({ ...form, type: e.target.value })}>
                {APPOINTMENT_TYPES.map((t) => (
                  <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Date & Time</label>
              <input type="datetime-local" required
                value={form.appointmentDate}
                onChange={(e) => setForm({ ...form, appointmentDate: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Provider ID</label>
              <input type="text" required placeholder="Provider UUID"
                value={form.providerId}
                onChange={(e) => setForm({ ...form, providerId: e.target.value })}
              />
            </div>
            <div className="form-group">
              <label>Duration (minutes)</label>
              <select value={form.durationMinutes}
                onChange={(e) => setForm({ ...form, durationMinutes: Number(e.target.value) })}>
                {[15, 30, 45, 60].map((d) => <option key={d} value={d}>{d} min</option>)}
              </select>
            </div>
            <div className="form-group full-width">
              <label>Reason for Visit</label>
              <textarea rows={3} value={form.reason}
                onChange={(e) => setForm({ ...form, reason: e.target.value })}
                placeholder="Brief description of reason..."
              />
            </div>
            <div className="form-group checkbox-group">
              <label>
                <input type="checkbox" checked={form.isVirtual}
                  onChange={(e) => setForm({ ...form, isVirtual: e.target.checked })} />
                Virtual / Telehealth Appointment
              </label>
            </div>
          </div>
          <div className="form-actions">
            <button type="submit" className="btn-primary">Confirm Booking</button>
            <button type="button" className="btn-secondary" onClick={() => setShowForm(false)}>
              Cancel
            </button>
          </div>
        </form>
      )}

      {/* Filters */}
      <div className="filters-bar">
        <select value={filters.status}
          onChange={(e) => setFilters({ ...filters, status: e.target.value, page: 1 })}>
          <option value="">All Statuses</option>
          {['SCHEDULED', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW'].map((s) => (
            <option key={s} value={s}>{s}</option>
          ))}
        </select>
      </div>

      {/* Appointment List */}
      {loading ? (
        <div className="loading-spinner" />
      ) : appointments.length === 0 ? (
        <div className="empty-state">
          <p>No appointments found.</p>
        </div>
      ) : (
        <div className="appointment-list">
          {appointments.map((appt) => (
            <div key={appt.id} className={`appointment-card status-${appt.status?.toLowerCase()}`}>
              <div className="appt-date">
                <span className="appt-day">{formatDay(appt.appointmentDate)}</span>
                <span className="appt-time">{formatTime(appt.appointmentDate)}</span>
              </div>
              <div className="appt-details">
                <span className="appt-type">{appt.type?.replace(/_/g, ' ')}</span>
                <span className="appt-reason">{appt.reason}</span>
                {appt.isVirtual && <span className="virtual-badge">📹 Virtual</span>}
              </div>
              <div className="appt-right">
                <span className={`status-badge status-${appt.status?.toLowerCase()}`}>
                  {appt.status}
                </span>
                {appt.status === 'SCHEDULED' && (
                  <button className="btn-danger-sm"
                    onClick={() => handleCancel(appt.id)}>
                    Cancel
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {pagination.totalPages > 1 && (
        <div className="pagination">
          <button disabled={filters.page <= 1}
            onClick={() => setFilters({ ...filters, page: filters.page - 1 })}>
            ← Prev
          </button>
          <span>Page {filters.page} of {pagination.totalPages}</span>
          <button disabled={filters.page >= pagination.totalPages}
            onClick={() => setFilters({ ...filters, page: filters.page + 1 })}>
            Next →
          </button>
        </div>
      )}
    </div>
  );
};

const formatDay = (dateStr) =>
  new Date(dateStr).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });

const formatTime = (dateStr) =>
  new Date(dateStr).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });

export default AppointmentScheduler;
